package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.DownloadTasks;
import com.qihong.model.entity.DownloadTasksFile;
import com.qihong.model.mapper.DownloadTasksMapper;
import com.qihong.model.vo.*;
import com.qihong.service.AsyncHandleService;
import com.qihong.service.DownloadTasksFileService;
import com.qihong.service.DownloadTasksService;
import com.qihong.service.MessageService;
import com.qihong.utils.FileUtils;
import com.qihong.utils.JsonUtils;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.libtorrent4j.*;
import org.libtorrent4j.alerts.*;
import org.libtorrent4j.swig.torrent_flags_t;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 *
 */
@Service
@Slf4j
public class DownloadTasksServiceImpl extends ServiceImpl<DownloadTasksMapper, DownloadTasks>
        implements DownloadTasksService {

    @Value("${libtorrnet4j.path:}")
    private String dllPath;

    private Boolean enabled = false;


    @Autowired
    private MessageService messageService;

    /**
     * 进度通知间隔
     */
    private final Integer progressNoticeInterval = 1000;
    private final Integer resumeInterval = 5000;
    /**
     * 每次下载的数量
     */
    private final int splitAmount = 20;

    private Map<String, TorrentHandle> taskHandles = new ConcurrentHashMap<>();
    private Map<String, TaskInfoVO> taskInfos = new ConcurrentHashMap<>();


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

    @Data
    public static class TaskInfoVO {
        private String downloadPath;
        private File resumePath;
        private Long resumeLiftTime = System.currentTimeMillis();
        private Long progressLifeTime = System.currentTimeMillis();
        private Long resumeSaveTime = System.currentTimeMillis();
        /**
         * 上一个进度的下载量
         */
        private Long lastProgressDownloaded = 0L;
        /**
         * 当前状态
         */
        private TorrentStatus.State state;

    }

    @PostConstruct
    public void init() {
        if (StringUtils.isEmpty(dllPath)) {
            enabled = false;
            return;
        }
        if (!FileUtils.isExist(dllPath)) {
            enabled = false;
            return;
        }
        log.info("正在初始化torrent");
        System.setProperty("libtorrent4j.jni.path", dllPath);
        try {
            log.info("Using libtorrent version: {}", LibTorrent.version());
        } catch (Exception e) {
            log.error("error is ", e);
        }
        sessionManager = new SessionManager();


        AlertListener listener = this.getAlertListener();
        sessionManager.addListener(listener);
        enabled = true;
        sessionManager.start();
        //初始化所有的正在下载的任务

        asyncHandleService.runSqlTask((o) -> {
            List<DownloadTasks> downloadTasksList = downloadTasksService.list();
            for (DownloadTasks downloadTasks : downloadTasksList) {
                if (!Objects.equals(downloadTasks.getStatus(), 2)) {
                    downloadTasksService.start(downloadTasks.getId());
                }

            }
        });


        log.info("初始化torrent结束");

    }

    private AlertListener getAlertListener() {
        return new AlertListener() {
            @Override
            public int[] types() {
                return null;
            }


            @Override
            public void alert(Alert<?> alert) {
                AlertType type = alert.type();
                switch (type) {
                    case ADD_TORRENT -> {
                        AddTorrentAlert addTorrentAlert = (AddTorrentAlert) alert;
                        TorrentHandle handle = addTorrentAlert.handle();
                        log.info("任务：{} ADD_TORRENT", addTorrentAlert.torrentName());

                        String hex = handle.infoHash().toHex();
                        taskHandles.put(hex, handle);
                        DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(hex);

                        TaskInfoVO taskInfoVO = new TaskInfoVO();
                        taskInfoVO.setDownloadPath(downloadTasks.getDownloadPath());
                        taskInfoVO.setResumePath(getResumeFile(downloadTasks));
                        taskInfos.put(hex, taskInfoVO);
                        //设置哪些文件需要下载(设置文件优先级
                        if (Objects.equals(downloadTasks.getStatus(), 1)) {
                            handle.resume();
                        }

                    }
                    case LOG -> {
                        LogAlert logAlert = (LogAlert) alert;
                        log.info("torrent LOG:{}", logAlert.logMessage());
                    }
                    case METADATA_FAILED -> {
                        if (alert instanceof MetadataFailedAlert metadataFailedAlert) {
                            log.info("任务：{} METADATA_FAILED", metadataFailedAlert.torrentName());
                        } else {
                            log.error("错误的类型");
                        }
                    }
                    case TORRENT_PAUSED -> {
                        TorrentPausedAlert torrentPausedAlert = (TorrentPausedAlert) alert;
                        TorrentHandle handle = torrentPausedAlert.handle();
                        String hex = handle.infoHash().toHex();
                        DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(hex);
                        log.info("任务：{} TORRENT_PAUSED", torrentPausedAlert.torrentName());
                        if (downloadTasks != null) {
                            // 数据库暂停
                            DownloadTasks downloadTasksUpdate = new DownloadTasks();
                            downloadTasksUpdate.setId(downloadTasks.getId());
                            downloadTasksUpdate.setStatus(3);
                            downloadTasksService.updateById(downloadTasksUpdate);

                            //直接删除该任务（否则会自动重启？
                            sessionManager.remove(handle);

                            DownloadTaskNoticeVO downloadTaskNoticeVO = new DownloadTaskNoticeVO();
                            downloadTaskNoticeVO.setStatus(3);
                            downloadTaskNoticeVO.setDownloadSpeed(0L);
                            downloadTaskNoticeVO.setInfoHash(hex);
                            messageService.noticeDownloadTaskProgress(downloadTaskNoticeVO);
                        }

                    }
                    case TORRENT_RESUMED -> {

                        TorrentResumedAlert torrentResumedAlert = (TorrentResumedAlert) alert;
                        TorrentHandle handle = torrentResumedAlert.handle();
                        log.info("任务：{} TORRENT_RESUMED", torrentResumedAlert.torrentName());

                        String hex = handle.infoHash().toHex();
                        DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(hex);
                        if (downloadTasks != null && !Objects.equals(downloadTasks.getStatus(), 2)) {

                            // 数据库暂停
                            DownloadTasks downloadTasksUpdate = new DownloadTasks();
                            downloadTasksUpdate.setId(downloadTasks.getId());
                            downloadTasksUpdate.setStatus(1);
                            downloadTasksService.updateById(downloadTasksUpdate);

                            DownloadTaskNoticeVO downloadTaskNoticeVO = new DownloadTaskNoticeVO();
                            downloadTaskNoticeVO.setDownloadSpeed(0L);
                            downloadTaskNoticeVO.setStatus(1);
                            downloadTaskNoticeVO.setInfoHash(hex);
                            messageService.noticeDownloadTaskProgress(downloadTaskNoticeVO);
                        }
                    }
                    case SAVE_RESUME_DATA -> {
                        SaveResumeDataAlert resumeAlert = (SaveResumeDataAlert) alert;
                        TorrentHandle handle = resumeAlert.handle();
                        String infoHash = handle.infoHash().toHex();
                        TaskInfoVO taskInfoVO = taskInfos.get(infoHash);
                        if (taskInfoVO != null) {
                            long l1 = System.currentTimeMillis();
                            if (taskInfoVO.getResumeSaveTime() + resumeInterval < l1) {
                                log.debug("任务：{} ,SAVE_RESUME_DATA peers:{} seeds:{}", resumeAlert.torrentName(), ((SaveResumeDataAlert) alert).handle().status().numPeers(), ((SaveResumeDataAlert) alert).handle().status().numSeeds());
                                // 以infohash为文件名保存
                                byte[] bytes = AddTorrentParams.writeResumeDataBuf(resumeAlert.params());
//                        log.info(Entry.bdecode(bytes).toString());
                                taskInfoVO.setResumeSaveTime(System.currentTimeMillis());
                                FileUtils.write(bytes, taskInfoVO.getResumePath());
                                long totalDownload = handle.status().allTimeDownload();
                                int seeds = handle.status().numSeeds();
                                int peers = handle.status().numPeers();
                                long totalUpload = handle.status().allTimeUpload();
                                double progress = handle.status().progress();
                                long[] fileProgress = handle.fileProgress();

                                long downloadSpeed = (totalDownload / (handle.status().activeDuration() / 1000));

                                asyncHandleService.runSqlTask(o -> {
                                    DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(infoHash);
                                    DownloadTasks downloadTasksUpdate = new DownloadTasks();

                                    downloadTasksUpdate.setId(downloadTasks.getId());
                                    downloadTasksUpdate.setSeeders(seeds);
                                    downloadTasksUpdate.setPeers(peers);
                                    downloadTasksUpdate.setDownloaded(totalDownload);
                                    downloadTasksUpdate.setUploaded(totalUpload);
                                    downloadTasksUpdate.setProgress(progress);
                                    downloadTasksUpdate.setDownloadSpeed(downloadSpeed);
                                    downloadTasksService.updateById(downloadTasksUpdate);


                                    List<DownloadTasksFile> downloadTasksFiles = downloadTasksFileService.selectByTaskId(downloadTasks.getId());

                                    for (int i = 0; i < fileProgress.length; i++) {
                                        long fileProgress1 = fileProgress[i];

                                        if (fileProgress1 <= 0) {
                                            continue;
                                        }

                                        for (DownloadTasksFile downloadTasksFile : downloadTasksFiles) {
                                            if (downloadTasksFile.getIndex() == i) {
                                                DownloadTasksFile downloadTasksFileUpdate = new DownloadTasksFile();
                                                downloadTasksFileUpdate.setId(downloadTasksFile.getId());
                                                downloadTasksFileUpdate.setDownloaded(fileProgress1);
                                                downloadTasksFileUpdate.setProgress(fileProgress1 / (double) downloadTasksFile.getFileSize());
                                                downloadTasksFileService.updateById(downloadTasksFileUpdate);
                                            }
                                        }

                                    }
                                });

                            }
                        }


                    }
                    case FILE_COMPLETED -> {
                        FileCompletedAlert fileCompletedAlert = (FileCompletedAlert) alert;
                        log.info("任务：{} 其中一个文件下载完成", fileCompletedAlert.torrentName());

                        int fileIndex = fileCompletedAlert.index();

                        TorrentHandle handle = fileCompletedAlert.handle();
//                        DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(hex);
                        DownloadTasksFile downloadTasksFile = downloadTasksFileService.getByInfoHashAndIndex(handle.infoHash().toHex(), fileIndex);
                        if (!Objects.equals(downloadTasksFile.getNeedDownload(), 1)) {
                            return;
                        }
                        DownloadTasksFile downloadTasksFileUpdate = new DownloadTasksFile();
                        downloadTasksFileUpdate.setId(downloadTasksFile.getId());
                        downloadTasksFileUpdate.setStatus(2);
                        downloadTasksFileService.updateById(downloadTasksFileUpdate);
                        handle.filePriority(fileIndex, Priority.IGNORE);

                        DownloadTasks downloadTasksUpdate = new DownloadTasks();

                        downloadTasksUpdate.setId(downloadTasksFile.getTaskId());
                        downloadTasksUpdate.setCompleteFileCount(downloadTasksFileService.countByTaskIdAndStatus(downloadTasksFile.getTaskId(), 2));
                        downloadTasksService.updateById(downloadTasksUpdate);
                        log.info("FILE_COMPLETED:{}", fileCompletedAlert.index());


                    }
                    case FILE_PROGRESS -> {
                        FileProgressAlert fileProgressAlert = (FileProgressAlert) alert;
                        log.info("任务：{} FILE_PROGRESS", fileProgressAlert.torrentName());

                    }
                    case METADATA_RECEIVED -> {
                        MetadataReceivedAlert metadataReceivedAlert = (MetadataReceivedAlert) alert;
                        TorrentHandle handle = metadataReceivedAlert.handle();
                        log.info("任务：{} METADATA_RECEIVED ,numPeers:{},numSeeds:{}",
                                metadataReceivedAlert.torrentName(), handle.status().numPeers(), handle.status().numSeeds());


                    }
                    case DHT_STATS -> {
                        DhtStatsAlert dhtStatsAlert = (DhtStatsAlert) alert;
                        log.info("任务：{} DHT_STATS", dhtStatsAlert);
                    }
                    case PEER_INFO -> {
                        PeerInfoAlert peerInfoAlert = (PeerInfoAlert) alert;
                        log.info("任务：{} PEER_INFO", peerInfoAlert.torrentName());
                    }
                    case BLOCK_UPLOADED -> {
                        BlockUploadedAlert blockUploadedAlert = (BlockUploadedAlert) alert;
                        log.debug("任务：{} BLOCK_UPLOADED", blockUploadedAlert.torrentName());
                    }
                    case PIECE_AVAILABILITY -> {
                        PieceAvailabilityAlert pieceAvailabilityAlert = (PieceAvailabilityAlert) alert;
                        log.info("任务：{} PIECE_AVAILABILITY", pieceAvailabilityAlert.torrentName());
                    }
                    case PIECE_INFO -> {
                        PieceInfoAlert pieceInfoAlert = (PieceInfoAlert) alert;
                        log.info("任务：{} PIECE_INFO", pieceInfoAlert.torrentName());
                    }
                    case PIECE_FINISHED -> {
                        //块下载完成
                        PieceFinishedAlert pieceFinishedAlert = (PieceFinishedAlert) alert;
                        TorrentHandle handle = pieceFinishedAlert.handle();
                        log.debug("任务：{} PIECE_FINISHED pieceIndex:{}", pieceFinishedAlert.torrentName(), pieceFinishedAlert.pieceIndex());
                        progressUpdate(handle, pieceFinishedAlert.torrentName());
                    }
                    case BLOCK_FINISHED -> {
                        BlockFinishedAlert a = (BlockFinishedAlert) alert;
                        TorrentHandle handle = a.handle();
//                        log.debug("pieceIndex:{},blockIndex:{} Progress: {} for torrent name: {}", a.pieceIndex(), a.blockIndex(), handle.status().progress(), a.torrentName());
//                        log.info("pieceIndex:{},blockIndex:{} Progress: {} for torrent name: {}", a.pieceIndex(), a.blockIndex(), (int) (handle.status().progress() * 100), a.torrentName());
//                        log.info("当前进度{}", handle.status().progress());
                        progressUpdate(handle, a.torrentName());

                    }
                    case STATE_UPDATE -> {
                        StateUpdateAlert a = (StateUpdateAlert) alert;

                        List<TorrentStatus> status = a.status();
                        for (TorrentStatus s : status) {
                            log.info("任务 ： status: {}", JsonUtils.toJson(s));
                        }

                    }
                    case STATE_CHANGED -> {
                        StateChangedAlert stateChangedAlert = (StateChangedAlert) alert;

                        String infoHex = ((StateChangedAlert) alert).handle().infoHash().toHex();
                        log.info("任务：{} STATE_CHANGED , pre:{},now:{}", stateChangedAlert.torrentName(), stateChangedAlert.getPrevState().name(), stateChangedAlert.getState().name());
                        TaskInfoVO taskInfoVO = taskInfos.get(infoHex);

                        if (taskInfoVO != null) {
                            taskInfoVO.setState(stateChangedAlert.getState());
                        }
                    }
                    case TORRENT_CHECKED -> {
                        TorrentCheckedAlert torrentCheckedAlert = (TorrentCheckedAlert) alert;
                        log.info("任务：{} TORRENT_CHECKED", torrentCheckedAlert.torrentName());
                    }


                    case SAVE_RESUME_DATA_FAILED -> {
                        SaveResumeDataFailedAlert saveResumeDataFailedAlert = (SaveResumeDataFailedAlert) alert;
                        log.info("任务：{} SAVE_RESUME_DATA_FAILED", saveResumeDataFailedAlert.torrentName());
                    }
                    case PEER_CONNECT -> {
                        PeerConnectAlert peerConnectAlert = (PeerConnectAlert) alert;
                        String torrentName = peerConnectAlert.torrentName();
                        if (StringUtils.startsWith(torrentName, "fetch_magnet")) {
                            return;
                        }
                        log.debug("任务：{}  PEER_CONNECT:{}", torrentName, peerConnectAlert.endpoint());
                    }
                    case PEER_DISCONNECTED -> {
                        PeerDisconnectedAlert peerDisconnectedAlert = (PeerDisconnectedAlert) alert;
                        String torrentName = peerDisconnectedAlert.torrentName();
                        if (StringUtils.startsWith(torrentName, "fetch_magnet")) {
                            return;
                        }
                        log.debug("任务：{}  PEER_DISCONNECTED :{}", torrentName, peerDisconnectedAlert.endpoint());
                    }
                    case TORRENT_FINISHED -> {
                        TorrentFinishedAlert torrentFinishedAlert = (TorrentFinishedAlert) alert;
                        log.info("任务：{} TORRENT_FINISHED", torrentFinishedAlert.torrentName());
                        DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(torrentFinishedAlert.handle().infoHash().toHex());
                        DownloadTasks downloadTasksUpdate = new DownloadTasks();
                        downloadTasksUpdate.setId(downloadTasks.getId());
                        downloadTasksUpdate.setStatus(2);
                        downloadTasksUpdate.setCompleteTime(new Date());
                        downloadTasksService.updateById(downloadTasksUpdate);
                        taskHandles.remove(torrentFinishedAlert.handle().infoHash().toHex());
                        DownloadTaskNoticeVO downloadTaskNoticeVO = new DownloadTaskNoticeVO();
                        downloadTaskNoticeVO.setProgress(1.0F);
                        downloadTaskNoticeVO.setName(downloadTasks.getName());
                        downloadTaskNoticeVO.setStatus(2);
                        downloadTaskNoticeVO.setInfoHash(downloadTasks.getInfoHash());
                        messageService.noticeDownloadTaskProgress(downloadTaskNoticeVO);
                    }

                }
            }
        };
    }

    private void progressUpdate(TorrentHandle handle, String torrentName) {
        float progress = handle.status().progress();
        String infoHash = handle.infoHash().toHex();
        TaskInfoVO taskInfoVO = taskInfos.get(infoHash);


        log.debug("当前进度{}", progress);
        if (taskInfoVO != null) {
            if (taskInfoVO.getState() != TorrentStatus.State.DOWNLOADING) {
                return;
            }
            long currentTimeMillis = System.currentTimeMillis();
            if (taskInfoVO.getResumeLiftTime() + resumeInterval < currentTimeMillis) {


                taskInfoVO.setResumeLiftTime(System.currentTimeMillis());
                try {
                    if (handle.needSaveResumeData()) {
                        handle.saveResumeData();
                    }
                } catch (Exception e) {
                    log.error("error is ", e);
                }
            }
            if (taskInfoVO.getProgressLifeTime() + progressNoticeInterval < currentTimeMillis) {
                Long lastProgressDownloaded = taskInfoVO.getLastProgressDownloaded();
                long totalDownload = handle.status().totalDownload();
                long allTimeDownload = handle.status().allTimeDownload();
                long downloadRate = handle.status().downloadRate();
                long totalPayloadDownload = handle.status().totalPayloadDownload();
                long speed = (totalDownload - lastProgressDownloaded) / (currentTimeMillis - taskInfoVO.getProgressLifeTime()) * 1000;
                log.info("{}:当前进度{},下载量:{}", torrentName, progress, totalDownload);

                DownloadTaskNoticeVO downloadTaskNoticeVO = new DownloadTaskNoticeVO();
                downloadTaskNoticeVO.setProgress(progress);
                downloadTaskNoticeVO.setName(torrentName);
                downloadTaskNoticeVO.setDownloadSpeed(speed);
                downloadTaskNoticeVO.setInfoHash(infoHash);
                if (!(lastProgressDownloaded <= 0)) {
                    messageService.noticeDownloadTaskProgress(downloadTaskNoticeVO);
                }
                taskInfoVO.setProgressLifeTime(System.currentTimeMillis());
                taskInfoVO.setLastProgressDownloaded(totalDownload);
            }

        }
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
        downloadTasks.setInfoHash(torrentInfo.infoHash().toHex());
        downloadTasks.setFileCount(torrentInfo.numFiles());
        downloadTasks.setStatus(1);
        downloadTasks.setPieceAmount(torrentInfo.numPieces());
        //TODO 优化存储位置
        downloadTasks.setDownloadPath("D://testTorrent");
        downloadTasks.setPieceLength(torrentInfo.pieceLength());
        List<DownloadTasksFile> files = new ArrayList<>();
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
            files.add(downloadTasksFile);
        }


//        downloadTasks.setFiles(JsonUtils.toJson(files));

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
        downloadTasks.setInfoHash(torrentInfo.infoHash().toHex());
        downloadTasks.setFileCount(torrentInfo.numFiles());
        downloadTasks.setPieceAmount(torrentInfo.numPieces());
        //TODO 优化存储位置
        downloadTasks.setDownloadPath("D://testTorrent");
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
    public void start(Long id) {
        DownloadTasks downloadTasks = downloadTasksService.getById(id);
        log.info("正在启动任务:{}", downloadTasks.getName());
//        sessionManager.download(downloadTasks.getMagnetUrl(), new File(downloadTasks.getDownloadPath()), new torrent_flags_t());
        DownloadTasks downloadTasksNew = downloadTasksService.magnetInfo(downloadTasks.getMagnetUrl());

        List<DownloadTasksFile> downloadTasksFiles = downloadTasksFileService.selectByInfoHash(downloadTasksNew.getInfoHash());
        Priority[] priorities = new Priority[downloadTasksFiles.size()];

        for (DownloadTasksFile downloadTasksFile : downloadTasksFiles) {

            if (Objects.equals(downloadTasksFile.getNeedDownload(), 0)
                    || Objects.equals(downloadTasksFile.getStatus(), 2)) {
                priorities[downloadTasksFile.getIndex()] = Priority.IGNORE;
            } else {
                priorities[downloadTasksFile.getIndex()] = Priority.DEFAULT;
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

    private File getResumeFile(DownloadTasks downloadTasksNew) {
        return new File(downloadTasksNew.getDownloadPath(), downloadTasksNew.getInfoHash() + ".resume");

    }

    public TorrentHandle getHandle(String infoHash) {
        TorrentHandle torrentHandle = taskHandles.get(infoHash);
        return sessionManager.find(torrentHandle.infoHash());
    }

    public TorrentHandle getHandleByMagnet(String magent) {
        DownloadTasks downloadTasks = magnetInfo(magent);
        return sessionManager.find(downloadTasks.getTorrentInfo().infoHash());


    }


    @Override
    public void readByteRange(OutputStream os, Long taskId, Integer fileIndex, long start, long end) throws IOException {
        DownloadTasksFile downloadTasksFile = downloadTasksFileService.getByTaskIdAndFileIndex(taskId, fileIndex);
        if (downloadTasksFile == null) {
            throw new RuntimeException("未找到该文件");
        }
        File file = new File(downloadTasksFile.getDownloadPath(), downloadTasksFile.getFilePath());

        if (Objects.equals(downloadTasksFile.getStatus(), 2)) {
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
     * @param file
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


            if (!handle.havePiece(index)) {
                log.info("正在设置 piece：{}优先级最高", index);
                handle.piecePriority(index, Priority.TOP_PRIORITY);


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
                handle.piecePriority(nextPiece, Priority.TOP_PRIORITY);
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
                currentTaskInfoVO.setProgress(torrentHandle.status().progress());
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
    public DownloadTasks getByInfoHash(String hex) {
        return downloadTasksService.getOne(new LambdaQueryWrapper<DownloadTasks>().eq(DownloadTasks::getInfoHash, hex));
    }


    @Override
    public DownloadTasks getByMagnetUrl(String magnetUrl) {
        return downloadTasksService.getOne(new LambdaQueryWrapper<DownloadTasks>().eq(DownloadTasks::getMagnetUrl, magnetUrl));
    }
}




