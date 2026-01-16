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
        } else {
            DownloadTasks downloadTasks = downloadTasksService.torrentInfo(infoDownloadTaskRequestVO.getUrl());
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
        if (StringUtils.contains(addDownloadTaskRequestVO.getUrl(), "magnet")) {
            DownloadTasks downloadTasks = downloadTasksService.addMagnet(addDownloadTaskRequestVO);
            asyncHandleService.runSqlTask(o -> {
                downloadTasksService.start(downloadTasks.getId());
            });
        } else {
            DownloadTasks downloadTasks = downloadTasksService.addTorrent(addDownloadTaskRequestVO);
            asyncHandleService.runSqlTask(o -> {
                downloadTasksService.start(downloadTasks.getId());
            });
        }
        return success();
    }

    @PostMapping("taskInfo")
    public Result<CurrentTaskInfoVO> info(@RequestBody @Validated TaskInfoRequestVO operateDownloadTaskRequestVO) {
        CurrentTaskInfoVO currentTaskInfoVO = downloadTasksService.taskInfo(operateDownloadTaskRequestVO.getTaskId());
        List<DownloadTasksFile> downloadTasksFiles = downloadTasksFileService.selectNeedDownloadByTaskId(operateDownloadTaskRequestVO.getTaskId());
        currentTaskInfoVO.setFileList(downloadTasksFiles.stream().map(CurrentTaskInfoVO.DownloadTaskFileInfoVO::from).toList());

        if (operateDownloadTaskRequestVO.getNeedAllPeers()) {

            TorrentHandle torrentHandle = downloadTasksService.getTorrentHandle(operateDownloadTaskRequestVO.getTaskId());
            currentTaskInfoVO.setPeerList(torrentHandle.getAllPeers());
        } else if (operateDownloadTaskRequestVO.getNeedPeers()) {

            TorrentHandle torrentHandle = downloadTasksService.getTorrentHandle(operateDownloadTaskRequestVO.getTaskId());
            currentTaskInfoVO.setPeerList(torrentHandle.getActivePeers());
        }
        return success(currentTaskInfoVO);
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


    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated DeleteDownloadTaskRequestVO operateDownloadTaskRequestVO) {

        downloadTasksService.delete(operateDownloadTaskRequestVO);


        return success();
    }
}

