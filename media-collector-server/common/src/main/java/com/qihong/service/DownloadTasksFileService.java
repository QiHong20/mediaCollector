package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.DownloadTasksFile;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 *
 */
public interface DownloadTasksFileService extends IService<DownloadTasksFile> {

    List<DownloadTasksFile> selectByInfoHash(String infoHash);

    DownloadTasksFile getByInfoHashAndIndex(String infoHash, Integer index);

    DownloadTasksFile getByTaskIdAndFileIndex(Long taskId, Integer fileIndex);

    void readByteRange(OutputStream os, DownloadTasksFile downloadTasksFile, long  start, long end)throws IOException;

    List<DownloadTasksFile> selectByTaskId(Long tasksId);

    int countByTaskIdAndStatus(Long taskId, Integer status);

    List<DownloadTasksFile> selectNeedDownloadByTaskId(Long taskId);

    void setFileFinish(String infoHash, int fileIndex);

    long countFinishedFiles(String s);
}
