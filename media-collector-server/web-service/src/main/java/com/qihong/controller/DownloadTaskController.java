package com.qihong.controller;

import com.qihong.model.entity.DownloadTasks;
import com.qihong.model.entity.DownloadTasksFile;
import com.qihong.model.vo.*;
import com.qihong.service.DownloadTasksFileService;
import com.qihong.service.DownloadTasksService;
import com.qihong.service.impl.DownloadEventService;
import com.qihong.utils.BeanUtils;
import com.torrent4j.model.InteractionLogItem;
import com.torrent4j.model.TorrentHandle;
import jakarta.validation.constraints.NotEmpty;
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

    @Data
    public static class DownloadTaskListRequestVO {
        private String keyword;
    }

    @PostMapping("list")
    public Result<List<DownloadTaskListResponseVO>> list(@RequestBody @Validated DownloadTaskListRequestVO downloadTaskListRequestVO) {
        DownloadTasksVO downloadTasksVO = BeanUtils.copy(downloadTaskListRequestVO, DownloadTasksVO.class);
        List<DownloadTasks> list = downloadTasksService.selectList(downloadTasksVO);


        return success(list.stream().map(v -> {
            DownloadTaskListResponseVO from = DownloadTaskListResponseVO.from(v);

            DownloadTaskStatusVO taskStatus = downloadEventService.getTaskStatus(v.getInfoHash());
            if (taskStatus != null) {
                BeanUtils.copy(taskStatus, from);
            }
            return from;
        }).toList());
    }

    /**
     * 获取文件信息
     */
    @PostMapping("info")
    public Result<DownloadTaskInfoResponseVO> taskInfo(@RequestBody @Validated InfoDownloadTaskRequestVO infoDownloadTaskRequestVO) {
        if (StringUtils.contains(infoDownloadTaskRequestVO.getUrl(), "magnet")) {
            DownloadTasks downloadTasks = downloadTasksService.magnetInfo(infoDownloadTaskRequestVO.getUrl());
            DownloadTaskInfoResponseVO from = DownloadTaskInfoResponseVO.from(downloadTasks);
            DownloadTaskStatusVO taskStatus = downloadEventService.getTaskStatus(downloadTasks.getInfoHash());
            if (taskStatus != null) {
                BeanUtils.copy(taskStatus, from);

            }
            return success(from);
        }
        return success();
    }


    @PostMapping("add")
    public Result<Void> addTask(@RequestBody @Validated AddDownloadTaskRequestVO addDownloadTaskRequestVO) {
        if (StringUtils.contains(addDownloadTaskRequestVO.getUrl(), "magnet")) {
            DownloadTasks downloadTasks = downloadTasksService.addMagnet(addDownloadTaskRequestVO);
            asyncHandleService.runSqlTask(o -> {
                downloadTasksService.start(downloadTasks.getId());
            });
        }
        return success();
    }


    @PostMapping("taskInfo")
    public Result<CurrentTaskInfoVO> info(@RequestBody @Validated OperateDownloadTaskRequestVO operateDownloadTaskRequestVO) {
        CurrentTaskInfoVO currentTaskInfoVO = downloadTasksService.taskInfo(operateDownloadTaskRequestVO.getTaskId());
        List<DownloadTasksFile> downloadTasksFiles = downloadTasksFileService.selectNeedDownloadByTaskId(operateDownloadTaskRequestVO.getTaskId());
        currentTaskInfoVO.setFileList(downloadTasksFiles.stream().map(CurrentTaskInfoVO.DownloadTaskFileInfoVO::from).toList());

        if (operateDownloadTaskRequestVO.getNeedAllPeers()) {

            TorrentHandle torrentHandle = downloadTasksService.getTorrentHandle(operateDownloadTaskRequestVO.getTaskId());
            currentTaskInfoVO.setPeerList(torrentHandle.getPeers());
        } else if (operateDownloadTaskRequestVO.getNeedPeers()) {

            TorrentHandle torrentHandle = downloadTasksService.getTorrentHandle(operateDownloadTaskRequestVO.getTaskId());
            currentTaskInfoVO.setPeerList(torrentHandle.getActivePeers());
        }
        return success(currentTaskInfoVO);
    }

    @Data
    public static class PeerInteractionRequestVO {
        @NotNull
        private Long taskId;

        @NotEmpty
        private String ip;
        @NotNull
        private Integer port;
    }

    @Data
    public static class InteractionLogItemVO {
        private String messageType;
        private boolean incoming;
        private String desc;
        private Date timestamp;

        private String connectionMode;
        private boolean isEncrypted;
        private Integer requestingPieceCount;

        public static InteractionLogItemVO from(InteractionLogItem interactionLogItem) {
            InteractionLogItemVO interactionLogItemVO = new InteractionLogItemVO();
            interactionLogItemVO.setMessageType(interactionLogItem.getMessageType().name());
            interactionLogItemVO.setIncoming(interactionLogItem.isIncoming());
            interactionLogItemVO.setTimestamp(new Date(interactionLogItem.getTimestamp()));
            interactionLogItemVO.setDesc(interactionLogItem.getDesc());
            interactionLogItemVO.setConnectionMode(interactionLogItem.getConnectionMode().name());
            interactionLogItemVO.setEncrypted(interactionLogItem.isEncrypted());
            interactionLogItemVO.setRequestingPieceCount(interactionLogItem.getRequestingPieceCount());
            return interactionLogItemVO;
        }
    }

    @PostMapping("peerInteraction")
    public Result<List<InteractionLogItemVO>> peerInteraction(@RequestBody @Validated PeerInteractionRequestVO operateDownloadTaskRequestVO) {
        TorrentHandle torrentHandle = downloadTasksService.getTorrentHandle(operateDownloadTaskRequestVO.getTaskId());
        List<InteractionLogItem> interactionLog = torrentHandle.getInteractionLog(operateDownloadTaskRequestVO.getIp(), operateDownloadTaskRequestVO.getPort());
        return success(interactionLog.stream().map(InteractionLogItemVO::from).toList());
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


    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated DeleteDownloadTaskRequestVO operateDownloadTaskRequestVO) {

        downloadTasksService.delete(operateDownloadTaskRequestVO);


        return success();
    }
}

