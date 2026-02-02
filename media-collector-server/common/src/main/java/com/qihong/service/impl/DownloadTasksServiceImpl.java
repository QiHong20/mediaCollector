package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.constant.SystemKeyEnum;
import com.qihong.model.entity.DownloadTasks;
import com.qihong.model.entity.DownloadTasksFile;
import com.qihong.model.mapper.DownloadTasksMapper;
import com.qihong.model.vo.*;
import com.qihong.service.AsyncHandleService;
import com.qihong.service.DownloadTasksFileService;
import com.qihong.service.DownloadTasksService;
import com.qihong.service.IConfigService;
import com.qihong.utils.FileUtils;
import com.torrent4j.enums.FilePriority;
import com.torrent4j.enums.PiecePriority;
import com.torrent4j.enums.TorrentStatus;
import com.torrent4j.manager.TaskManager;
import com.torrent4j.model.MetadataInfo;
import com.torrent4j.model.TaskConfig;
import com.torrent4j.model.TaskManagerConfig;
import com.torrent4j.model.TorrentHandle;
import com.torrent4j.utils.TorrentUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 *
 */
@Service
@Slf4j
public class DownloadTasksServiceImpl extends ServiceImpl<DownloadTasksMapper, DownloadTasks> implements DownloadTasksService, ApplicationRunner {


    private Boolean enabled = false;

    @Autowired
    private DownloadEventService downloadEventService;

    @Autowired
    private IConfigService configService;

    /**
     * 进度通知间隔
     */
    private final Integer progressNoticeInterval = 1000;
    /**
     * 恢复文件保存间隔
     */
    private final Integer resumeInterval = 5000;
    /**
     * 每次下载的数量
     */
    private final int splitAmount = 20;


    @Autowired
    private DownloadTasksService downloadTasksService;

    @Autowired
    private AsyncHandleService asyncHandleService;


    @Autowired
    private DownloadTasksFileService downloadTasksFileService;


    private TaskManager taskManager;

    public Boolean isEnabled() {
        return enabled;
    }


    @Override
    public int getResumeInterval() {
        return resumeInterval;
    }

    @Override
    public int getProgressNoticeInterval() {
        return progressNoticeInterval;
    }


    @Override
    public void run(ApplicationArguments args) throws Exception {

        initTaskManager();


        log.info("初始化torrent结束");
    }

    private void initTaskManager() {
        DownloadTasksConfigVO config = getConfig();
        if (config.getPort() == null) {
            config.setPort(6881);
        }
        TaskManagerConfig taskManagerConfig = TaskManagerConfig.defaultConfig();
        taskManagerConfig.setEnableLsd(config.getLsdEnabled());
        taskManagerConfig.setEnableUtPex(config.getPexEnabled());
        taskManagerConfig.setEnableDht(config.getDhtEnabled());
        taskManagerConfig.setEnableSavePeerInteractionLog(true);
        if (config.getMaxUploadSpeed() > 0) {
            taskManagerConfig.setMaxUploadLimit(config.getMaxUploadSpeed() * 1024);
        }
        if (config.getMaxDownloadSpeed() > 0) {
            taskManagerConfig.setMaxDownloadLimit(config.getMaxDownloadSpeed() * 1024);
        }
        taskManager = new TaskManager(config.getPort(), taskManagerConfig);
        taskManager.addListener(downloadEventService);
        enabled = true;
//        SettingsPack settings = new SettingsPack();
//        //默认绑定55000端口
//        settings.listenInterfaces(getIface("0.0.0.0", 55000));
//
//        //尝试2个端口
//        settings.setInteger(settings_pack.int_types.max_retry_port_bind.swigValue(),1);
//        settings.setInteger(settings_pack.int_types.outgoing_port.swigValue(),55001);
//

//        sessionManager.applySettings(settings);


//        sessionManager.applySettings(settings);
        //初始化所有的正在下载的任务
        asyncHandleService.runSqlTask((o) -> {
            List<DownloadTasks> downloadTasksList = downloadTasksService.list();
            for (DownloadTasks downloadTasks : downloadTasksList) {
                downloadTasksService.start(downloadTasks.getId());
            }
        });
    }


