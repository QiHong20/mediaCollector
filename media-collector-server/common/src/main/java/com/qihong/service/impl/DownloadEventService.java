package com.qihong.service.impl;

import com.frostwire.jlibtorrent.alerts.Alert;
import com.frostwire.jlibtorrent.alerts.AlertType;
import com.qihong.model.vo.DownloadTaskStatusVO;
import com.qihong.service.AsyncHandleService;
import com.qihong.service.DownloadTasksFileService;
import com.qihong.service.DownloadTasksService;
import com.qihong.service.MessageService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


/**
 *
 */
@Service
@Slf4j
public class DownloadEventService implements AlertListener {

    @Autowired
    private DownloadTasksService downloadTasksService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private DownloadTasksFileService downloadTasksFileService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    private final Map<String, DownloadTaskStatusVO> taskStatusMap = new ConcurrentHashMap<>();

    private void initTask(String infoHash, DownloadTaskStatusVO downloadTaskStatusVO) {
        taskStatusMap.put(infoHash, downloadTaskStatusVO);
    }

    public DownloadTaskStatusVO getTaskStatus(String infoHash) {
        return taskStatusMap.get(infoHash);
    }

    private DownloadTaskStatusVO getTaskStatus(TorrentHandle handle) {
        return taskStatusMap.get(handle.infoHash().toHex());
    }

    private DownloadTaskStatusVO removeTaskStatus(TorrentHandle handle) {
        return taskStatusMap.remove(handle.infoHash().toHex());
    }

    @Override
    public int[] types() {
        return null;
    }

//    private SessionManager getSessionManager() {
//        return downloadTasksService.getSessionManager();
//    }

