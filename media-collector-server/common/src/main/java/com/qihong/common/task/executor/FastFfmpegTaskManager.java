package com.qihong.common.task.executor;

import com.qihong.utils.SystemUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 视频处理线程-快
 */
@Component
@Slf4j
public class FastFfmpegTaskManager extends AbstractTaskManager {

    @Override
    public String getThreadNamePrefix() {
        return "ffmpegFast";
    }




    @Override
    public int getPoolSize() {
        int i = SystemUtils.getCpuUseRate().getLogicalProcessorCount() - 1;

        log.info("快速ffmpeg线程池：{}", i);

        return Math.max(i, 1);
    }

    @Override
    public String getTaskQueueName() {
        return "fast ffmpeg";
    }

    @Override
    public boolean needNotifyUi() {
        return true;
    }
}
