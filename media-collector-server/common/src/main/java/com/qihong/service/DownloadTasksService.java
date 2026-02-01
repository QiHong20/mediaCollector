package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.DownloadTasks;
import com.qihong.model.vo.*;
import com.qihong.service.impl.DownloadTasksServiceImpl;
import com.torrent4j.manager.TaskManager;
import com.torrent4j.model.MetadataInfo;
import com.torrent4j.model.TorrentHandle;
import jakarta.validation.constraints.NotNull;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 *
 */
public interface DownloadTasksService extends IService<DownloadTasks> {

    DownloadTasksServiceImpl.DownloadTasksConfigVO getConfig();

    DownloadTasks magnetInfo(String magnetUrl);

    DownloadTasks initByMetadataInfo(Long downloadTasksId, MetadataInfo metadataInfo);

    DownloadTasks torrentInfo(String torrentBase64);

    void start(Long id);

    TorrentHandle getTorrentHandle(String infoHash);

    void resume(Long taskId);

    DownloadTasks getByMagnetUrl(String magnetUrl);

    void pause(Long taskId);

    void stop(Long taskId);

    TaskManager getSessionManager();

    File getResumeFile(DownloadTasks downloadTasksNew);

    /**
     * @param os
     * @param taskId
     * @param fileIndex
     * @param start     起始下标（从0开始
     * @param end       结束下标（从0开始
     * @throws IOException
     */
    void readByteRange(OutputStream os, Long taskId, Integer fileIndex, long start, long end) throws IOException;


    DownloadTasks getByInfoHash(String hex);

    CurrentTaskInfoVO taskInfo(Long taskId);

    void delete(DeleteDownloadTaskRequestVO operateDownloadTaskRequestVO);

    void cancel(Long taskId);

    List<DownloadTasks> selectList(DownloadTasksVO downloadTasksVO);

    int getResumeInterval();

    int getProgressNoticeInterval();

    /**
     * 配置有修改
     */
    void config();

    TorrentHandle getTorrentHandle(@NotNull Long taskId);

    DownloadTasks addTask(AddDownloadTaskRequestVO addDownloadTaskRequestVO);

    String getTorrentData(Long id);

    void checkFile(OperateDownloadTaskRequestVO operateDownloadTaskRequestVO);

    void stopSeeds(@NotNull Long taskId);

    void startSeeds(@NotNull Long taskId);
}
