package com.qihong.common.task.executor;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * 视频处理线程
 */
@Slf4j
public abstract class AbstractTaskManager implements BaseTaskManager {

//    private List<BaseTask> taskList = Collections.synchronizedList(new ArrayList<>());


    private ThreadPoolTaskExecutor _threadPoolTaskExecutor = new ThreadPoolTaskExecutor();

    private boolean isShutdown = false;

    @PostConstruct
    public void init() {
        _threadPoolTaskExecutor.setCorePoolSize(getPoolSize());
        _threadPoolTaskExecutor.setMaxPoolSize(getPoolSize());
//        _threadPoolTaskExecutor.setQueueCapacity(1000);
        _threadPoolTaskExecutor.setKeepAliveSeconds(60);
        _threadPoolTaskExecutor.setThreadNamePrefix(getThreadNamePrefix());
        _threadPoolTaskExecutor.setWaitForTasksToCompleteOnShutdown(true);
        _threadPoolTaskExecutor.setAwaitTerminationSeconds(10);
        _threadPoolTaskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        _threadPoolTaskExecutor.initialize();
    }

    public Boolean isShutdown() {
        return this.isShutdown;
    }





    @Override
    public void addTask(BaseTask task) {
//        taskList.add(task);
        task.setTaskManager(this);
        _threadPoolTaskExecutor.submit(task);
    }

    @Override
    public void noticeTaskFinished(BaseTask task) {
        if (!this.isShutdown() && !StringUtils.isEmpty(task.getTaskName())) {
            log.info("{} 结束运行", task.getTaskName());
        }
//        taskList.remove(task);
    }

    @Override
    public void noticeTaskStart(BaseTask task) {
        if (!this.isShutdown() && !StringUtils.isEmpty(task.getTaskName())) {
            log.info("{} 开始运行", task.getTaskName());
        }
    }

    public void destroy() {
        this.isShutdown = true;
        _threadPoolTaskExecutor.destroy();
//        synchronized (taskList) {
//            for (BaseTask baseTask : taskList.stream().toList()) {
//                baseTask.kill();
//            }
//        }


    }

    @Override
    public void kill(String taskId) {
//        synchronized (taskList) {
//            for (BaseTask baseTask : taskList) {
//                if (Objects.equals(baseTask.getUuid(), taskId)) {
//                    baseTask.kill();
//                    return;
//                }
//            }
//        }

    }

    @Override
    public int getTaskLength() {
//        return taskList.size();
        return _threadPoolTaskExecutor.getQueueSize();
    }




}
