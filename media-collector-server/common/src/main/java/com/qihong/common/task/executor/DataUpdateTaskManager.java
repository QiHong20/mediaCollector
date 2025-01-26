package com.qihong.common.task.executor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 数据更新线程 - 快
 */
@Component
@Slf4j
public class DataUpdateTaskManager extends AbstractTaskManager {

    @Override
    public String getThreadNamePrefix() {
        return "dataUpdate";
    }

    @Value("${executor.data.update.pool.size}")
    private int poolSize;


    @Override
    public int getPoolSize() {
        return poolSize;
    }

    @Override
    public String getTaskQueueName() {
        return "数据更新";
    }

}