    @Data
    public static class DownloadTasksConfigVO {
        private String downloadPath;
        /**
         * 最大下载速度
         */
        private Integer maxDownloadSpeed = -1;
        /**
         * 最大上传速度
         */
        private Integer maxUploadSpeed = -1;
        /**
         * 监听端口
         */
        private Integer port;
        /**
         * 最大连接数
         */
        private String maxConnections;
        /**
         * 是否做种
         */
        private Boolean needSeeds = false;
        /**
         * 是否启用DHT
         */
        private Boolean dhtEnabled = false;
        /**
         * 是否启用PEX
         */
        private Boolean pexEnabled = false;
        /**
         * 是否启用LS
         */
        private Boolean lsdEnabled = false;
        /**
         * 加密模式
         * ENCRYPTION_ONLY
         * WHATEVER
         * NOT_ENCRYPTION
         */
        private String encryptionMode = "WHATEVER";
        /**
         * 种子率限制
         */
        private String seedRatioLimit;
        private String scheduledTasks;
    }

    @Override
    public void config() {
        if (!isEnabled()) {
            return;
        }
        DownloadTasksConfigVO downloadTasksConfigVO = getConfig();
        if (taskManager.getPort() != downloadTasksConfigVO.getPort()) {
            taskManager.shutdown();
            this.initTaskManager();
            return;
        }


        if (downloadTasksConfigVO.getMaxDownloadSpeed() > 0) {
            taskManager.downloadRateLimit(downloadTasksConfigVO.getMaxDownloadSpeed() * 1024);
        }

        if (downloadTasksConfigVO.getMaxUploadSpeed() > 0) {
            taskManager.uploadRateLimit(downloadTasksConfigVO.getMaxUploadSpeed() * 1024);
        }
        taskManager.setEnableDht(downloadTasksConfigVO.getDhtEnabled());
        taskManager.setEnableLsd(downloadTasksConfigVO.getLsdEnabled());
        taskManager.setEnableUtPex(downloadTasksConfigVO.getPexEnabled());

        if (downloadTasksConfigVO.getNeedSeeds()) {
            // 启动已完成并且不在运行的
            List<DownloadTasks> list = downloadTasksService.list();
            for (DownloadTasks downloadTasks : list) {
                TorrentHandle handle = getTorrentHandle(downloadTasks.getId());
                DownloadTaskStatusVO taskStatus = downloadEventService.getTaskStatus(downloadTasks.getInfoHash());
                if (taskStatus != null) {
                    taskStatus.setNeedSeeds(downloadTasksConfigVO.getNeedSeeds());
                }
                if (handle == null) {
                    downloadTasksService.start(downloadTasks.getId());
                } else if (handle.getStatus() == TorrentStatus.STOPPED) {
                    handle.start();
                } else if (handle.getStatus() != TorrentStatus.SEEDING) {
                    log.error("任务{}状态异常：{}", downloadTasks.getId(), handle.getStatus());
                }
            }
        } else {
            //关闭已完成的
            List<DownloadTasks> list = downloadTasksService.list();

            for (DownloadTasks downloadTasks : list) {
                TorrentHandle handle = getTorrentHandle(downloadTasks.getId());
                DownloadTaskStatusVO taskStatus = downloadEventService.getTaskStatus(downloadTasks.getInfoHash());
                if (taskStatus != null) {
                    taskStatus.setNeedSeeds(downloadTasksConfigVO.getNeedSeeds());
                }
                if (handle != null && handle.getStatus() == TorrentStatus.SEEDING) {
                    handle.stop();
                }
            }
        }


    }

    @Override
    public DownloadTasksConfigVO getConfig() {
        DownloadTasksConfigVO config = configService.getValue(SystemKeyEnum.DOWNLOAD_TASK.section, "config", DownloadTasksConfigVO.class);
        if (config == null) {
            return new DownloadTasksConfigVO();
        }
        return config;
    }

