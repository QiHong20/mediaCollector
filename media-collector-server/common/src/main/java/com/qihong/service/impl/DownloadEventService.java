package com.qihong.service.impl;

import com.qihong.model.entity.DownloadTasks;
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


    public DownloadTaskStatusVO removeTaskStatus(TorrentHandle handle) {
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
            } else if (event instanceof TorrentPeerDisconnectedEvent peerDisconnectedEvent) {
                this.onPeerDisconnectedEvent(peerDisconnectedEvent);
            } else if (event instanceof PeerHandshakeSuccessEvent peerHandshakeSuccessEvent) {
                this.onPeerHandshakeSuccessEvent(peerHandshakeSuccessEvent);
            } else if (event instanceof PeerMetadataHandshakeSuccessEvent peerMetadataHandshakeSuccessEvent) {

            } else if (event instanceof TorrentSaveResumeDataEvent torrentSaveResumeDataEvent) {
                this.onTorrentSaveResumeDataEvent(torrentSaveResumeDataEvent);
            } else if (event instanceof TorrentPeerStatusEvent peerStatusEvent) {
                this.noticeDownloadTaskPeerChange(peerStatusEvent.getPeer());
            } else if (event instanceof TorrentCompletedEvent torrentCompletedEvent) {
                this.onTorrentCompletedEvent(torrentCompletedEvent);
            } else if (event instanceof TorrentCheckedEvent torrentCheckedEvent) {
                this.onTorrentCheckedEvent(torrentCheckedEvent);
            } else if (event instanceof TorrentCheckingEvent torrentCheckingEvent) {
                this.onTorrentCheckingEvent(torrentCheckingEvent);
            } else if (event instanceof TorrentPieceVerifiedEvent torrentPieceVerifiedEvent) {
                this.onTorrentPieceVerifiedEvent(torrentPieceVerifiedEvent);
            } else if (event instanceof TorrentPieceDownloadingEvent torrentPieceDownloadingEvent) {
                this.onTorrentPieceDownloadingEvent(torrentPieceDownloadingEvent);
            }
        } catch (Exception e) {
            log.error("任务：错误", e);
        }
    }

    private void onTorrentPieceVerifiedEvent(TorrentPieceVerifiedEvent torrentPieceVerifiedEvent) {
//        log.info("任务：{} TORRENT_PIECE_VERIFIED pieceIndex:{}", torrentPieceVerifiedEvent.taskName(), torrentPieceVerifiedEvent.getPieceIndex());
        this.noticeDownloadTaskPieceDone(torrentPieceVerifiedEvent);
    }

    private void onTorrentPieceDownloadingEvent(TorrentPieceDownloadingEvent torrentPieceDownloadingEvent) {
//        log.info("任务：{} TORRENT_PIECE_DOWNLOADING pieceIndex:{}", torrentPieceDownloadingEvent.taskName(), torrentPieceDownloadingEvent.getPieceIndex());
        this.noticeDownloadingTaskPiece(torrentPieceDownloadingEvent);

    }


    private void onTorrentCheckedEvent(TorrentCheckedEvent torrentCheckedEvent) {
        log.info("任务：{} TORRENT_CHECKED", torrentCheckedEvent.taskName());
//        //更新任务进度
        TorrentHandle handle = torrentCheckedEvent.handle();
        DownloadTaskStatusVO taskStatus = getTaskStatus(handle.infoHashHex());
        taskStatus.setProgress(handle.progress());
        if (handle.progress() >= 1.0d) {
            DownloadTasksServiceImpl.DownloadTasksConfigVO config = downloadTasksService.getConfig();
            if (config.getNeedSeeds()) {
                taskStatus.setTorrentState(TorrentStatus.SEEDING);
            } else {
                handle.stop();
                taskStatus.setTorrentState(TorrentStatus.FINISHED);
            }
        } else {
            taskStatus.setTorrentState(TorrentStatus.DOWNLOADING);
        }

        this.noticeDownloadTaskStatusNow(handle);

    }

    private void onTorrentCheckingEvent(TorrentCheckingEvent torrentCheckingEvent) {
        log.debug("任务：{} TORRENT_CHECKING：{}", torrentCheckingEvent.taskName(), torrentCheckingEvent.getProgress());
        //更新任务进度
        DownloadTaskStatusVO taskStatus = getTaskStatus(torrentCheckingEvent.handle().infoHashHex());
        taskStatus.setCheckFileProgress(torrentCheckingEvent.getProgress());
        taskStatus.setTorrentState(TorrentStatus.CHECKING_FILES);
        this.noticeDownloadTaskDownloadingStatus(torrentCheckingEvent.handle());
    }

    /**
     * 任务完成事件
     */
    private void onTorrentCompletedEvent(TorrentCompletedEvent torrentCompletedEvent) {
        TorrentHandle handle = torrentCompletedEvent.handle();
        log.info("任务：{} TORRENT_COMPLETED", torrentCompletedEvent.taskName());
        //更新任务进度
        DownloadTaskStatusVO taskStatus = getTaskStatus(handle.infoHashHex());
        taskStatus.setProgress(1.0d);
        this.noticeDownloadTaskStatusNow(handle);
        DownloadTasksServiceImpl.DownloadTasksConfigVO config = downloadTasksService.getConfig();
        if (!config.getNeedSeeds()) {
            handle.stop();
        }
        taskStatus.setTorrentState(TorrentStatus.FINISHED);
        taskStatus.setProgress(1.0d);
        this.noticeDownloadTaskStatusNow(handle);
    }

    private void onTorrentSaveResumeDataEvent(TorrentSaveResumeDataEvent torrentSaveResumeDataEvent) {
        //保存恢复信息，并且入库当前进度
        log.info("任务：{} SAVE_RESUME_DATA", torrentSaveResumeDataEvent.taskName());
        TorrentHandle handle = torrentSaveResumeDataEvent.handle();
        String infoHash = handle.infoHashHex();
        DownloadTaskStatusVO downloadTaskStatusVO = this.getTaskStatus(infoHash);
        if (downloadTaskStatusVO != null) {
            long now = System.currentTimeMillis();
            if (downloadTaskStatusVO.getLastSaveResumeDataTime() + downloadTasksService.getResumeInterval() < now) {
                log.debug("任务：{} ,SAVE_RESUME_DATA peers:{} seeds:{}", torrentSaveResumeDataEvent.taskName(), torrentSaveResumeDataEvent.handle().numPeers(), torrentSaveResumeDataEvent.handle().numSeeds());
                List<FileProgress> fileProgresses = handle.fileProgress();

                DownloadTaskStatusVO taskStatus = this.getTaskStatus(handle.infoHashHex());
                asyncHandleService.runSqlTask(o -> {
                    DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(infoHash);
                    downloadTaskStatusVO.setDownloaded((long) (taskStatus.getProgress() * downloadTaskStatusVO.getNeedDownloadFileSize()));
                    downloadTaskStatusVO.setProgress(taskStatus.getProgress());
                    downloadTaskStatusVO.setDownloadSpeed(taskStatus.getDownloadSpeed());
                });

            }
        }
    }

    private void onPeerHandshakeSuccessEvent(PeerHandshakeSuccessEvent peerHandshakeSuccessEvent) {
        log.debug("任务：{}  PEER_CONNECT:{}", peerHandshakeSuccessEvent.taskName(), peerHandshakeSuccessEvent.endpoint());
        this.noticeDownloadTaskDownloadingStatus(peerHandshakeSuccessEvent.handle());
        this.noticeDownloadTaskPeerChange(peerHandshakeSuccessEvent.getPeer());
    }

    private void onPeerDisconnectedEvent(TorrentPeerDisconnectedEvent peerDisconnectedEvent) {
        String torrentName = peerDisconnectedEvent.taskName();
        log.debug("任务：{}  PEER_DISCONNECTED :{}", torrentName, peerDisconnectedEvent.endpoint());
        this.noticeDownloadTaskDownloadingStatus(peerDisconnectedEvent.handle());
        this.noticeDownloadTaskPeerChange(peerDisconnectedEvent.getPeer());

    }



    private void onTorrentMetadataReceivedEvent(TorrentMetadataReceivedEvent torrentMetadataReceivedEvent) {
        log.info("任务：{} METADATA_RECEIVED ", torrentMetadataReceivedEvent.taskName());
        DownloadTaskStatusVO downloadTaskStatusVO = this.getTaskStatus(torrentMetadataReceivedEvent.handle().infoHashHex());
        DownloadTasks downloadTasks = downloadTasksService.initByMetadataInfo(downloadTaskStatusVO.getId(), torrentMetadataReceivedEvent.handle().getMetadataInfo());
        BeanUtils.copyProperties(downloadTasks, downloadTaskStatusVO);
        downloadTaskStatusVO.setTorrentState(TorrentStatus.DOWNLOADING);
    }

    private void onTorrentAddEvent(TorrentAddEvent torrentAddEvent) {
        TorrentHandle handle = torrentAddEvent.handle();
        log.info("任务：{} ADD_TORRENT", torrentAddEvent.taskName());

        String infoHash = handle.infoHashHex();
        DownloadTasks downloadTasks = downloadTasksService.getByInfoHash(infoHash);
        DownloadTaskStatusVO downloadTaskStatusVO = BeanUtils.copy(downloadTasks, DownloadTaskStatusVO.class);
        downloadTaskStatusVO.setUploaded(handle.totalUpload());
        downloadTaskStatusVO.setDownloadPath(downloadTasks.getDownloadPath());
        downloadTaskStatusVO.setInfoHash(infoHash);
        downloadTaskStatusVO.setProgress(handle.progress());
        downloadTaskStatusVO.setCompleteFileCount(handle.finishedFiles().size());
        downloadTaskStatusVO.setResumePath(downloadTasksService.getResumeFile(downloadTasks));
        this.initTask(infoHash, downloadTaskStatusVO);


    }

    private void onTorrentPausedEvent(TorrentPausedEvent torrentPausedEvent) {
        TorrentHandle handle = torrentPausedEvent.handle();
        String hex = handle.infoHashHex();
        log.info("任务：{} TORRENT_PAUSED", torrentPausedEvent.taskName());
        DownloadTaskStatusVO taskStatus = this.getTaskStatus(handle.infoHashHex());
        taskStatus.setTorrentState(TorrentStatus.PAUSED);
        taskStatus.setDownloadSpeed(0L);
        this.noticeDownloadTaskStatusNow(handle);

    }


    private void onTorrentStartEvent(TorrentStartEvent torrentStartEvent) {
        TorrentHandle handle = torrentStartEvent.handle();
        log.info("任务：{} TORRENT_START", torrentStartEvent.taskName());
        DownloadTaskStatusVO downloadTaskStatusVO = this.getTaskStatus(handle.infoHashHex());
        downloadTaskStatusVO.setTorrentState(TorrentStatus.DOWNLOADING);
        this.noticeDownloadTaskStatusNow(handle);
    }

    private void onTorrentResumedEvent(TorrentResumedEvent torrentResumedEvent) {
        TorrentHandle handle = torrentResumedEvent.handle();
        log.info("任务：{} TORRENT_RESUMED", torrentResumedEvent.taskName());
        String hex = handle.infoHashHex();
        DownloadTaskStatusVO downloadTaskStatusVO = this.getTaskStatus(handle.infoHashHex());
        downloadTaskStatusVO.setTorrentState(TorrentStatus.DOWNLOADING);
        this.noticeDownloadTaskStatusNow(handle);

    }

    private void onTorrentFileCompletedEvent(TorrentFileCompletedEvent torrentFileCompletedEvent) {
        log.info("任务：{} 其中一个文件{}下载完成", torrentFileCompletedEvent.taskName(), torrentFileCompletedEvent.getFileName());

        int fileIndex = torrentFileCompletedEvent.getFileIndex();

        TorrentHandle handle = torrentFileCompletedEvent.handle();
        DownloadTaskStatusVO downloadTaskStatusVO = this.getTaskStatus(handle.infoHashHex());
        downloadTasksFileService.setFileFinish(handle.infoHashHex(), fileIndex);

        downloadTaskStatusVO.setCompleteFileCount((int) downloadTasksFileService.countFinishedFiles(handle.infoHashHex()));

        log.info("FILE_COMPLETED:{}", torrentFileCompletedEvent.getFileIndex());
        this.noticeDownloadTaskDownloadingStatus(handle);
    }
    /**
     * 推送任务状态
     *
     * @param torrentHandle 任务句柄
     */
    private void noticeDownloadTaskStatusNow(TorrentHandle torrentHandle) {
        this.refreshTaskStatus(torrentHandle);
        DownloadTaskStatusVO taskStatus = this.getTaskStatus(torrentHandle.infoHashHex());
        messageService.noticeDownloadTaskStatus(taskStatus);
    }

    private void noticeDownloadTaskPeerChange(PeerInfo peerInfo) {
        messageService.noticeDownloadTaskPeerStatus(peerInfo);
    }

    /**
     * 刷新任务状态
     */
    private void refreshTaskStatus(TorrentHandle handle) {
        DownloadTaskStatusVO downloadTaskStatusVO = this.getTaskStatus(handle.infoHashHex());
        if (downloadTaskStatusVO == null) {
            return;
        }
        downloadTaskStatusVO.setPeers(handle.numPeers());
        downloadTaskStatusVO.setSeeds(handle.numSeeds());
// TODO           downloadTaskStatusVO.setComplete(handle.numComplete());
        downloadTaskStatusVO.setConnections(handle.numConnections());
        downloadTaskStatusVO.setPieces(handle.numPieces());
// TODO           taskStatus.setUploads(handle.numUploads());
// TODO           taskStatus.setIncomplete(handle.numIncomplete());
        Double progress = handle.progress();
        log.debug("当前进度{}", progress);
//            Long lastProgressDownloaded = downloadTaskStatusVO.getLastProgressDownloaded();
//            Long lastProgressUploaded = downloadTaskStatusVO.getLastProgressUploaded();
        long totalUpload = handle.totalUpload();
        long totalDownload = handle.totalDownload();
//            long allTimeDownload = handle.status().allTimeDownload();
//            long totalPayloadDownload = handle.status().totalPayloadDownload();
        long downloadRate = handle.downloadSpeed();
        long uploadRate = handle.uploadSpeed();
//            long downloadSpeed = (totalDownload - lastProgressDownloaded) / (currentTimeMillis - downloadTaskStatusVO.getLastNoticeTime()) * 1000;
//            long uploadSpeed = (totalUpload - lastProgressUploaded) / (currentTimeMillis - downloadTaskStatusVO.getLastNoticeTime()) * 1000;
//        log.info("{}:当前进度{},下载速度:{},上传速度:{}", downloadTaskStatusVO.getName(), progress, downloadRate / 1024 + "KB/s", uploadRate / 1024 + "KB/s");

//            log.debug("当前getAnnouncePort:{}", getSessionManager().settings().getAnnouncePort());
        downloadTaskStatusVO.setProgress(progress);
        if (downloadTaskStatusVO.getNeedDownloadFileSize() != null) {
            downloadTaskStatusVO.setDownloaded((long) (progress * downloadTaskStatusVO.getNeedDownloadFileSize()));
        }
        downloadTaskStatusVO.setUploaded(totalUpload);
        downloadTaskStatusVO.setDownloadSpeed(downloadRate);
        downloadTaskStatusVO.setUploadSpeed(uploadRate);
        downloadTaskStatusVO.setLastProgressDownloaded(totalDownload);
        downloadTaskStatusVO.setCompleteFileCount(handle.finishedFiles().size());
    }

    /**
     * 推送任务状态(存在最小间隔)
     *
     * @param handle 任务句柄
     */
    private void noticeDownloadTaskDownloadingStatus(TorrentHandle handle) {
        this.refreshTaskStatus(handle);
        DownloadTaskStatusVO downloadTaskStatusVO = this.getTaskStatus(handle.infoHashHex());
        if (downloadTaskStatusVO == null) {
            return;
        }
        long currentTimeMillis = System.currentTimeMillis();

        if (downloadTaskStatusVO.getLastNoticeTime() + downloadTasksService.getProgressNoticeInterval() < currentTimeMillis) {
            messageService.noticeDownloadTaskStatus(downloadTaskStatusVO);
            downloadTaskStatusVO.setLastNoticeTime(currentTimeMillis);
        }
    }

    /**
     * 通知下载任务块完成
     */
    private void noticeDownloadTaskPieceDone(TorrentPieceVerifiedEvent pieceVerifiedEvent) {
        DownloadTaskStatusVO downloadTaskStatusVO = this.getTaskStatus(pieceVerifiedEvent.handle().infoHashHex());
        messageService.noticeDownloadTaskPieceDone(downloadTaskStatusVO, pieceVerifiedEvent.getPieceIndex());
    }

    /**
     * 通知下载任务块下载中
     */
    private void noticeDownloadingTaskPiece(TorrentPieceDownloadingEvent torrentPieceDownloadingEvent) {
        DownloadTaskStatusVO downloadTaskStatusVO = this.getTaskStatus(torrentPieceDownloadingEvent.handle().infoHashHex());
        messageService.noticeDownloadingTaskPiece(downloadTaskStatusVO, torrentPieceDownloadingEvent.getPieceIndex());
    }



}




