package com.qihong.common.task.executor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * 视频处理线程 慢
 */
@Component
@Slf4j
public class CartoonSingleTaskManager extends AbstractTaskManager {

    private Set<Object> existKey = Collections.synchronizedSet(new HashSet<>());

    @Override
    public String getThreadNamePrefix() {
        return "单线程任务队列(漫画)";
    }


    public boolean isExistKey(Object o) {
        synchronized (existKey) {
            if (!existKey.contains(o)) {
                existKey.add(o);
                return false;
            }
            return true;
        }
    }

    public void deleteTaskKey(Object o) {
        synchronized (existKey) {
            existKey.remove(o);
        }
    }

    @Override
    public int getPoolSize() {
        return 1;
    }

    @Override
    public String getTaskQueueName() {
        return "漫画任务";
    }


}