    @Override
    public String getTorrentData(Long id) {

        DownloadTasks downloadTasks = downloadTasksService.getOne(new LambdaQueryWrapper<DownloadTasks>().select(DownloadTasks::getTorrentData).eq(DownloadTasks::getId, id));
        if (downloadTasks == null) {
            return null;
        }
        return downloadTasks.getTorrentData();
    }

    @Override
    public void checkFile(OperateDownloadTaskRequestVO operateDownloadTaskRequestVO) {
        TorrentHandle torrentHandle = getTorrentHandle(operateDownloadTaskRequestVO.getTaskId());
        if (torrentHandle == null) {
            return;
        }
        torrentHandle.checkFile();
    }

    @Override
    @Transactional
    public DownloadTasks addTask(AddDownloadTaskRequestVO addDownloadTaskRequestVO) {
        if (!isEnabled()) {
            throw new RuntimeException("下载服务不可用");
        }
        //TODO 判断是否重复
        DownloadTasks downloadTasks = new DownloadTasks();
        downloadTasks.setMagnetUrl(addDownloadTaskRequestVO.getMagnetUrl());
        downloadTasks.setTorrentData(addDownloadTaskRequestVO.getTorrentData());
        downloadTasks.setType(addDownloadTaskRequestVO.getMagnetUrl() != null ? 1 : 2);
        DownloadTasksConfigVO config = getConfig();

        if (StringUtils.isEmpty(addDownloadTaskRequestVO.getDownloadPath())) {
            downloadTasks.setDownloadPath(config.getDownloadPath());
        } else {
            downloadTasks.setDownloadPath(addDownloadTaskRequestVO.getDownloadPath());
        }
        downloadTasks.setLibraryId(addDownloadTaskRequestVO.getLibraryId());
        if (StringUtils.isNotEmpty(addDownloadTaskRequestVO.getMagnetUrl())) {
            downloadTasks.setInfoHash(TorrentUtils.getMagnetInfoHash(addDownloadTaskRequestVO.getMagnetUrl()));
        }

        if (CollectionUtils.isNotEmpty(addDownloadTaskRequestVO.getFileList())) {
            downloadTasks.setFiles(StringUtils.join(addDownloadTaskRequestVO.getFileList(), ","));
        }
        downloadTasksService.save(downloadTasks);


        if (addDownloadTaskRequestVO.getTorrentData() != null) {
            MetadataInfo metadataInfo = new MetadataInfo(Base64.decodeBase64(addDownloadTaskRequestVO.getTorrentData()));
            this.initByMetadataInfo(downloadTasks.getId(), metadataInfo);
        } else if (taskManager.existTorrentCache(addDownloadTaskRequestVO.getMagnetUrl())) {
            MetadataInfo metadataInfo = taskManager.fetchMagnet(addDownloadTaskRequestVO.getMagnetUrl(), 30);
            this.initByMetadataInfo(downloadTasks.getId(), metadataInfo);
        }
        return downloadTasks;

    }

