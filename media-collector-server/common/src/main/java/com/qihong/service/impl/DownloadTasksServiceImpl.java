package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.frostwire.jlibtorrent.*;
import com.frostwire.jlibtorrent.swig.torrent_flags_t;
import com.qihong.exception.ServiceException;
import com.qihong.model.constant.SystemKeyEnum;
import com.qihong.model.entity.DownloadTasks;
import com.qihong.model.entity.DownloadTasksFile;
import com.qihong.model.enums.MagnetDownloadTaskStatusEnum;
import com.qihong.model.mapper.DownloadTasksMapper;
import com.qihong.model.vo.*;
import com.qihong.service.AsyncHandleService;
import com.qihong.service.DownloadTasksFileService;
import com.qihong.service.DownloadTasksService;
import com.qihong.service.IConfigService;
import com.qihong.utils.FileUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 *
 */
@Service
@Slf4j
public class DownloadTasksServiceImpl extends ServiceImpl<DownloadTasksMapper, DownloadTasks>
        implements DownloadTasksService, ApplicationRunner {

    @Value("${libtorrent4j.path:}")
    private String dllPath;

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


    private SessionManager sessionManager;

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
//        log.info("正在初始化torrent");
//        log.info("torrent4jDll is {}", dllPath);
//        if (StringUtils.isEmpty(dllPath)) {
//            return;
//        }
//        if (!FileUtils.isExist(dllPath)) {
//            return;
//        }
//        System.setProperty("libtorrent4j.jni.path", dllPath);
        try {
            log.info("Using libtorrent version: {}", LibTorrent.version());
        } catch (Exception e) {
            log.error("error is ", e);
        }
        sessionManager = new SessionManager();


        sessionManager.addListener(downloadEventService);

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


        sessionManager.start();
//        sessionManager.applySettings(settings);
        //初始化所有的正在下载的任务

        asyncHandleService.runSqlTask((o) -> {
            config();
            List<DownloadTasks> downloadTasksList = downloadTasksService.list();
            for (DownloadTasks downloadTasks : downloadTasksList) {
                DownloadTasksConfigVO config = getConfig();
                if (config.getNeedSeeds()) {
                    downloadTasksService.start(downloadTasks.getId());
                } else if (!Objects.equals(downloadTasks.getFinished(), 1)) {
                    downloadTasksService.start(downloadTasks.getId());
                }

            }
        });


        log.info("初始化torrent结束");
    }

    private String getIface(String inetAddress, int portRangeFirst) {
        String iface;
//        if (inetAddress.equals(SessionSettings.DEFAULT_INETADDRESS)) {
        iface = "0.0.0.0:%1$d,[::]:%1$d";

//        } else {
//            /* IPv6 test */
//            if (inetAddress.contains(":"))
//                iface = "[" + inetAddress + "]";
//            else
//                iface = inetAddress;
//
//            iface = iface + ":%1$d";
//        }

        return String.format(iface, portRangeFirst);
    }


    @Data
    public static class DownloadTasksConfigVO {
        private String downloadPath;
        private Integer maxDownloadSpeed = -1;
        private Integer maxUploadSpeed = -1;
        private String maxConcurrentDownloads;
        private String portRange;
        private String proxy;
        private String connectionTimeout;
        private String maxConnections;
        /**
         * 是否做种
         */
        private Boolean needSeeds = false;
        private Boolean dhtEnabled = false;
        private Boolean pexEnabled = false;
        private Boolean lsdEnabled = false;
        private String encryptionMode = "preferred";
        private String uploadSlots;
        private String seedRatioLimit;
        private String diskCacheSize;
        private Boolean fileAllocation = false;
        private String filePriority;
        private String postDownloadAction = "none";
        private String scheduledTasks;
        private Boolean autoDeleteSeed = false;
    }

    @Override
    public void config() {
        if (!isEnabled()) {
            return;
        }
        DownloadTasksConfigVO downloadTasksConfigVO = getConfig();
        if (downloadTasksConfigVO.getMaxDownloadSpeed() > 0) {
            sessionManager.downloadRateLimit(downloadTasksConfigVO.getMaxDownloadSpeed() * 1024);
        }

        if (downloadTasksConfigVO.getMaxUploadSpeed() > 0) {
            sessionManager.uploadRateLimit(downloadTasksConfigVO.getMaxUploadSpeed() * 1024);
        }
        if (downloadTasksConfigVO.getNeedSeeds()) {
            // 启动已完成并且不在运行的
            List<DownloadTasks> completedTasks = downloadTasksService.selectFinished();
            for (DownloadTasks task : completedTasks) {
                TorrentHandle handle = getHandleByMagnet(task.getMagnetUrl());
//                TorrentHandle handle = sessionManager.find(task.getInfoHash());
                if (handle == null) {
                    downloadTasksService.startSeed(task.getId());
                }
            }
        } else {
            // 关闭已完成的
            List<DownloadTasks> completedTasks = downloadTasksService.selectFinished();
            for (DownloadTasks task : completedTasks) {
                TorrentHandle handle = getHandleByMagnet(task.getMagnetUrl());
                if (handle != null) {
                    downloadTasksService.pause(task.getId());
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
    public DownloadTasks addMagnet(AddDownloadTaskRequestVO addDownloadTaskRequestVO) {
        String magnetUrl = addDownloadTaskRequestVO.getUrl();

        if (!isEnabled()) {
            throw new RuntimeException("下载服务不可用");
        }
        DownloadTasks downloadTasksDb = downloadTasksService.getByMagnetUrl(magnetUrl);
        if (downloadTasksDb != null) {
            downloadTasksService.start(downloadTasksDb.getId());
            return downloadTasksDb;
        }


        DownloadTasks downloadTasks = new DownloadTasks();
        downloadTasks.setMagnetUrl(magnetUrl);
        downloadTasks.setType(1);

        byte[] data = sessionManager.fetchMagnet(magnetUrl, 30, new File("/tmp"));
        TorrentInfo torrentInfo = new TorrentInfo(data);
        downloadTasks.setTotalSize(torrentInfo.totalSize());
        downloadTasks.setName(torrentInfo.name());
        downloadTasks.setInfoHash(torrentInfo.infoHashV1().toHex());
        downloadTasks.setFileCount(torrentInfo.numFiles());
        downloadTasks.setStatus(MagnetDownloadTaskStatusEnum.WAITING.getType());
        downloadTasks.setPieceAmount(torrentInfo.numPieces());
        //TODO 优化存储位置
        downloadTasks.setDownloadPath(getConfig().getDownloadPath());

        downloadTasks.setPieceLength(torrentInfo.pieceLength());
        downloadTasksService.save(downloadTasks);

        long needDownloadFileSize = 0;
        int needDownloadFileCount = 0;
        for (int i = 0; i < torrentInfo.numFiles(); i++) {
            DownloadTasksFile downloadTasksFile = new DownloadTasksFile();
            downloadTasksFile.setNeedDownload(0);
            downloadTasksFile.setInfoHash(downloadTasks.getInfoHash());
            downloadTasksFile.setTaskId(downloadTasks.getId());
            downloadTasksFile.setDownloadPath(downloadTasks.getDownloadPath());
            downloadTasksFile.setFileSize(torrentInfo.files().fileSize(i));
            downloadTasksFile.setFilePath(torrentInfo.files().filePath(i));
            if (CollectionUtils.isEmpty(addDownloadTaskRequestVO.getFileList())) {
                downloadTasksFile.setNeedDownload(1);
            } else {
                for (String filePath : addDownloadTaskRequestVO.getFileList()) {
                    if (StringUtils.equalsIgnoreCase(filePath, downloadTasksFile.getFilePath())) {
                        downloadTasksFile.setNeedDownload(1);
                        needDownloadFileCount++;
                        needDownloadFileSize += downloadTasksFile.getFileSize();
                    }
                }
            }

            downloadTasksFile.setIndex(i);
            downloadTasksFileService.save(downloadTasksFile);
        }


        downloadTasks.setNeedDownloadFileCount(needDownloadFileCount);
        downloadTasks.setNeedDownloadFileSize(needDownloadFileSize);
        downloadTasksService.updateById(downloadTasks);

        return downloadTasks;
    }

    @Override
    public DownloadTasks magnetInfo(String magnetUrl) {
        if (!isEnabled()) {
            throw new RuntimeException("下载服务不可用");
        }
        DownloadTasks downloadTasks = new DownloadTasks();
        DownloadTasks downloadTasksDb = downloadTasksService.getByMagnetUrl(magnetUrl);
        if (downloadTasksDb != null) {
            downloadTasks.setId(downloadTasksDb.getId());
        }


        downloadTasks.setMagnetUrl(magnetUrl);
        downloadTasks.setType(1);

        byte[] data = sessionManager.fetchMagnet(magnetUrl, 30, new File("/tmp"));
        if (data == null) {
            throw new RuntimeException("未找到该资源信息");
        }
//        BDecodeNode n = BDecodeNode.bdecode(data);
//        System.out.println(n);
        TorrentInfo torrentInfo = new TorrentInfo(data);
        downloadTasks.setTotalSize(torrentInfo.totalSize());
        downloadTasks.setName(torrentInfo.name());
        downloadTasks.setInfoHash(torrentInfo.infoHashV1().toHex());
        downloadTasks.setFileCount(torrentInfo.numFiles());
        downloadTasks.setPieceAmount(torrentInfo.numPieces());
        //TODO 优化存储位置
        downloadTasks.setDownloadPath(getConfig().getDownloadPath());
        downloadTasks.setPieceLength(torrentInfo.pieceLength());
        List<DownloadFileInfo> files = new ArrayList<>();
        for (int i = 0; i < torrentInfo.numFiles(); i++) {
            DownloadFileInfo downloadFileInfo = new DownloadFileInfo();
            downloadFileInfo.setNeedDownload(true);
            downloadFileInfo.setFileSize(torrentInfo.files().fileSize(i));
            downloadFileInfo.setPath(torrentInfo.files().filePath(i));
            downloadFileInfo.setIndex(i);
            files.add(downloadFileInfo);
        }

        downloadTasks.setFileList(files);
        downloadTasks.setTorrentInfo(torrentInfo);
        return downloadTasks;
    }

    /**
     * 启动任务
     */
    @Override
    public void startSeed(Long id) {
        downloadTasksService.start(id);
        DownloadTasks downloadTasksUpdate = new DownloadTasks();
        downloadTasksUpdate.setId(id);
        downloadTasksUpdate.setStatus(MagnetDownloadTaskStatusEnum.SEEDING.getType());
        downloadTasksService.updateById(downloadTasksUpdate);
    }

    @Override
    public void start(Long id) {
        DownloadTasks downloadTasks = downloadTasksService.getById(id);
        log.info("正在启动任务:{}", downloadTasks.getName());
//        sessionManager.download(downloadTasks.getMagnetUrl(), new File(downloadTasks.getDownloadPath()), new torrent_flags_t());
        DownloadTasks downloadTasksNew = downloadTasksService.magnetInfo(downloadTasks.getMagnetUrl());

        List<DownloadTasksFile> downloadTasksFiles = downloadTasksFileService.selectByInfoHash(downloadTasksNew.getInfoHash());
        Priority[] priorities = new Priority[downloadTasksFiles.size()];

        for (DownloadTasksFile downloadTasksFile : downloadTasksFiles) {

            if (Objects.equals(downloadTasksFile.getNeedDownload(), 0)
                    || Objects.equals(downloadTasksFile.getStatus(), MagnetDownloadTaskStatusEnum.FINISHED.getType())) {
                priorities[downloadTasksFile.getIndex()] = Priority.IGNORE;
            } else {
                priorities[downloadTasksFile.getIndex()] = Priority.NORMAL;
            }


        }

        File resumeFile = this.getResumeFile(downloadTasksNew);
        if (!resumeFile.exists()) {
            resumeFile = null;
        }
        sessionManager.download(downloadTasksNew.getTorrentInfo(),
                new File(downloadTasks.getDownloadPath()),
                resumeFile,
//                new Priority[]{Priority.DEFAULT,Priority.IGNORE},
                priorities,
                null,
                new torrent_flags_t());
//                TorrentFlags.AUTO_MANAGED.inv());
//                new torrent_flags_t().and_(TorrentFlags.AUTO_MANAGED.inv()) );

    }

    @Override
    public SessionManager getSessionManager() {
        return sessionManager;
    }

    @Override
    public File getResumeFile(DownloadTasks downloadTasksNew) {
        return new File(downloadTasksNew.getDownloadPath(), downloadTasksNew.getInfoHash() + ".resume");
    }


    public TorrentHandle getHandleByMagnet(String magent) {
        DownloadTasks downloadTasks = magnetInfo(magent);
        return sessionManager.find(downloadTasks.getTorrentInfo().infoHashV1());


    }


    @Override
    public void readByteRange(OutputStream os, Long taskId, Integer fileIndex, long start, long end) throws IOException {
        DownloadTasksFile downloadTasksFile = downloadTasksFileService.getByTaskIdAndFileIndex(taskId, fileIndex);
        if (downloadTasksFile == null) {
            throw new RuntimeException("未找到该文件");
        }
        File file = new File(downloadTasksFile.getDownloadPath(), downloadTasksFile.getFilePath());

        if (Objects.equals(downloadTasksFile.getStatus(), MagnetDownloadTaskStatusEnum.FINISHED.getType())) {
            // 直接返回文件的start end
            FileUtils.copy(file, os, start, end);
        } else {
            DownloadTasks downloadTasks = downloadTasksService.getById(taskId);
            // 确定piece范围
            long pieceLength = downloadTasks.getPieceLength();
            long pieceAmount = downloadTasks.getPieceAmount();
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
            int endPieceIndex = Math.min(downloadTasks.getPieceAmount() - 1, (int) (endOffset / pieceLength) + 1);


            int nowStartIndex = startPieceIndex;
            TorrentHandle handle = this.getHandleByMagnet(downloadTasks.getMagnetUrl());
            if (handle == null) {
                downloadTasksService.start(taskId);
                handle = this.getHandleByMagnet(downloadTasks.getMagnetUrl());
            }

            long thisStart = start;

            while (true) {

                int endIndex = Math.min(nowStartIndex + (splitAmount - 1), endPieceIndex);
                thisStart = _readByteRange(os, handle, thisStart, nowStartIndex, endIndex, pieceLength, startOffset, file, pieceAmount);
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
     * @param startPieceIndex 开始的piece下标
     * @param endPieceIndex   结束的piece下标
     * @param pieceLength     每个piece的长度
     * @param startOffset     开始的文件字节下标（在整个torrent文件中）
     * @param file            文件
     */
    private long _readByteRange(OutputStream os,
                                TorrentHandle handle,
                                long thisStart,
                                int startPieceIndex,
                                int endPieceIndex,
                                long pieceLength,
                                long startOffset,
                                File file,
                                long pieceAmount
    ) throws IOException {

        boolean isOrder = true;
        int count = 0;
        long currStart = thisStart;
        // 查询对应的piece是否已下载
        for (int index = startPieceIndex; index <= endPieceIndex; index++) {
            if (!handle.isValid()) {
                throw new ServiceException("失效的句柄");
            } else if (!handle.havePiece(index)) {
                log.info("正在设置 piece：{}优先级最高", index);
                handle.piecePriority(index, Priority.SEVEN);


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
            if (!handle.isValid()) {
                throw new ServiceException("失效的句柄");
            }
            if (!handle.havePiece(nextPiece)) {
                handle.piecePriority(nextPiece, Priority.FIVE);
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
                if (!handle.isValid()) {
                    throw new ServiceException("失效的句柄");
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
            if (!handle.isValid()) {
                throw new ServiceException("失效的句柄");
            }
            if (!handle.havePiece(nextPiece)) {
                handle.piecePriority(nextPiece, Priority.SEVEN);
            }
        }
        return currStart;
    }

    @Override
    public void pause(Long taskId) {
        DownloadTasks downloadTasks = downloadTasksService.getById(taskId);
//        TorrentHandle torrentHandle = getHandle(downloadTasks.getInfoHash());
        TorrentHandle torrentHandle = getHandleByMagnet(downloadTasks.getMagnetUrl());
        if (torrentHandle != null) {
            torrentHandle.pause();
//            sessionManager.remove(torrentHandle);
        }
    }

    @Override
    public List<DownloadTasks> selectList(DownloadTasksVO downloadTasksVO) {

        return downloadTasksService.list(new QueryWrapper<DownloadTasks>().like(StringUtils.isNotEmpty(downloadTasksVO.getKeyword()), "name", downloadTasksVO.getKeyword()));
    }

    @Override
    @Transactional
    public void delete(DeleteDownloadTaskRequestVO operateDownloadTaskRequestVO) {
        downloadTasksService.pause(operateDownloadTaskRequestVO.getTaskId());

        DownloadTasks downloadTasks = downloadTasksService.getById(operateDownloadTaskRequestVO.getTaskId());
        List<DownloadTasksFile> downloadTasksFiles = downloadTasksFileService.selectByTaskId(downloadTasks.getId());

        downloadTasksService.removeById(downloadTasks);
        for (DownloadTasksFile downloadTasksFile : downloadTasksFiles) {
            downloadTasksFileService.removeById(downloadTasksFile.getId());
        }
        if (operateDownloadTaskRequestVO.getNeedDeleteFiles()) {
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
        CurrentTaskInfoVO currentTaskInfoVO = new CurrentTaskInfoVO();
        if (Objects.equals(downloadTasks.getStatus(), 1)) {
            TorrentHandle torrentHandle = getHandleByMagnet(downloadTasks.getMagnetUrl());
            if (torrentHandle != null) {
                currentTaskInfoVO.setPeerAmount(torrentHandle.status().numPeers());
                currentTaskInfoVO.setSeedAmount(torrentHandle.status().numSeeds());
                currentTaskInfoVO.setPieceAmount(torrentHandle.status().numPieces());
                currentTaskInfoVO.setCompleteAmount(torrentHandle.status().numComplete());
                currentTaskInfoVO.setUploadAmount(torrentHandle.status().numUploads());
                currentTaskInfoVO.setConnectionAmount(torrentHandle.status().numConnections());
                currentTaskInfoVO.setProgress((double) torrentHandle.status().progress());
            }
        }

        return currentTaskInfoVO;

    }

    @Override
    public void resume(Long taskId) {

//        DownloadTasks downloadTasks = downloadTasksService.getById(taskId);
//        TorrentHandle torrentHandle = getHandleByMagnet(downloadTasks.getMagnetUrl());
//        if (torrentHandle != null) {
//            torrentHandle.resume();
//        }else{
        downloadTasksService.start(taskId);
//        }

    }


    @Override
    public List<DownloadTasks> selectByStatus(Integer status) {
        return downloadTasksService.list(new LambdaQueryWrapper<DownloadTasks>().eq(DownloadTasks::getStatus, status));
    }

    @Override
    public List<DownloadTasks> selectFinished() {
        return downloadTasksService.list(new LambdaQueryWrapper<DownloadTasks>().eq(DownloadTasks::getFinished, 1));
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




