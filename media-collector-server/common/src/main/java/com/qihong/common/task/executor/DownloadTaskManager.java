package com.qihong.common.task.executor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 视频处理线程
 */
@Component
@Slf4j
public class DownloadTaskManager extends AbstractTaskManager {

    @Override
    public String getThreadNamePrefix() {
        return "download";
    }

    @Value("${executor.download.pool.size}")
    private int poolSize;


    @Override
    public int getPoolSize() {
        return poolSize;
    }

    @Override
    public String getTaskQueueName() {
        return "下载任务";
    }

    @Override
    public boolean needNotifyUi() {
        return true;
    }
}