    @Override
    public DownloadTasks initByMetadataInfo(Long downloadTasksId, MetadataInfo metadataInfo) {
        DownloadTasks downloadTasks = downloadTasksService.getById(downloadTasksId);
        downloadTasks.setTotalSize(metadataInfo.getTotalLength());
        downloadTasks.setName(metadataInfo.getName());
        downloadTasks.setInfoHash(metadataInfo.getInfoHashHex());
        downloadTasks.setFileCount(metadataInfo.numFiles());
        String files = downloadTasks.getFiles();
        List<Integer> fileIndexList = new ArrayList<>();
        if (StringUtils.isEmpty(files)) {
            for (int i = 0; i < metadataInfo.numFiles(); i++) {
                fileIndexList.add(i);
            }
        } else {
            fileIndexList = Arrays.stream(files.split(",")).map(Integer::parseInt).collect(Collectors.toList());
        }

        List<DownloadTasksFile> downloadTasksFileList = new ArrayList<>();
        List<DownloadTasksFile> downloadTasksFiles = downloadTasksFileService.selectByTaskId(downloadTasks.getId());
        if (CollectionUtils.isNotEmpty(downloadTasksFiles)) {
            return downloadTasks;
        }

        for (int i = 0; i < metadataInfo.numFiles(); i++) {

            DownloadTasksFile downloadTasksFile = new DownloadTasksFile();
            downloadTasksFile.setNeedDownload(fileIndexList.contains(i) ? 1 : 0);
            downloadTasksFile.setInfoHash(downloadTasks.getInfoHash());
            downloadTasksFile.setTaskId(downloadTasks.getId());
            downloadTasksFile.setDownloadPath(downloadTasks.getDownloadPath());
            downloadTasksFile.setFileSize(metadataInfo.getFileSize(i));
            downloadTasksFile.setFilePath(metadataInfo.getFilePath(i));
            downloadTasksFile.setIndex(i);
            downloadTasksFileService.save(downloadTasksFile);
            downloadTasksFileList.add(downloadTasksFile);
        }
        downloadTasks.setNeedDownloadFileCount(downloadTasksFileList.stream().filter(v -> Objects.equals(v.getNeedDownload(), 1)).toList().size());
        downloadTasks.setNeedDownloadFileSize(downloadTasksFileList.stream().filter(v -> Objects.equals(v.getNeedDownload(), 1)).map(DownloadTasksFile::getFileSize).reduce(Long::sum).orElse(0L));
        downloadTasksService.updateById(downloadTasks);

        return downloadTasks;

    }


    @Override
    public DownloadTasks torrentInfo(String torrentBase64) {
        if (!isEnabled()) {
            throw new RuntimeException("下载服务不可用");
        }
        DownloadTasksVO downloadTasksPreview = new DownloadTasksVO();
        downloadTasksPreview.setTorrentData(torrentBase64);
        downloadTasksPreview.setType(1);

        MetadataInfo metadataInfo = new MetadataInfo(Base64.decodeBase64(torrentBase64));
        if (metadataInfo == null) {
            throw new RuntimeException("未找到该资源信息");
        }
        downloadTasksPreview.setTotalSize(metadataInfo.totalSize());
        downloadTasksPreview.setName(metadataInfo.name());
        downloadTasksPreview.setInfoHash(metadataInfo.getInfoHashHex());
        downloadTasksPreview.setFileCount(metadataInfo.numFiles());
        downloadTasksPreview.setPieceAmount(metadataInfo.numPieces());
        //存储位置
        downloadTasksPreview.setDownloadPath(getConfig().getDownloadPath());
        downloadTasksPreview.setPieceLength(metadataInfo.pieceLength());
        List<DownloadFileInfo> files = new ArrayList<>();
        for (int i = 0; i < metadataInfo.numFiles(); i++) {
            DownloadFileInfo downloadFileInfo = new DownloadFileInfo();
            downloadFileInfo.setNeedDownload(true);
            downloadFileInfo.setFileSize(metadataInfo.getFileSize(i));
//            downloadFileInfo.setPath(metadataInfo.files().filePath(i));
            downloadFileInfo.setPath(metadataInfo.getFilePath(i));
            downloadFileInfo.setIsPaddingFile(metadataInfo.isPaddingFile(i));
            downloadFileInfo.setIndex(i);

            files.add(downloadFileInfo);
        }

        downloadTasksPreview.setFileList(files);
        downloadTasksPreview.setTorrentInfo(metadataInfo);
        return downloadTasksPreview;

    }

