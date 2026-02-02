package com.qihong.controller;

import com.qihong.model.entity.DownloadTasks;
import com.qihong.model.entity.DownloadTasksFile;
import com.qihong.model.entity.Library;
import com.qihong.model.vo.*;
import com.qihong.service.DownloadTasksFileService;
import com.qihong.service.DownloadTasksService;
import com.qihong.service.impl.DownloadEventService;
import com.qihong.utils.BeanUtils;
import com.qihong.utils.FileUtils;
import com.qihong.utils.ValidateUtils;
import com.torrent4j.model.AnnounceDhtNodeInfo;
import com.torrent4j.model.FileProgress;
import com.torrent4j.model.InteractionLogItem;
import com.torrent4j.model.TorrentHandle;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/downloadTask")
@Slf4j
public class DownloadTaskController extends BaseController {


    @Lazy
    @Autowired
    private DownloadTasksService downloadTasksService;

    @Autowired
    private DownloadEventService downloadEventService;

    @Autowired
    private DownloadTasksFileService downloadTasksFileService;

    @PostMapping("list")
    public Result<List<DownloadTaskListResponseVO>> list(@RequestBody @Validated DownloadTaskListRequestVO downloadTaskListRequestVO) {
        DownloadTasksVO downloadTasksVO = BeanUtils.copy(downloadTaskListRequestVO, DownloadTasksVO.class);

        if (!isShowNsfw()) {
            downloadTasksVO.setLibraryIdList(getNotNsfwLibraryIds());
        }
        List<DownloadTasks> list = downloadTasksService.selectList(downloadTasksVO);

        Result<List<DownloadTaskListResponseVO>> success = success(list.stream().map(v -> {
            DownloadTaskListResponseVO from = DownloadTaskListResponseVO.from(v);

            DownloadTaskStatusVO taskStatus = downloadEventService.getTaskStatus(v.getInfoHash());
            if (taskStatus != null) {
                BeanUtils.copy(taskStatus, from);
            }
            return from;
        }).toList());
        return success;
    }

    /**
     * 获取文件信息
     */
    @PostMapping("info")
    public Result<DownloadTaskInfoResponseVO> taskInfo(@RequestBody @Validated InfoDownloadTaskRequestVO infoDownloadTaskRequestVO) {
        if (StringUtils.isNotEmpty(infoDownloadTaskRequestVO.getMagnetUrl())) {
            DownloadTasks downloadTasks = downloadTasksService.magnetInfo(infoDownloadTaskRequestVO.getMagnetUrl());
            DownloadTaskInfoResponseVO from = DownloadTaskInfoResponseVO.from(downloadTasks);
            DownloadTaskStatusVO taskStatus = downloadEventService.getTaskStatus(downloadTasks.getInfoHash());
            if (taskStatus != null) {
                BeanUtils.copy(taskStatus, from);

            }
            return success(from);
        } else {
            DownloadTasks downloadTasks = downloadTasksService.torrentInfo(infoDownloadTaskRequestVO.getTorrentData());
            DownloadTaskInfoResponseVO from = DownloadTaskInfoResponseVO.from(downloadTasks);
            DownloadTaskStatusVO taskStatus = downloadEventService.getTaskStatus(downloadTasks.getInfoHash());
            if (taskStatus != null) {
                BeanUtils.copy(taskStatus, from);

            }
            return success(from);
        }
    }

    @PostMapping("add")
    public Result<Void> addTask(@RequestBody @Validated AddDownloadTaskRequestVO addDownloadTaskRequestVO) {
        Library library = libraryService.getById(addDownloadTaskRequestVO.getLibraryId());
        ValidateUtils.notNull(library, "库不存在");
        DownloadTasks downloadTasks = downloadTasksService.addTask(addDownloadTaskRequestVO);
        asyncHandleService.runSqlTask(o -> downloadTasksService.start(downloadTasks.getId()));
        return success();
    }

    @PostMapping("taskInfo")
    public Result<CurrentTaskInfoVO> info(@RequestBody @Validated TaskInfoRequestVO operateDownloadTaskRequestVO) {
        CurrentTaskInfoVO currentTaskInfoVO = downloadTasksService.taskInfo(operateDownloadTaskRequestVO.getTaskId());
        List<DownloadTasksFile> downloadTasksFiles = downloadTasksFileService.selectNeedDownloadByTaskId(operateDownloadTaskRequestVO.getTaskId());

        TorrentHandle torrentHandle = downloadTasksService.getTorrentHandle(currentTaskInfoVO.getInfoHash());

        List<FileProgress> fileProgresses = torrentHandle.fileProgress();


        currentTaskInfoVO.setFileList(downloadTasksFiles.stream()
                .filter(v -> !torrentHandle.isPaddingFile(v.getIndex()))
                .map(CurrentTaskInfoVO.DownloadTaskFileInfoVO::from)
                .peek(v -> {
                    v.setProgress(fileProgresses.get(v.getIndex()).getProgress());
                    v.setDownloaded(fileProgresses.get(v.getIndex()).getDownloaded());
                })
                .toList());

        if (operateDownloadTaskRequestVO.getNeedAllPeers()) {
            if (torrentHandle != null) {
                currentTaskInfoVO.setPeerList(torrentHandle.getPeers());
            }
        } else if (operateDownloadTaskRequestVO.getNeedPeers()) {
            if (torrentHandle != null) {
                currentTaskInfoVO.setPeerList(torrentHandle.getActivePeers());
            }
        }
        return success(currentTaskInfoVO);
    }

