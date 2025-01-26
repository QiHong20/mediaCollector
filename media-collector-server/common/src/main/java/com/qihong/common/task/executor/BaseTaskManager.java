package com.qihong.common.task.executor;


/**
 * 任务管理器
 */
public interface BaseTaskManager {

    String getThreadNamePrefix();

    int getPoolSize();

    /**
     * 任务长度
     */
    int getTaskLength();

    /**
     * 添加一个任务
     */
    void addTask(BaseTask task);

    /**
     * 被线程通知该线程已停止
     *
     * @param task 任务对象
     */
    void noticeTaskFinished(BaseTask task);

    /**
     * 被线程通知该线程已开始
     *
     * @param task 任务对象
     */
    void noticeTaskStart(BaseTask task);

    /**
     * 杀死某个操作
     *
     * @param taskId 任务id
     */
    void kill(String taskId);

    /**
     * 获取队列名称
     */
    String getTaskQueueName();

    default boolean needNotifyUi() {
        return false;
    }
}