    @Override
    public DownloadTasks magnetInfo(String magnetUrl) {
        if (!isEnabled()) {
            throw new RuntimeException("下载服务不可用");
        }
        DownloadTasksVO downloadTasksPreview = new DownloadTasksVO();
        DownloadTasks downloadTasksDb = downloadTasksService.getByMagnetUrl(magnetUrl);
        if (downloadTasksDb != null) {
            downloadTasksPreview.setId(downloadTasksDb.getId());
        }


        downloadTasksPreview.setMagnetUrl(magnetUrl);
        downloadTasksPreview.setType(1);

        MetadataInfo metadataInfo = taskManager.fetchMagnet(magnetUrl, 30);
        if (metadataInfo == null) {
            throw new RuntimeException("未找到该资源信息");
        }
        downloadTasksPreview.setTotalSize(metadataInfo.totalSize());
        downloadTasksPreview.setName(metadataInfo.name());
        downloadTasksPreview.setInfoHash(metadataInfo.getInfoHashHex());
        downloadTasksPreview.setFileCount(metadataInfo.numFiles());
        downloadTasksPreview.setPieceAmount(metadataInfo.numPieces());
        //TODO 优化存储位置
        downloadTasksPreview.setDownloadPath(getConfig().getDownloadPath());
        downloadTasksPreview.setPieceLength(metadataInfo.pieceLength());
        List<DownloadFileInfo> files = new ArrayList<>();
        for (int i = 0; i < metadataInfo.numFiles(); i++) {
            DownloadFileInfo downloadFileInfo = new DownloadFileInfo();
            downloadFileInfo.setNeedDownload(true);
            downloadFileInfo.setFileSize(metadataInfo.getFileSize(i));
//            downloadFileInfo.setPath(metadataInfo.files().filePath(i));
            downloadFileInfo.setPath(metadataInfo.getFilePath(i));
            downloadFileInfo.setIndex(i);
            files.add(downloadFileInfo);
        }

        downloadTasksPreview.setFileList(files);
        downloadTasksPreview.setTorrentInfo(metadataInfo);
        return downloadTasksPreview;
    }

    @Override
    public void start(Long id) {
        DownloadTasks downloadTasks = downloadTasksService.getById(id);
        log.info("正在启动任务:{}", downloadTasks.getName());


        List<DownloadTasksFile> downloadTasksFiles = downloadTasksFileService.selectByInfoHash(downloadTasks.getInfoHash());
        TaskConfig taskConfig = new TaskConfig();
        for (DownloadTasksFile downloadTasksFile : downloadTasksFiles) {
            File file = new File(new File(downloadTasksFile.getDownloadPath()), downloadTasksFile.getFilePath());
            if (Objects.equals(downloadTasksFile.getNeedDownload(), 0)) {
                taskConfig.setFilePriority(downloadTasksFile.getIndex(), FilePriority.IGNORE);
            }
        }


        File resumeFile = this.getResumeFile(downloadTasks);
        if (!resumeFile.exists()) {
            resumeFile = null;
        }


        String torrentData = downloadTasksService.getTorrentData(downloadTasks.getId());

        if (torrentData != null) {
            MetadataInfo metadataInfo = new MetadataInfo(Base64.decodeBase64(torrentData));
            taskManager.download(metadataInfo, new File(downloadTasks.getDownloadPath()), taskConfig
//                ,resumeFile,
////                new Priority[]{Priority.DEFAULT,Priority.IGNORE},
//                priorities,
//                null,
//                new torrent_flags_t());
//                TorrentFlags.AUTO_MANAGED.inv());
//                new torrent_flags_t().and_(TorrentFlags.AUTO_MANAGED.inv())
            );
        } else {
            taskManager.download(downloadTasks.getMagnetUrl(), new File(downloadTasks.getDownloadPath()), taskConfig
//                ,resumeFile,
////                new Priority[]{Priority.DEFAULT,Priority.IGNORE},
//                priorities,
//                null,
//                new torrent_flags_t());
//                TorrentFlags.AUTO_MANAGED.inv());
//                new torrent_flags_t().and_(TorrentFlags.AUTO_MANAGED.inv())
            );
        }


    }

    @Override
    public TaskManager getSessionManager() {
        return taskManager;
    }

    @Override
    public File getResumeFile(DownloadTasks downloadTasksNew) {
        return new File(downloadTasksNew.getDownloadPath(), downloadTasksNew.getInfoHash() + ".resume");
    }


