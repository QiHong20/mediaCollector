package com.qihong.common.task.executor;

import com.qihong.utils.SystemUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 视频处理线程 慢
 */
@Component
@Slf4j
public class SlowFfmpegTaskManager extends AbstractTaskManager {

    @Override
    public String getThreadNamePrefix() {
        return "ffmpegSlow";
    }

    @Value("${executor.ffmpeg.slow.pool.size}")
    private int poolSize;


    @Override
    public int getPoolSize() {
        int i = SystemUtils.getCpuUseRate().getPhysicalProcessorCount() - 1;

        log.info("物理核心数量：{}", i);
        return poolSize;
    }

    @Override
    public String getTaskQueueName() {
        return "slow ffmpeg 任务列表";
    }

    @Override
    public boolean needNotifyUi() {
        return true;
    }
}