    @Override
    public void alert(Alert<?> alert) {
        AlertType type = alert.type();
        log.info(alert.message());

//        switch (type) {
//            case LISTEN_SUCCEEDED -> {
//                ListenSucceededAlert listenSucceededAlert = (ListenSucceededAlert) alert;
//                log.info("LISTEN_SUCCEEDED,port is {}", listenSucceededAlert.port());
//                log.info("LISTEN_SUCCEEDED,address is {}", listenSucceededAlert.address().toString());
//            }
//            case LISTEN_FAILED -> {
//                ListenFailedAlert listenFailedAlert = (ListenFailedAlert) alert;
//                log.info("LISTEN_FAILED,port is {}", listenFailedAlert.port());
//                log.info("LISTEN_FAILED,address is {}", listenFailedAlert.address().toString());
//            }
//            case ADD_TORRENT -> {
//                AddTorrentAlert addTorrentAlert = (AddTorrentAlert) alert;
//                TorrentHandle handle = addTorrentAlert.handle();
//                if (!handle.isValid()) {
//                    log.error("handle 已失效");
//                    return;
//                }
//                log.info("任务：{} ADD_TORRENT",addTorrentAlert.params().getName());
//
//                String infoHash = handle.infoHash().toHex();
//                DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(infoHash);
//                DownloadTaskStatusVO downloadTaskStatusVO = BeanUtils.copy(downloadTasks, DownloadTaskStatusVO.class);
//                downloadTaskStatusVO.setInitUploaded(downloadTasks.getUploaded());
//                downloadTaskStatusVO.setDownloadPath(downloadTasks.getDownloadPath());
//                downloadTaskStatusVO.setInfoHash(infoHash);
//                downloadTaskStatusVO.setResumePath(downloadTasksService.getResumeFile(downloadTasks));
//                this.initTask(infoHash, downloadTaskStatusVO);
//                handle.resume();
//
//            }
//            case LOG -> {
//                LogAlert logAlert = (LogAlert) alert;
//                log.info("torrent LOG:{}", logAlert.logMessage());
//            }
//            case METADATA_FAILED -> {
//                if (alert instanceof MetadataFailedAlert metadataFailedAlert) {
//                    log.info("任务：{} METADATA_FAILED", metadataFailedAlert.message());
//                } else {
//                    log.error("错误的类型");
//                }
//            }
//            case TORRENT_PAUSED -> {
//                TorrentPausedAlert torrentPausedAlert = (TorrentPausedAlert) alert;
//                TorrentHandle handle = torrentPausedAlert.handle();
//                if (!handle.isValid()) {
//                    log.error("handle 已失效");
//                    return;
//                }
//                String hex = handle.infoHash().toHex();
//                DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(hex);
//                log.info("任务：{} TORRENT_PAUSED", torrentPausedAlert.message());
//                DownloadTaskStatusVO taskStatus = getTaskStatus(handle);
//                taskStatus.setStatus(MagnetDownloadTaskStatusEnum.PAUSE.getType());
//                taskStatus.setDownloadSpeed(0L);
//                this.noticeDownloadTaskStatus(handle);
//                if (downloadTasks != null) {
//                    // 数据库暂停
//                    DownloadTasks downloadTasksUpdate = new DownloadTasks();
//                    downloadTasksUpdate.setId(downloadTasks.getId());
//                    downloadTasksUpdate.setStatus(MagnetDownloadTaskStatusEnum.PAUSE.getType());
//                    downloadTasksService.updateById(downloadTasksUpdate);
//
//                    removeTaskStatus(handle);
//                    //直接删除该任务（否则会自动重启？
//                    this.getSessionManager().remove(handle);
//
//                }
//
//            }
//            case TORRENT_RESUMED -> {
//
//                TorrentResumedAlert torrentResumedAlert = (TorrentResumedAlert) alert;
//                TorrentHandle handle = torrentResumedAlert.handle();
//                if (!handle.isValid()) {
//                    log.error("handle 已失效");
//                    return;
//                }
//                log.info("任务：{} TORRENT_RESUMED", torrentResumedAlert.message());
//                String hex = handle.infoHash().toHex();
//                DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(hex);
//                if (downloadTasks != null && !Objects.equals(downloadTasks.getStatus(), 2)) {
//                    // 数据库暂停
//                    DownloadTasks downloadTasksUpdate = new DownloadTasks();
//                    downloadTasksUpdate.setId(downloadTasks.getId());
//                    downloadTasksUpdate.setStatus(MagnetDownloadTaskStatusEnum.WAITING.getType());
//                    downloadTasksService.updateById(downloadTasksUpdate);
//                    this.noticeDownloadTaskStatus(handle);
//                }
//            }
//            //保存恢复信息，并且入库当前进度
//            case SAVE_RESUME_DATA -> {
//
//                SaveResumeDataAlert resumeAlert = (SaveResumeDataAlert) alert;
//                log.info("任务：{} SAVE_RESUME_DATA", resumeAlert.message());
//                TorrentHandle handle = resumeAlert.handle();
//                if (!handle.isValid()) {
//                    log.error("handle 已失效");
//                    return;
//                }
//                String infoHash = handle.infoHash().toHex();
//                DownloadTaskStatusVO downloadTaskStatusVO = this.getTaskStatus(infoHash);
//                if (downloadTaskStatusVO != null) {
//                    long now = System.currentTimeMillis();
//                    if (downloadTaskStatusVO.getLastSaveResumeDataTime() + downloadTasksService.getResumeInterval() < now) {
//                        log.debug("任务：{} ,SAVE_RESUME_DATA peers:{} seeds:{}", resumeAlert.message(), ((SaveResumeDataAlert) alert).handle().status().numPeers(), ((SaveResumeDataAlert) alert).handle().status().numSeeds());
//                        // 以infohash为文件名保存
//                        byte[] bytes = AddTorrentParams.writeResumeDataBuf(resumeAlert.params());
//                        downloadTaskStatusVO.setLastSaveResumeDataTime(System.currentTimeMillis());
//                        FileUtils.write(bytes, downloadTaskStatusVO.getResumePath());
//                        long[] fileProgress = handle.fileProgress();
//
//
//                        DownloadTaskStatusVO taskStatus = getTaskStatus(handle);
//                        asyncHandleService.runSqlTask(o -> {
//                            DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(infoHash);
//                            DownloadTasks downloadTasksUpdate = new DownloadTasks();
//
//                            downloadTasksUpdate.setId(downloadTasks.getId());
//                            downloadTasksUpdate.setDownloaded(taskStatus.getDownloaded());
//                            downloadTasksUpdate.setUploaded(taskStatus.getUploaded());
//                            downloadTasksUpdate.setProgress(taskStatus.getProgress());
//                            downloadTasksUpdate.setDownloadSpeed(taskStatus.getDownloadSpeed());
//                            downloadTasksService.updateById(downloadTasksUpdate);
//
//
//                            List<DownloadTasksFile> downloadTasksFiles = downloadTasksFileService.selectByTaskId(downloadTasks.getId());
//
//                            for (int i = 0; i < fileProgress.length; i++) {
//                                long fileProgress1 = fileProgress[i];
//
//                                if (fileProgress1 <= 0) {
//                                    continue;
//                                }
//
//                                for (DownloadTasksFile downloadTasksFile : downloadTasksFiles) {
//                                    if (downloadTasksFile.getIndex() == i) {
//                                        DownloadTasksFile downloadTasksFileUpdate = new DownloadTasksFile();
//                                        downloadTasksFileUpdate.setId(downloadTasksFile.getId());
//                                        downloadTasksFileUpdate.setDownloaded(fileProgress1);
//                                        downloadTasksFileUpdate.setProgress(fileProgress1 / (double) downloadTasksFile.getFileSize());
//                                        downloadTasksFileService.updateById(downloadTasksFileUpdate);
//                                    }
//                                }
//
//                            }
//                        });
//
//                    }
//                }
//
//
//            }
//            case FILE_COMPLETED -> {
//
//                FileCompletedAlert fileCompletedAlert = (FileCompletedAlert) alert;
//                log.info("任务：{} 其中一个文件下载完成", fileCompletedAlert.message());
//
//                int fileIndex = fileCompletedAlert.index();
//
//                TorrentHandle handle = fileCompletedAlert.handle();
//                if (!handle.isValid()) {
//                    log.error("handle 已失效");
//                    return;
//                }
////                        DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(hex);
//                DownloadTasksFile downloadTasksFile = downloadTasksFileService.getByInfoHashAndIndex(handle.infoHash().toHex(), fileIndex);
//                if (!Objects.equals(downloadTasksFile.getNeedDownload(), 1)) {
//                    return;
//                }
//                DownloadTasksFile downloadTasksFileUpdate = new DownloadTasksFile();
//                downloadTasksFileUpdate.setId(downloadTasksFile.getId());
//                downloadTasksFileUpdate.setStatus(MagnetDownloadTaskStatusEnum.FINISHED.getType());
//                downloadTasksFileService.updateById(downloadTasksFileUpdate);
//                handle.filePriority(fileIndex, Priority.IGNORE);
//
//                DownloadTasks downloadTasksUpdate = new DownloadTasks();
//
//                downloadTasksUpdate.setId(downloadTasksFile.getTaskId());
//                downloadTasksUpdate.setCompleteFileCount(downloadTasksFileService.countByTaskIdAndStatus(downloadTasksFile.getTaskId(), 2));
//                downloadTasksService.updateById(downloadTasksUpdate);
//                log.info("FILE_COMPLETED:{}", fileCompletedAlert.index());
//
//
//            }
//            case FILE_PROGRESS -> {
//
//                FileProgressAlert fileProgressAlert = (FileProgressAlert) alert;
//                log.info("任务：{} FILE_PROGRESS", fileProgressAlert.message());
//
//            }
//            case METADATA_RECEIVED -> {
//                MetadataReceivedAlert metadataReceivedAlert = (MetadataReceivedAlert) alert;
//                TorrentHandle handle = metadataReceivedAlert.handle();
//                if (!handle.isValid()) {
//                    log.error("handle 已失效");
//                    return;
//                }
//                log.info("任务：{} METADATA_RECEIVED ,numPeers:{},numSeeds:{}", metadataReceivedAlert.message(), handle.status().numPeers(), handle.status().numSeeds());
//            }
//            case DHT_STATS -> {
//                DhtStatsAlert dhtStatsAlert = (DhtStatsAlert) alert;
//                log.info("任务：{} DHT_STATS", dhtStatsAlert);
//            }
//
//            case BLOCK_UPLOADED -> {
//                BlockUploadedAlert blockUploadedAlert = (BlockUploadedAlert) alert;
//                log.debug("任务：{} BLOCK_UPLOADED", blockUploadedAlert.message());
//                this.noticeDownloadTaskDownloadingStatus(blockUploadedAlert.handle());
//            }
//            case PIECE_AVAILABILITY -> {
//                PieceAvailabilityAlert pieceAvailabilityAlert = (PieceAvailabilityAlert) alert;
//                log.info("任务：{} PIECE_AVAILABILITY", pieceAvailabilityAlert.message());
//            }
//            case PIECE_INFO -> {
//                PieceInfoAlert pieceInfoAlert = (PieceInfoAlert) alert;
//                log.info("任务：{} PIECE_INFO", pieceInfoAlert.message());
//            }
//            case PIECE_FINISHED -> {
//                //块下载完成
//                PieceFinishedAlert pieceFinishedAlert = (PieceFinishedAlert) alert;
//                TorrentHandle handle = pieceFinishedAlert.handle();
//                if (!handle.isValid()) {
//                    log.error("handle 已失效");
//                    return;
//                }
//                log.info("任务：{} PIECE_FINISHED pieceIndex:{}", pieceFinishedAlert.message(), pieceFinishedAlert.pieceIndex());
//                //上报进度
//                this.progressUpdate(handle);
//            }
//            case BLOCK_FINISHED -> {
//                BlockFinishedAlert blockFinishedAlert = (BlockFinishedAlert) alert;
//                log.debug("任务：{} BLOCK_FINISHED blockIndex:{} pieceIndex:{}", blockFinishedAlert.message(), blockFinishedAlert.blockIndex(), blockFinishedAlert.pieceIndex());
//
//                //上报进度
//                this.progressUpdate(blockFinishedAlert.handle());
//
//            }
//            case STATE_UPDATE -> {
////                StateUpdateAlert a = (StateUpdateAlert) alert;
////
////                List<TorrentStatus> status = a.status();
////                for (TorrentStatus s : status) {
////                    log.info("任务 ： status: {}", JsonUtils.toJson(s));
////                }
//
//            }
//            case STATE_CHANGED -> {
//                StateChangedAlert stateChangedAlert = (StateChangedAlert) alert;
//
//                log.info("任务：{} STATE_CHANGED , pre:{},now:{}", stateChangedAlert.message(), stateChangedAlert.getPrevState().name(), stateChangedAlert.getState().name());
//                TorrentHandle handle = stateChangedAlert.handle();
//                if (!handle.isValid()) {
//                    log.error("handle 已失效");
//                    return;
//                }
//                DownloadTaskStatusVO downloadTaskStatusVO = this.getTaskStatus(handle);
//
//                if (downloadTaskStatusVO != null) {
//                    downloadTaskStatusVO.setTorrentState(stateChangedAlert.getState().name());
//                    switch (stateChangedAlert.getState()) {
//                        case UNKNOWN -> {
//                            log.error("任务:{},未知的状态", stateChangedAlert.message());
//                        }
//                        //下载元数据中
//                        case DOWNLOADING_METADATA -> {
//                            downloadTaskStatusVO.setStatus(MagnetDownloadTaskStatusEnum.WAITING.getType());
//                        }
//                        //检查恢复数据
//                        case CHECKING_RESUME_DATA -> {
//                            downloadTaskStatusVO.setStatus(MagnetDownloadTaskStatusEnum.WAITING.getType());
//                        }
//                        //检查文件
//                        case CHECKING_FILES -> {
//                            downloadTaskStatusVO.setStatus(MagnetDownloadTaskStatusEnum.WAITING.getType());
//                            downloadTaskStatusVO.setCheckFileProgress(0.0D);
//                        }
//                        //下载中
//                        case DOWNLOADING -> {
//                            downloadTaskStatusVO.setStatus(MagnetDownloadTaskStatusEnum.DOWNLOADING.getType());
//                            DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(downloadTaskStatusVO.getInfoHash());
//                            DownloadTasks downloadTasksUpdate = new DownloadTasks();
//                            downloadTasksUpdate.setId(downloadTasks.getId());
//                            downloadTasksUpdate.setStatus(MagnetDownloadTaskStatusEnum.DOWNLOADING.getType());
//                            downloadTasksService.updateById(downloadTasksUpdate);
//                        }
//                        //下载完成
//                        case FINISHED -> {
//                            downloadTaskStatusVO.setStatus(MagnetDownloadTaskStatusEnum.FINISHED.getType());
//                        }
//                        //做种中
//                        case SEEDING -> {
//                            downloadTaskStatusVO.setSeeding(true);
//                        }
//
//                    }
//
//                }
//            }
//            case TORRENT_CHECKED -> {
//                TorrentCheckedAlert torrentCheckedAlert = (TorrentCheckedAlert) alert;
//                log.info("任务：{} TORRENT_CHECKED", torrentCheckedAlert.message());
//            }
//
//
//            case SAVE_RESUME_DATA_FAILED -> {
//                SaveResumeDataFailedAlert saveResumeDataFailedAlert = (SaveResumeDataFailedAlert) alert;
//                log.info("任务：{} SAVE_RESUME_DATA_FAILED", saveResumeDataFailedAlert.message());
//            }
//
//            case PEER_CONNECT -> {
//                PeerConnectAlert peerConnectAlert = (PeerConnectAlert) alert;
//                TorrentHandle handle = peerConnectAlert.handle();
//                if (!handle.isValid()) {
//                    log.error("handle 已失效");
//                    return;
//                }
//                log.debug("任务：{}  PEER_CONNECT:{}", peerConnectAlert.message(), peerConnectAlert.endpoint());
//                String torrentName = peerConnectAlert.message();
//                if (StringUtils.startsWith(torrentName, "fetch_magnet")) {
//                    return;
//                }
//                this.refreshPeerNums(peerConnectAlert.handle());
//                this.noticeDownloadTaskDownloadingStatus(peerConnectAlert.handle());
//            }
//            case PEER_DISCONNECTED -> {
//                PeerDisconnectedAlert peerDisconnectedAlert = (PeerDisconnectedAlert) alert;
//                TorrentHandle handle = peerDisconnectedAlert.handle();
//                if (!handle.isValid()) {
//                    log.error("handle 已失效");
//                    return;
//                }
//                String torrentName = peerDisconnectedAlert.message();
//                log.debug("任务：{}  PEER_DISCONNECTED :{}", torrentName, peerDisconnectedAlert.endpoint());
//                if (StringUtils.startsWith(torrentName, "fetch_magnet")) {
//                    return;
//                }
//                this.refreshPeerNums(peerDisconnectedAlert.handle());
//                this.noticeDownloadTaskDownloadingStatus(peerDisconnectedAlert.handle());
//            }
//            case PEER_INFO -> {
//                PeerInfoAlert peerInfoAlert = (PeerInfoAlert) alert;
//                TorrentHandle handle = peerInfoAlert.handle();
//                if (!handle.isValid()) {
//                    log.error("handle 已失效");
//                    return;
//                }
//                log.info("任务：{} PEER_INFO", peerInfoAlert.message());
//                if (StringUtils.startsWith(peerInfoAlert.message(), "fetch_magnet")) {
//                    return;
//                }
//                this.refreshPeerNums(peerInfoAlert.handle());
//            }
//            case TORRENT_FINISHED -> {
//                TorrentFinishedAlert torrentFinishedAlert = (TorrentFinishedAlert) alert;
//                TorrentHandle handle = torrentFinishedAlert.handle();
//                if (!handle.isValid()) {
//                    log.error("handle 已失效");
//                    return;
//                }
//                log.info("任务：{} TORRENT_FINISHED", torrentFinishedAlert.message());
//                DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(torrentFinishedAlert.handle().infoHash().toHex());
//                DownloadTasks downloadTasksUpdate = new DownloadTasks();
//                downloadTasksUpdate.setId(downloadTasks.getId());
//                downloadTasksUpdate.setStatus(MagnetDownloadTaskStatusEnum.FINISHED.getType());
//                downloadTasksUpdate.setFinished(1);
//                downloadTasksUpdate.setCompleteTime(new Date());
//                downloadTasksService.updateById(downloadTasksUpdate);
//
//                DownloadTasksServiceImpl.DownloadTasksConfigVO config = downloadTasksService.getConfig();
//                if (!config.getNeedSeeds()) {
//                    removeTaskStatus(handle);
//                    this.getSessionManager().remove(handle);
//                }
//
//                DownloadTaskStatusVO taskStatus = getTaskStatus(torrentFinishedAlert.handle());
//                taskStatus.setStatus(MagnetDownloadTaskStatusEnum.FINISHED.getType());
//                taskStatus.setProgress(1.0d);
//                this.noticeDownloadTaskStatus(handle);
//            }
//
//        }
    }