    @Override
    public void readByteRange(OutputStream os, Long taskId, Integer fileIndex, long start, long end) throws IOException {
        DownloadTasksFile downloadTasksFile = downloadTasksFileService.getByTaskIdAndFileIndex(taskId, fileIndex);
        if (downloadTasksFile == null) {
            throw new RuntimeException("未找到该文件");
        }
        File file = new File(downloadTasksFile.getDownloadPath(), downloadTasksFile.getFilePath());
        TorrentHandle torrentHandle = downloadTasksService.getTorrentHandle(taskId);

        if (torrentHandle.finishedFiles().contains(downloadTasksFile.getIndex())) {
            // 直接返回文件的start end
            FileUtils.copy(file, os, start, end);
        } else {
            // 确定piece范围
            long pieceLength = torrentHandle.pieceLength();
            long pieceAmount = torrentHandle.pieceCount();
            //piece 范围是整个magnet累计的，需要将子文件的piece，在整个magnet文件列表内确定

            //计算方法：将fileIndex前的文件大小。累加到当前文件的文件大小中。并且start和end都累加之前的文件大小。除以pieceLength。得到piece范围。
            long startOffset = start;
            long endOffset = end;
            for (int i = 0; i < fileIndex; i++) {
                DownloadTasksFile downloadTasksFileTemp = downloadTasksFileService.getByTaskIdAndFileIndex(taskId, i);
                startOffset += downloadTasksFileTemp.getFileSize();
                endOffset += downloadTasksFileTemp.getFileSize();
            }

            int startPieceIndex = Math.max(0, (int) (startOffset / pieceLength));
            int endPieceIndex = Math.min(torrentHandle.pieceCount() - 1, (int) (endOffset / pieceLength) + 1);


            int nowStartIndex = startPieceIndex;


            long thisStart = start;

            while (true) {

                int endIndex = Math.min(nowStartIndex + (splitAmount - 1), endPieceIndex);
                thisStart = _readByteRange(os, torrentHandle, thisStart, nowStartIndex, endIndex, pieceLength, startOffset, file, pieceAmount);
                if (endIndex >= endPieceIndex) {
                    break;
                }
                nowStartIndex = nowStartIndex + splitAmount;
            }
        }


    }

    /**
     * @param os              输出流
     * @param handle          下载进程句柄
     * @param thisStart       文件开始的字节下标
     * @param startPieceIndex 开始的分片下标
     * @param endPieceIndex   结束的分片下标
     * @param pieceLength     每个分片的长度
     * @param startOffset     开始的文件字节下标（在整个torrent文件中）
     * @param file            文件
     */
    private long _readByteRange(OutputStream os, TorrentHandle handle, long thisStart, int startPieceIndex, int endPieceIndex, long pieceLength, long startOffset, File file, long pieceAmount) throws IOException {

        boolean isOrder = true;
        int count = 0;
        long currStart = thisStart;
        // 查询对应的piece是否已下载
        for (int index = startPieceIndex; index <= endPieceIndex; index++) {
            if (!handle.havePiece(index)) {
                log.info("正在设置 piece：{}优先级最高", index);
                // 优先级
                handle.piecePriority(index, PiecePriority.SEVEN);


                isOrder = false;
            } else {
                if (isOrder) {

                    long thisEnd = thisStart + (pieceLength - (startOffset % pieceLength) + pieceLength * (count++));
                    log.info("正在传输第{}块的数据,start:{},end:{}", index, currStart, thisEnd);
                    FileUtils.copy(file, os, currStart, thisEnd);
                    currStart = thisEnd + 1;
                    startPieceIndex = index + 1;
                }

            }
        }
        for (int i = 1; i <= splitAmount; i++) {

            int nextPiece = (int) Math.min(endPieceIndex + i, pieceAmount - 1);

            if (Objects.equals(nextPiece, endPieceIndex)) {
                break;
            }

            if (!handle.havePiece(nextPiece)) {
                handle.piecePriority(nextPiece, PiecePriority.FIVE);
            }
        }
        for (int index = startPieceIndex; index <= endPieceIndex; index++) {
            // 等待piece下载完成
            while (true) {
                try {
                    Thread.sleep(1000); // 每秒检查一次
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("等待piece下载时被中断", e);
                }

                if (handle.havePiece(index)) {
                    // 所需piece已下载，这个piece 的数据（通过start和end计算偏移量）

                    //TODO 合并为一个一起发送
                    long thisEnd = thisStart + (pieceLength - (startOffset % pieceLength) + pieceLength * (count++));
                    log.info("正在传输第{}块的数据,start:{},end:{}", index, currStart, thisEnd);
                    FileUtils.copy(file, os, currStart, thisEnd);
                    currStart = thisEnd + 1;
                    break;
                }
            }

        }
        for (int i = 1; i <= splitAmount; i++) {

            int nextPiece = (int) Math.min(endPieceIndex + i, pieceAmount - 1);

            if (Objects.equals(nextPiece, endPieceIndex)) {
                break;
            }
            if (!handle.havePiece(nextPiece)) {
                handle.piecePriority(nextPiece, PiecePriority.SEVEN);
            }
        }
        return currStart;
    }

