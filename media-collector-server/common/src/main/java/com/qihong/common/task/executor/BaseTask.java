package com.qihong.common.task.executor;

import com.qihong.common.Handler;
import com.qihong.model.vo.TaskStatusNotifyListener;
import com.qihong.utils.UuidUtils;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.StopWatch;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;


@EqualsAndHashCode(callSuper = true)
@Slf4j
public abstract class BaseTask<T> extends Thread {

    public static class ProgressHandler {
        private double progress = 0.0d;

        private BaseTask<?> task;

        /**
         *
         * @param progress 当期那进度
         * @param detail 当前进度名称
         */
        public void progress(double progress, String detail) {
            this.progress = progress;
            if (task != null) {
                task.setProgress(progress, detail);
            }
        }

        public void progress(double progress) {
            progress(progress, null);
        }

        /**
         * 异常
         * @param message 错误信息
         */
        public void error(String message) {
            if (task != null) {
                task.taskError(message);
            }
        }


        public double getProgress() {
            return progress;
        }

        public void setTask(BaseTask<?> baseTask) {
            task = baseTask;
        }
    }


    /**
     * 任务管理器
     */
    @Setter
    @Getter
    protected BaseTaskManager taskManager;
    /**
     * 是否正在执行
     */
    protected Boolean isRunning = false;
    /**
     * 是否已经停止
     */
    protected Boolean isStop = false;

    @Getter
    private String errorMsg = "";
    /**
     * 当前进度
     */
    @Getter
    protected Double progress = 0.0d;
    /**
     * 当前进度名称
     */
    @Getter
    protected String progressDetail = "";
    /**
     * 观察
     */
    protected StopWatch stopWatch = new StopWatch();
    /**
     * 任务描述
     */
    @Getter
    protected String desc;

    protected Date createTime = new Date();
    /**
     * 开始时间
     */
    protected Date startTime;
    /**
     * 任务id
     */
    @Getter
    protected String uuid = UuidUtils.getStringUuid();
    /**
     * 最小通知时间阈值 单位:ms 默认五百毫秒
     */
    @Setter
    protected long minNoticeThreshold = 500;

    private long lastNoticeTime = 0L;

    T result = null;

    protected List<TaskStatusNotifyListener> progressListenerList = new ArrayList<>();

    /**
     * 成功回调
     */
    protected Handler<T> successHandle;
    /**
     * 失败回调
     */
    protected Handler<Throwable> errorHandle;


    private final CountDownLatch countDownLatch = new CountDownLatch(1);


    public <S extends BaseTask<T>> S successHandle(Handler<T> handler) {
        this.successHandle = handler;
        return (S) this;
    }

    public <S extends BaseTask<T>> S errorHandle(Handler<Throwable> handler) {
        this.errorHandle = handler;
        return (S) this;
    }

    public void addProgressListener(TaskStatusNotifyListener taskStatusNotifyListener) {
        progressListenerList.add(taskStatusNotifyListener);
    }


    protected int getTaskLength() {
        if (this.taskManager != null) {
            return this.taskManager.getTaskLength();
        }
        return 0;
    }

    /**
     * 默认开始时的进度条 -1表示不确定，但是开始了
     */
    public void defaultStartProgress() {
        progress = 0d;
    }

    public BaseTask desc(String desc) {
        this.desc = desc;
        return this;
    }

    protected void checkState() throws InterruptedException {
        if (isInterrupted()) {
            throw new InterruptedException("Interrupted");
        }
    }

    public T waitForResult() {
        try {
            this.countDownLatch.await(600, TimeUnit.SECONDS);
            return this.result;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void run() {
        try {
            taskStart();
            if (!isStop) {
                stopWatch.start();
                defaultStartProgress();
                startTime = new Date();
                this.result = task();
                if (this.successHandle != null) {
                    this.successHandle.handle(this.result);
                }


            }
            taskFinish();
        } catch (Exception e) {
            if (this.errorHandle != null) {
                this.errorHandle.handle(e);
            }
            log.error("发生异常", e);
            taskError(e.getMessage());
        } finally {
            stopWatch.stop();
            if (!StringUtils.isEmpty(getTaskName())) {
                log.info("{} 任务耗时{}秒", getTaskName(), stopWatch.getTotalTimeSeconds());
            }
            this.countDownLatch.countDown();

        }
        notifyTaskManager();
    }


    private void notifyTaskManager() {
        if (taskManager != null) {
            taskManager.noticeTaskFinished(this);
        }
    }

    /**
     * 通知任务已经结束
     */
    public void taskFinish() {
        isStop = true;
        isRunning = false;
        for (TaskStatusNotifyListener taskStatusNotifyListener : progressListenerList) {
            taskStatusNotifyListener.finish();
        }
    }

    /**
     * 通知任务已经结束
     */
    public void taskStart() {
        isStop = false;
        isRunning = true;
        for (TaskStatusNotifyListener taskStatusNotifyListener : progressListenerList) {
            taskStatusNotifyListener.start();
        }
    }

    /**
     * 通知任务已经异常
     */
    public void taskError(String message) {
        isStop = true;
        isRunning = false;
        errorMsg = message;
        this.interrupt();
    }

    /**
     * 执行任务
     */
    public abstract T task() throws InterruptedException;

    public abstract String getTaskName();


    /**
     * 杀死一个任务
     */
    public void kill() {
        taskManager.noticeTaskFinished(this);
        isStop = true;
        isRunning = false;
        this.interrupt();
    }

    /**
     *
     * @param progressValue 当前进度
     * @param detail 当前进度名称
     */
    public void setProgress(double progressValue, String detail) {
        try {
            long now = System.currentTimeMillis();
            if (now - this.lastNoticeTime >= this.minNoticeThreshold) {
                this.lastNoticeTime = System.currentTimeMillis();
                for (TaskStatusNotifyListener taskStatusNotifyListener : progressListenerList) {
                    taskStatusNotifyListener.progress(progressValue, detail);
                }
            }
            progress = progressValue;
            if (StringUtils.isNotEmpty(detail)) {
                progressDetail = detail;
            }
        } catch (IllegalStateException e) {
            log.error("error is ", e);
        } catch (Exception e) {
            throw e;
        }
    }


}
