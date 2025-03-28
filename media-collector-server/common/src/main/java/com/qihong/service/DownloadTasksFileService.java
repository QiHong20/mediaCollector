package com.qihong.service;

import com.qihong.model.entity.DownloadTasksFile;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 *
 */
public interface DownloadTasksFileService extends IService<DownloadTasksFile> {

    List<DownloadTasksFile> selectByInfoHash(String infoHash);

    DownloadTasksFile getByInfoHashAndIndex(String infoHash, Integer index);

    DownloadTasksFile getByTaskIdAndFileIndex(Long taskId, Integer fileIndex);
}