    @Override
    public void pause(Long taskId) {
        TorrentHandle torrentHandle = getTorrentHandle(taskId);
        if (torrentHandle != null) {
            torrentHandle.pause();
        }
    }

    @Override
    public void stop(Long taskId) {
        TorrentHandle torrentHandle = this.getTorrentHandle(taskId);
        if (torrentHandle != null) {
            torrentHandle.stop();
            downloadEventService.removeTaskStatus(torrentHandle);
        }
    }

    @Override
    public void cancel(Long taskId) {
        TorrentHandle torrentHandle = this.getTorrentHandle(taskId);
        if (torrentHandle != null) {
            downloadEventService.removeTaskStatus(torrentHandle);
            torrentHandle.cancel();
        }
    }

    @Override
    public void stopSeeds(Long taskId) {
        TorrentHandle torrentHandle = this.getTorrentHandle(taskId);
        if (torrentHandle != null) {
            DownloadTaskStatusVO taskStatus = downloadEventService.getTaskStatus(torrentHandle.infoHashHex());
            if (taskStatus != null) {
                taskStatus.setNeedSeeds(false);
            }
            if (torrentHandle.getStatus() == TorrentStatus.SEEDING) {
                torrentHandle.stop();
            } else {
                throw new RuntimeException("任务还未完成");
            }
        }
    }


    @Override
    public void startSeeds(Long taskId) {
        TorrentHandle torrentHandle = this.getTorrentHandle(taskId);


        if (torrentHandle != null) {
            DownloadTaskStatusVO taskStatus = downloadEventService.getTaskStatus(torrentHandle.infoHashHex());

            if (taskStatus != null) {
                taskStatus.setNeedSeeds(true);
            }
            if (torrentHandle.getStatus() == TorrentStatus.FINISHED || torrentHandle.getStatus() == TorrentStatus.STOPPED) {
                torrentHandle.start();

            } else {
                throw new RuntimeException("任务还未完成");
            }
        }

    }

    @Override
    public List<DownloadTasks> selectList(DownloadTasksVO downloadTasksVO) {
        return downloadTasksService.list(new QueryWrapper<DownloadTasks>().in(CollectionUtils.isNotEmpty(downloadTasksVO.getLibraryIdList()), "library_id", downloadTasksVO.getLibraryIdList()).like(StringUtils.isNotEmpty(downloadTasksVO.getKeyword()), "name", downloadTasksVO.getKeyword()));
    }