    @Data
    public static class TaskDhtNodeListRequestVO {
        @NotNull
        private Long taskId;
    }

    @Data
    public static class AnnounceDhtNodeInfoResponse {
        private String ip;
        private int port;
        private int peerAmount;
        private Date lastAnnounceTime;

        public static AnnounceDhtNodeInfoResponse from(AnnounceDhtNodeInfo announceDhtNodeInfo) {
            AnnounceDhtNodeInfoResponse copy = BeanUtils.copy(announceDhtNodeInfo, AnnounceDhtNodeInfoResponse.class);
            copy.setLastAnnounceTime(new Date(announceDhtNodeInfo.getLastAnnounceTime()));
            return copy;
        }
    }

    @PostMapping("dhtList")
    public Result<List<AnnounceDhtNodeInfoResponse>> info(@RequestBody @Validated TaskDhtNodeListRequestVO operateDownloadTaskRequestVO) {
        TorrentHandle torrentHandle = downloadTasksService.getTorrentHandle(operateDownloadTaskRequestVO.getTaskId());
        return success(torrentHandle.getAnnounceDhtNodeList().stream().map(AnnounceDhtNodeInfoResponse::from).toList());
    }

    @PostMapping("peerInteraction")
    public Result<List<InteractionLogItemVO>> peerInteraction(@RequestBody @Validated PeerInteractionRequestVO operateDownloadTaskRequestVO) {
        TorrentHandle torrentHandle = downloadTasksService.getTorrentHandle(operateDownloadTaskRequestVO.getTaskId());
        List<InteractionLogItem> interactionLog = torrentHandle.getInteractionLog(operateDownloadTaskRequestVO.getIp(), operateDownloadTaskRequestVO.getPort());
        return success(interactionLog.stream().map(InteractionLogItemVO::from).toList());
    }

    @PostMapping("connectPeer")
    public Result<Void> connectPeer(@RequestBody @Validated DownloadTaskAddPeerRequestVO downloadTaskAddPeerRequestVO) {
        TorrentHandle torrentHandle = downloadTasksService.getTorrentHandle(downloadTaskAddPeerRequestVO.getTaskId());
        torrentHandle.addAndConnectPeer(downloadTaskAddPeerRequestVO.getIpPort());
        return success();
    }

    @PostMapping("pause")
    public Result<Void> pause(@RequestBody @Validated OperateDownloadTaskRequestVO operateDownloadTaskRequestVO) {
        downloadTasksService.pause(operateDownloadTaskRequestVO.getTaskId());
        return success();
    }


    @PostMapping("resume")
    public Result<Void> resume(@RequestBody @Validated OperateDownloadTaskRequestVO operateDownloadTaskRequestVO) {
        downloadTasksService.resume(operateDownloadTaskRequestVO.getTaskId());
        return success();
    }


    @PostMapping("stopSeeds")
    public Result<Void> stopSeeds(@RequestBody @Validated OperateDownloadTaskRequestVO operateDownloadTaskRequestVO) {
        downloadTasksService.stopSeeds(operateDownloadTaskRequestVO.getTaskId());
        return success();
    }

    @PostMapping("startSeeds")
    public Result<Void> startSeeds(@RequestBody @Validated OperateDownloadTaskRequestVO operateDownloadTaskRequestVO) {
        downloadTasksService.startSeeds(operateDownloadTaskRequestVO.getTaskId());
        return success();
    }




    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated DeleteDownloadTaskRequestVO operateDownloadTaskRequestVO) {
        downloadTasksService.delete(operateDownloadTaskRequestVO);
        return success();
    }


    @PostMapping("checkFile")
    public Result<Void> checkFile(@RequestBody @Validated OperateDownloadTaskRequestVO operateDownloadTaskRequestVO) {
        downloadTasksService.checkFile(operateDownloadTaskRequestVO);
        return success();
    }

    @PostMapping("hardLink")
    public Result<Void> hardLink(@RequestBody @Validated DownloadTaskHardLinkRequestVO downloadTaskHardLinkRequestVO) {
        DownloadTasks downloadTasks = downloadTasksService.getById(downloadTaskHardLinkRequestVO.getTaskId());
        log.info("hardLink taskId: {}, path: {}", downloadTaskHardLinkRequestVO.getTaskId(), downloadTaskHardLinkRequestVO.getPath());
        File file = new File(new File(downloadTasks.getDownloadPath()), downloadTasks.getName());
        ValidateUtils.assertTrue(file.exists(), "文件不存在");
        File hardLinkFile = new File(new File(downloadTaskHardLinkRequestVO.getPath()), downloadTasks.getName());
        FileUtils.createHardLink(file, hardLinkFile);
        return success();
    }
}