    private void refreshPeerNums(TorrentHandle handle) {
        DownloadTaskStatusVO taskStatus = getTaskStatus(handle);
        if (taskStatus != null) {
            taskStatus.setPeers(handle.status().numPeers());
            taskStatus.setSeeds(handle.status().numSeeds());
            taskStatus.setComplete(handle.status().numComplete());
            taskStatus.setConnections(handle.status().numConnections());
            taskStatus.setPieces(handle.status().numPieces());
            taskStatus.setUploads(handle.status().numUploads());
            taskStatus.setIncomplete(handle.status().numIncomplete());
        }
    }


    private void progressUpdate(TorrentHandle handle) {

        DownloadTaskStatusVO downloadTaskStatusVO = this.getTaskStatus(handle);
        if (StringUtils.isEmpty(downloadTaskStatusVO.getTorrentState())) {
            return;
        }
        switch (downloadTaskStatusVO.getTorrentState()) {
            case "DOWNLOADING" -> this.updateDownloadingProgress(handle);
            //@see CHECKING_FILES
            case "CHECKING_FILES" -> this.updateCheckFileProgress(handle);
        }


    }

    private void updateCheckFileProgress(TorrentHandle handle) {
        DownloadTaskStatusVO downloadTaskStatusVO = this.getTaskStatus(handle);
        Double progress = (double) handle.status().progress();
        log.debug("当前检查文件进度{}", progress);
        if (downloadTaskStatusVO == null) {
            return;
        }
        downloadTaskStatusVO.setCheckFileProgress(progress);
        this.noticeDownloadTaskDownloadingStatus(handle);
    }