    @Override
    @Transactional
    public void delete(DeleteDownloadTaskRequestVO operateDownloadTaskRequestVO) {
        downloadTasksService.cancel(operateDownloadTaskRequestVO.getTaskId());

        DownloadTasks downloadTasks = downloadTasksService.getById(operateDownloadTaskRequestVO.getTaskId());
        List<DownloadTasksFile> downloadTasksFiles = downloadTasksFileService.selectByTaskId(downloadTasks.getId());

        downloadTasksService.removeById(downloadTasks);
        for (DownloadTasksFile downloadTasksFile : downloadTasksFiles) {
            downloadTasksFileService.removeById(downloadTasksFile.getId());
        }
        if (operateDownloadTaskRequestVO.getNeedDeleteFiles() && downloadTasks.getName() != null) {
            File file = new File(downloadTasks.getDownloadPath(), downloadTasks.getName());
            if (file.exists()) {
                try {
                    if (file.isDirectory()) {
                        org.apache.commons.io.FileUtils.deleteDirectory(file);
                    } else {
                        org.apache.commons.io.FileUtils.delete(file);
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
            File resumeFile = getResumeFile(downloadTasks);

            if (!resumeFile.exists()) {
                return;
            }
            try {
                org.apache.commons.io.FileUtils.delete(resumeFile);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        }

    }

    @Override
    public CurrentTaskInfoVO taskInfo(Long taskId) {
        DownloadTasks downloadTasks = downloadTasksService.getById(taskId);
        DownloadTaskStatusVO downloadTaskStatusVO = downloadEventService.getTaskStatus(downloadTasks.getInfoHash());
        TorrentHandle torrentHandle = getTorrentHandle(downloadTasks.getInfoHash());
        CurrentTaskInfoVO currentTaskInfoVO = new CurrentTaskInfoVO();
        currentTaskInfoVO.setTaskName(downloadTasks.getName());
        currentTaskInfoVO.setTotalSize(downloadTasks.getTotalSize());
        currentTaskInfoVO.setNeedDownloadFileSize(downloadTasks.getNeedDownloadFileSize());
        currentTaskInfoVO.setFileCount(downloadTasks.getFileCount());

        currentTaskInfoVO.setTotalUpload(torrentHandle.totalUpload());
        currentTaskInfoVO.setTotalDownload(torrentHandle.totalDownload());
        currentTaskInfoVO.setShareRatio(torrentHandle.shareRatio());
        currentTaskInfoVO.setNeedDownloadFileCount(downloadTasks.getNeedDownloadFileCount());
        currentTaskInfoVO.setCompleteFileCount(downloadTaskStatusVO.getCompleteFileCount());
// TODO               currentTaskInfoVO.setPeerAmount(torrentHandle.status().numPeers());
// TODO               currentTaskInfoVO.setSeedAmount(torrentHandle.status().numSeeds());
        currentTaskInfoVO.setPieceAmount(torrentHandle.pieceCount());
//                currentTaskInfoVO.setCompleteAmount(torrentHandle.status().numComplete());
//                currentTaskInfoVO.setUploadAmount(torrentHandle.status().numUploads());
//                currentTaskInfoVO.setConnectionAmount(torrentHandle.status().numConnections());
        currentTaskInfoVO.setProgress(torrentHandle.progress());
        currentTaskInfoVO.setInfoHash(downloadTasks.getInfoHash());

        currentTaskInfoVO.setPieceAmount(torrentHandle.pieceCount());
        currentTaskInfoVO.setDownloadDonePieces(torrentHandle.downloadDonePieces());
        currentTaskInfoVO.setDownloadingPieces(torrentHandle.downloadingPieces());

        return currentTaskInfoVO;

    }

    @Override
    public TorrentHandle getTorrentHandle(Long taskId) {
        DownloadTasks downloadTasks = downloadTasksService.getById(taskId);
        return taskManager.getTorrentHandle(downloadTasks.getInfoHash());
    }

    @Override
    public TorrentHandle getTorrentHandle(String infoHash) {
        return taskManager.getTorrentHandle(infoHash);
    }

    @Override
    public void resume(Long taskId) {
        TorrentHandle torrentHandle = getTorrentHandle(taskId);
        torrentHandle.resume();

    }


    @Override
    public DownloadTasks getByInfoHash(String hex) {
        return downloadTasksService.getOne(new LambdaQueryWrapper<DownloadTasks>().eq(DownloadTasks::getInfoHash, hex));
    }


    @Override
    public DownloadTasks getByMagnetUrl(String magnetUrl) {
        return downloadTasksService.getOne(new LambdaQueryWrapper<DownloadTasks>().eq(DownloadTasks::getMagnetUrl, magnetUrl));
    }
}




