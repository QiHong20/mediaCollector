package com.qihong.common.task.executor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 视频处理线程 慢
 */
@Component
@Slf4j
public class SqlMaxTaskManager extends AbstractTaskManager {

    @Override
    public String getThreadNamePrefix() {
        return "SqlMaxTask";
    }

    @Value("${spring.datasource.hikari.maximum-pool-size:30}")
    private int poolSize;


    @Override
    public int getPoolSize() {

        log.info("最大连接池：{}，返回三分之二:{}", poolSize, poolSize / 3 * 2);
        return (int) poolSize / 3 * 2;
    }

    @Override
    public String getTaskQueueName() {
        return "数据库并发任务列表";
    }

}
