package com.qihong.service;

import com.qihong.model.entity.DownloadTasks;
import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.vo.AddDownloadTaskRequestVO;
import com.qihong.model.vo.CurrentTaskInfoVO;

import java.util.List;

/**
 *
 */
public interface DownloadTasksService extends IService<DownloadTasks> {

    DownloadTasks addMagnet(AddDownloadTaskRequestVO addDownloadTaskRequestVO);

    DownloadTasks magnetInfo(String magnetUrl);

    void start(Long id);

    void resume(Long taskId);

    DownloadTasks getByMagnetUrl(String magnetUrl);

    void pause(Long taskId);

    List<DownloadTasks> selectByStatus(Integer status);

    DownloadTasks getByInfoHash(String hex);

    CurrentTaskInfoVO taskInfo(Long taskId);
}
