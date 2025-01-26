package com.qihong.common.task.executor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 百度云任务管理器
 */
@Slf4j
@Component
public class BaiduSmallFileUploadTaskManager extends AbstractTaskManager {


    @Override
    public String getThreadNamePrefix() {
        return "百度云小文件";
    }


    @Override
    public int getPoolSize() {
        return 10;
    }

    @Override
    public String getTaskQueueName() {
        return "百度云小文件上传";
    }

    @Override
    public boolean needNotifyUi() {
        return true;
    }
}