    private void updateDownloadingProgress(TorrentHandle handle) {
        DownloadTaskStatusVO downloadTaskStatusVO = this.getTaskStatus(handle);

        if (downloadTaskStatusVO == null) {
            return;
        }
        long currentTimeMillis = System.currentTimeMillis();
        if (downloadTaskStatusVO.getLastSaveResumeDataTime() + downloadTasksService.getResumeInterval() < currentTimeMillis) {


            try {
                if (handle.needSaveResumeData()) {
                    handle.saveResumeData();
                }
            } catch (Exception e) {
                log.error("error is ", e);
            }
        }

        this.noticeDownloadTaskDownloadingStatus(handle);


    }

    /**
     * 推送任务状态
     *
     * @param torrentHandle 任务句柄
     */
    private void noticeDownloadTaskStatus(TorrentHandle torrentHandle) {
        DownloadTaskStatusVO taskStatus = getTaskStatus(torrentHandle);
        messageService.noticeDownloadTaskStatus(taskStatus);
    }

    /**
     * 推送任务状态(存在最小间隔)
     *
     * @param handle 任务句柄
     */
    private void noticeDownloadTaskDownloadingStatus(TorrentHandle handle) {
        DownloadTaskStatusVO downloadTaskStatusVO = getTaskStatus(handle);
        if (downloadTaskStatusVO == null) {
            return;
        }

        Double progress = (double) handle.status().progress();
        log.debug("当前进度{}", progress);
        long currentTimeMillis = System.currentTimeMillis();
        if (downloadTaskStatusVO.getLastNoticeTime() + downloadTasksService.getProgressNoticeInterval() < currentTimeMillis) {
            Long lastProgressDownloaded = downloadTaskStatusVO.getLastProgressDownloaded();
            Long lastProgressUploaded = downloadTaskStatusVO.getLastProgressUploaded();
            long totalUpload = handle.status().totalUpload();
            long totalDownload = handle.status().totalDownload();
            long allTimeDownload = handle.status().allTimeDownload();
            long totalPayloadDownload = handle.status().totalPayloadDownload();
            long downloadRate = handle.status().downloadRate();
            long uploadRate = handle.status().uploadRate();
//            long downloadSpeed = (totalDownload - lastProgressDownloaded) / (currentTimeMillis - downloadTaskStatusVO.getLastNoticeTime()) * 1000;
//            long uploadSpeed = (totalUpload - lastProgressUploaded) / (currentTimeMillis - downloadTaskStatusVO.getLastNoticeTime()) * 1000;
            log.info("{}:当前进度{},下载速度:{},上传速度:{}", downloadTaskStatusVO.getName(), progress, downloadRate / 1024 + "KB/s", uploadRate / 1024 + "KB/s");

//            log.debug("当前getAnnouncePort:{}", getSessionManager().settings().getAnnouncePort());
            switch (downloadTaskStatusVO.getTorrentState()) {
                case "DOWNLOADING" -> {
                    downloadTaskStatusVO.setProgress(progress);
                    downloadTaskStatusVO.setDownloaded((long) (progress * downloadTaskStatusVO.getNeedDownloadFileSize()));

                }
                case "CHECKING_FILES" -> {
                    downloadTaskStatusVO.setCheckFileProgress(progress);

                }
                case "SEEDING" -> {

                }
            }


            downloadTaskStatusVO.setUploaded(totalUpload + downloadTaskStatusVO.getInitUploaded());
            downloadTaskStatusVO.setDownloadSpeed(downloadRate);
            downloadTaskStatusVO.setUploadSpeed(uploadRate);
            downloadTaskStatusVO.setLastNoticeTime(currentTimeMillis);
            downloadTaskStatusVO.setLastProgressDownloaded(totalDownload);
            messageService.noticeDownloadTaskStatus(downloadTaskStatusVO);
        }
    }
}




