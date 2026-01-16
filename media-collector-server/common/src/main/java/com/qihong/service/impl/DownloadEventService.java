package com.qihong.service.impl;

import com.qihong.model.entity.DownloadTasks;
import com.qihong.model.entity.DownloadTasksFile;
import com.qihong.model.enums.MagnetDownloadTaskStatusEnum;
import com.qihong.model.vo.DownloadTaskStatusVO;
import com.qihong.service.AsyncHandleService;
import com.qihong.service.DownloadTasksFileService;
import com.qihong.service.DownloadTasksService;
import com.qihong.service.MessageService;
import com.qihong.utils.BeanUtils;
import com.torrent4j.enums.TorrentStatus;
import com.torrent4j.manager.event.*;
import com.torrent4j.model.FileProgress;
import com.torrent4j.model.PeerInfo;
import com.torrent4j.model.TorrentHandle;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;


/**
 *
 */
@Service
@Slf4j
public class DownloadEventService implements TaskManagerListener {

    @Lazy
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
        return taskStatusMap.get(handle.infoHashHex());
    }

    private DownloadTaskStatusVO removeTaskStatus(TorrentHandle handle) {
        return taskStatusMap.remove(handle.infoHashHex());
    }


    @Override
    public void onEvent(Event event) {

        try {
            if (event instanceof TorrentAddEvent torrentAddEvent) {
                this.onTorrentAddEvent(torrentAddEvent);
            } else if (event instanceof TorrentStartEvent torrentStartEvent) {
                this.onTorrentStartEvent(torrentStartEvent);
            } else if (event instanceof TorrentPausedEvent torrentPausedEvent) {
                this.onTorrentPausedEvent(torrentPausedEvent);

            } else if (event instanceof TorrentResumedEvent torrentResumedEvent) {
                this.onTorrentResumedEvent(torrentResumedEvent);
            } else if (event instanceof TorrentFileCompletedEvent torrentFileCompletedEvent) {
                this.onTorrentFileCompletedEvent(torrentFileCompletedEvent);
            } else if (event instanceof TorrentMetadataReceivedEvent torrentMetadataReceivedEvent) {
                this.onTorrentMetadataReceivedEvent(torrentMetadataReceivedEvent);
            } else if (event instanceof BlockFinishedEvent blockFinishedEvent) {
                log.debug("任务：{} BLOCK_FINISHED blockIndex:{} pieceIndex:{}", blockFinishedEvent.taskName(), blockFinishedEvent.getBlockIndex(), blockFinishedEvent.getPieceIndex());
                //上报进度
                this.progressUpdate(blockFinishedEvent.handle());
            } else if (event instanceof PeerDisconnectedEvent peerDisconnectedEvent) {
                this.onPeerDisconnectedEvent(peerDisconnectedEvent);
            } else if (event instanceof PeerHandshakeSuccessEvent peerHandshakeSuccessEvent) {
                this.onPeerHandshakeSuccessEvent(peerHandshakeSuccessEvent);

            } else if (event instanceof PeerMetadataHandshakeSuccessEvent peerMetadataHandshakeSuccessEvent) {

            } else if (event instanceof TorrentSaveResumeDataEvent torrentSaveResumeDataEvent) {
                this.onTorrentSaveResumeDataEvent(torrentSaveResumeDataEvent);
            } else if (event instanceof PeerStatusEvent peerStatusEvent) {
                this.noticeDownloadTaskPeerChange(peerStatusEvent.getPeer());
            } else if (event instanceof TorrentCompletedEvent torrentCompletedEvent) {

                this.onTorrentCompletedEvent(torrentCompletedEvent);
            }
        } catch (Exception e) {
            log.error("任务：错误", e);
        }
        switch (event.getEventType()) {
//            case LISTEN_SUCCEEDED -> {
//
//                ListenSucceededAlert listenSucceededAlert = (ListenSucceededAlert) alert;
//                log.info("LISTEN_SUCCEEDED,port is {}", listenSucceededAlert.port());
//                log.info("LISTEN_SUCCEEDED,address is {}", listenSucceededAlert.address().toString());
//            }
//            case LISTEN_FAILED -> {
//                ListenFailedAlert listenFailedAlert = (ListenFailedAlert) alert;
//                log.info("LISTEN_FAILED,port is {}", listenFailedAlert.port());
//                log.info("LISTEN_FAILED,address is {}", listenFailedAlert.address().toString());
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


//            case FILE_PROGRESS -> {
//
//                FileProgressAlert fileProgressAlert = (FileProgressAlert) alert;
//                log.info("任务：{} FILE_PROGRESS", fileProgressAlert.message());
//
//            }

//            case DHT_STATS -> {
//                DhtStatsAlert dhtStatsAlert = (DhtStatsAlert) alert;
//                log.info("任务：{} DHT_STATS", dhtStatsAlert);
//            }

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


//            case SAVE_RESUME_DATA_FAILED -> {
//                SaveResumeDataFailedAlert saveResumeDataFailedAlert = (SaveResumeDataFailedAlert) alert;
//                log.info("任务：{} SAVE_RESUME_DATA_FAILED", saveResumeDataFailedAlert.message());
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

        }
    }

    private void onTorrentCompletedEvent(TorrentCompletedEvent torrentCompletedEvent) {
        TorrentHandle handle = torrentCompletedEvent.handle();
        if (!handle.isValid()) {
            log.error("handle 已失效");
            return;
        }
        log.info("任务：{} TORRENT_COMPLETED", torrentCompletedEvent.taskName());
        //更新任务进度
        DownloadTaskStatusVO taskStatus = getTaskStatus(handle);
        taskStatus.setProgress(1.0d);
        this.noticeDownloadTaskStatus(handle);
        DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(handle.infoHashHex());
        DownloadTasks downloadTasksUpdate = new DownloadTasks();

        downloadTasksUpdate.setId(downloadTasks.getId());
//        downloadTasksUpdate.setDownloaded(taskStatus.getDownloaded());
        downloadTasksUpdate.setDownloaded((long) (taskStatus.getProgress() * taskStatus.getNeedDownloadFileSize()));
        downloadTasksUpdate.setUploaded(taskStatus.getUploaded());

        downloadTasksUpdate.setProgress(taskStatus.getProgress());
        downloadTasksUpdate.setDownloadSpeed(taskStatus.getDownloadSpeed());
        downloadTasksService.updateById(downloadTasksUpdate);
    }

    private void onTorrentSaveResumeDataEvent(TorrentSaveResumeDataEvent torrentSaveResumeDataEvent) {
        //保存恢复信息，并且入库当前进度
        log.info("任务：{} SAVE_RESUME_DATA", torrentSaveResumeDataEvent.taskName());
        TorrentHandle handle = torrentSaveResumeDataEvent.handle();
        if (!handle.isValid()) {
            log.error("handle 已失效");
            return;
        }
        String infoHash = handle.infoHashHex();
        DownloadTaskStatusVO downloadTaskStatusVO = this.getTaskStatus(infoHash);
        if (downloadTaskStatusVO != null) {
            long now = System.currentTimeMillis();
            if (downloadTaskStatusVO.getLastSaveResumeDataTime() + downloadTasksService.getResumeInterval() < now) {
                log.debug("任务：{} ,SAVE_RESUME_DATA peers:{} seeds:{}", torrentSaveResumeDataEvent.taskName(), torrentSaveResumeDataEvent.handle().numPeers(), torrentSaveResumeDataEvent.handle().numSeeds());
                List<FileProgress> fileProgresses = handle.fileProgress();


                DownloadTaskStatusVO taskStatus = getTaskStatus(handle);
                asyncHandleService.runSqlTask(o -> {
                    DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(infoHash);
                    DownloadTasks downloadTasksUpdate = new DownloadTasks();

                    downloadTasksUpdate.setId(downloadTasks.getId());
//                    downloadTasksUpdate.setDownloaded(taskStatus.getDownloaded());
                    downloadTaskStatusVO.setDownloaded((long) (taskStatus.getProgress() * downloadTaskStatusVO.getNeedDownloadFileSize()));
                    downloadTasksUpdate.setUploaded(taskStatus.getUploaded());
                    downloadTasksUpdate.setProgress(taskStatus.getProgress());
                    downloadTasksUpdate.setDownloadSpeed(taskStatus.getDownloadSpeed());
                    downloadTasksService.updateById(downloadTasksUpdate);


                    List<DownloadTasksFile> downloadTasksFiles = downloadTasksFileService.selectByTaskId(downloadTasks.getId());

                    for (FileProgress fileProgress : fileProgresses) {
                        if (fileProgress.getDownloaded() <= 0) {
                            continue;
                        }
                        for (DownloadTasksFile downloadTasksFile : downloadTasksFiles) {
                            if (Objects.equals(downloadTasksFile.getIndex(), fileProgress.getFileIndex())) {
                                DownloadTasksFile downloadTasksFileUpdate = new DownloadTasksFile();
                                downloadTasksFileUpdate.setId(downloadTasksFile.getId());
                                downloadTasksFileUpdate.setDownloaded(fileProgress.getDownloaded());
                                downloadTasksFileUpdate.setProgress(fileProgress.getDownloaded() / (double) downloadTasksFile.getFileSize());
                                downloadTasksFileService.updateById(downloadTasksFileUpdate);
                            }
                        }

                    }


                });

            }
        }
    }

    private void onPeerHandshakeSuccessEvent(PeerHandshakeSuccessEvent peerHandshakeSuccessEvent) {
        TorrentHandle handle = peerHandshakeSuccessEvent.handle();
        if (!handle.isValid()) {
            log.error("handle 已失效");
            return;
        }
        log.debug("任务：{}  PEER_CONNECT:{}", peerHandshakeSuccessEvent.taskName(), peerHandshakeSuccessEvent.endpoint());
        this.refreshPeerNums(peerHandshakeSuccessEvent.handle());
        this.noticeDownloadTaskDownloadingStatus(peerHandshakeSuccessEvent.handle());
        this.noticeDownloadTaskPeerChange(peerHandshakeSuccessEvent.getPeer());
    }

    private void onPeerDisconnectedEvent(PeerDisconnectedEvent peerDisconnectedEvent) {
        TorrentHandle handle = peerDisconnectedEvent.handle();
        if (!handle.isValid()) {
            log.error("handle 已失效");
            return;
        }
        String torrentName = peerDisconnectedEvent.taskName();
        log.debug("任务：{}  PEER_DISCONNECTED :{}", torrentName, peerDisconnectedEvent.endpoint());
        this.refreshPeerNums(peerDisconnectedEvent.handle());
        this.noticeDownloadTaskDownloadingStatus(peerDisconnectedEvent.handle());
        this.noticeDownloadTaskPeerChange(peerDisconnectedEvent.getPeer());

    }

    private void noticeDownloadTaskPeerChange(PeerInfo peerInfo) {
        messageService.noticeDownloadTaskPeerStatus(peerInfo);

    }

    private void onTorrentMetadataReceivedEvent(TorrentMetadataReceivedEvent torrentMetadataReceivedEvent) {
        TorrentHandle handle = torrentMetadataReceivedEvent.handle();
        if (!handle.isValid()) {
            log.error("handle 已失效");
            return;
        }
        log.info("任务：{} METADATA_RECEIVED ", torrentMetadataReceivedEvent.taskName());
    }

    private void onTorrentAddEvent(TorrentAddEvent torrentAddEvent) {
        TorrentHandle handle = torrentAddEvent.handle();
        if (!handle.isValid()) {
            log.error("handle 已失效");
            return;
        }
        log.info("任务：{} ADD_TORRENT", torrentAddEvent.taskName());

        String infoHash = handle.infoHashHex();
        DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(infoHash);
        DownloadTaskStatusVO downloadTaskStatusVO = BeanUtils.copy(downloadTasks, DownloadTaskStatusVO.class);
        downloadTaskStatusVO.setInitUploaded(downloadTasks.getUploaded());
        downloadTaskStatusVO.setDownloadPath(downloadTasks.getDownloadPath());
        downloadTaskStatusVO.setInfoHash(infoHash);
        downloadTaskStatusVO.setProgress(downloadTasks.getProgress());
        downloadTaskStatusVO.setCompleteFileCount(downloadTasks.getCompleteFileCount());
        downloadTaskStatusVO.setResumePath(downloadTasksService.getResumeFile(downloadTasks));
        this.initTask(infoHash, downloadTaskStatusVO);


    }

    private void onTorrentPausedEvent(TorrentPausedEvent torrentPausedEvent) {
        TorrentHandle handle = torrentPausedEvent.handle();
        if (!handle.isValid()) {
            log.error("handle 已失效");
            return;
        }
        String hex = handle.infoHashHex();
        DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(hex);
        log.info("任务：{} TORRENT_PAUSED", torrentPausedEvent.taskName());
        DownloadTaskStatusVO taskStatus = getTaskStatus(handle);
        taskStatus.setStatus(MagnetDownloadTaskStatusEnum.PAUSE.getType());
        taskStatus.setDownloadSpeed(0L);
        this.noticeDownloadTaskStatus(handle);
        DownloadTaskStatusVO downloadTaskStatusVO = this.getTaskStatus(handle);
        downloadTaskStatusVO.setTorrentState(TorrentStatus.PAUSED);

        if (downloadTasks != null) {
            // 数据库暂停
            DownloadTasks downloadTasksUpdate = new DownloadTasks();
            downloadTasksUpdate.setId(downloadTasks.getId());
            downloadTasksUpdate.setStatus(MagnetDownloadTaskStatusEnum.PAUSE.getType());
            downloadTasksService.updateById(downloadTasksUpdate);

            removeTaskStatus(handle);
            //直接删除该任务（否则会自动重启？
//                this.getSessionManager().remove(handle);
        }
    }


    private void onTorrentStartEvent(TorrentStartEvent torrentStartEvent) {
        TorrentHandle handle = torrentStartEvent.handle();
        if (!handle.isValid()) {
            log.error("handle 已失效");
            return;
        }
        log.info("任务：{} TORRENT_START", torrentStartEvent.taskName());
        String hex = handle.infoHashHex();
        DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(hex);
        DownloadTaskStatusVO downloadTaskStatusVO = this.getTaskStatus(handle);
        downloadTaskStatusVO.setTorrentState(TorrentStatus.DOWNLOADING);
        downloadTaskStatusVO.setStatus(1);
        if (downloadTasks != null && !Objects.equals(downloadTasks.getStatus(), 2)) {
            DownloadTasks downloadTasksUpdate = new DownloadTasks();
            downloadTasksUpdate.setId(downloadTasks.getId());
            downloadTasksUpdate.setStatus(MagnetDownloadTaskStatusEnum.WAITING.getType());
            downloadTasksService.updateById(downloadTasksUpdate);
            this.noticeDownloadTaskStatus(handle);
        }
    }

    private void onTorrentResumedEvent(TorrentResumedEvent torrentResumedEvent) {
        TorrentHandle handle = torrentResumedEvent.handle();
        if (!handle.isValid()) {
            log.error("handle 已失效");
            return;
        }
        log.info("任务：{} TORRENT_RESUMED", torrentResumedEvent.taskName());
        String hex = handle.infoHashHex();
        DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(hex);
        DownloadTaskStatusVO downloadTaskStatusVO = this.getTaskStatus(handle);
        downloadTaskStatusVO.setTorrentState(TorrentStatus.DOWNLOADING);
        if (downloadTasks != null && !Objects.equals(downloadTasks.getStatus(), 2)) {
            // 数据库暂停
            DownloadTasks downloadTasksUpdate = new DownloadTasks();
            downloadTasksUpdate.setId(downloadTasks.getId());
            downloadTasksUpdate.setStatus(MagnetDownloadTaskStatusEnum.WAITING.getType());
            downloadTasksService.updateById(downloadTasksUpdate);
            this.noticeDownloadTaskStatus(handle);
        }
    }

    private void onTorrentFileCompletedEvent(TorrentFileCompletedEvent torrentFileCompletedEvent) {
        log.info("任务：{} 其中一个文件{}下载完成", torrentFileCompletedEvent.taskName(), torrentFileCompletedEvent.getFileName());

        int fileIndex = torrentFileCompletedEvent.getFileIndex();

        TorrentHandle handle = torrentFileCompletedEvent.handle();
        if (!handle.isValid()) {
            log.error("handle 已失效");
            return;
        }
        DownloadTaskStatusVO downloadTaskStatusVO = this.getTaskStatus(handle);
        downloadTaskStatusVO.setCompleteFileCount(downloadTaskStatusVO.getCompleteFileCount() + 1);
        downloadTasksFileService.setFileFinish(handle.infoHashHex(), fileIndex);


        log.info("FILE_COMPLETED:{}", torrentFileCompletedEvent.getFileIndex());
        this.noticeDownloadTaskDownloadingStatus(handle);
    }


    private void refreshPeerNums(TorrentHandle handle) {
        DownloadTaskStatusVO taskStatus = getTaskStatus(handle);
        if (taskStatus != null) {
            taskStatus.setPeers(handle.numPeers());
            taskStatus.setSeeds(handle.numSeeds());
// TODO           taskStatus.setComplete(handle.numComplete());
            taskStatus.setConnections(handle.numConnections());
            taskStatus.setPieces(handle.numPieces());
// TODO           taskStatus.setUploads(handle.numUploads());
// TODO           taskStatus.setIncomplete(handle.numIncomplete());
        }
    }


    private void progressUpdate(TorrentHandle handle) {

        DownloadTaskStatusVO downloadTaskStatusVO = this.getTaskStatus(handle);
        if (downloadTaskStatusVO.getTorrentState() == null) {
            return;
        }
        switch (downloadTaskStatusVO.getTorrentState()) {
            case DOWNLOADING -> this.updateDownloadingProgress(handle);
            case CHECKING_FILES -> this.updateCheckFileProgress(handle);
        }


    }

    private void updateCheckFileProgress(TorrentHandle handle) {
        DownloadTaskStatusVO downloadTaskStatusVO = this.getTaskStatus(handle);
        Double progress = (double) handle.progress();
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
// TODO               if (handle.needSaveResumeData()) {
//     TODO               handle.saveResumeData();
//                }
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

        Double progress = handle.progress();
        log.debug("当前进度{}", progress);
        long currentTimeMillis = System.currentTimeMillis();
        if (downloadTaskStatusVO.getLastNoticeTime() + downloadTasksService.getProgressNoticeInterval() < currentTimeMillis) {
            Long lastProgressDownloaded = downloadTaskStatusVO.getLastProgressDownloaded();
            Long lastProgressUploaded = downloadTaskStatusVO.getLastProgressUploaded();
            long totalUpload = handle.totalUpload();
            long totalDownload = handle.totalDownload();
//            long allTimeDownload = handle.status().allTimeDownload();
//            long totalPayloadDownload = handle.status().totalPayloadDownload();
            long downloadRate = handle.downloadSpeed();
            long uploadRate = handle.uploadSpeed();
//            long downloadSpeed = (totalDownload - lastProgressDownloaded) / (currentTimeMillis - downloadTaskStatusVO.getLastNoticeTime()) * 1000;
//            long uploadSpeed = (totalUpload - lastProgressUploaded) / (currentTimeMillis - downloadTaskStatusVO.getLastNoticeTime()) * 1000;
            log.info("{}:当前进度{},下载速度:{},上传速度:{}", downloadTaskStatusVO.getName(), progress, downloadRate / 1024 + "KB/s", uploadRate / 1024 + "KB/s");

//            log.debug("当前getAnnouncePort:{}", getSessionManager().settings().getAnnouncePort());
            switch (downloadTaskStatusVO.getTorrentState()) {
                case DOWNLOADING -> {
                    downloadTaskStatusVO.setProgress(progress);
                    downloadTaskStatusVO.setDownloaded((long) (progress * downloadTaskStatusVO.getNeedDownloadFileSize()));

                }
                case CHECKING_FILES -> downloadTaskStatusVO.setCheckFileProgress(progress);
                case SEEDING -> {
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




