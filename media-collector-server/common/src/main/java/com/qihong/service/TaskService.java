package com.qihong.service;

import com.qihong.common.task.executor.BaseTask;
import com.qihong.model.vo.TaskGroupVO;
import com.qihong.model.vo.TaskStatusNotifyListener;
import com.qihong.websocket.WebsocketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class TaskService {

    @Autowired
    private WebsocketService websocketService;

    @Autowired
    private IMovieService movieService;


    @Autowired
    private ITvService tvService;

    @Autowired
    private ICartoonService cartoonService;


    private Boolean needSendLast = false;


    @Autowired
    private MessageService messageService;


    Map<String, Map<String, TaskGroupVO.TaskItemVO>> tasks = new HashMap<>();

    //https://blog.csdn.net/u012816626/article/details/111090575
    public void notifyTaskProgress(BaseTask<?> baseTask) {
        log.info("通知任务进度：taskName:{},progress:{}", baseTask.getTaskName(), baseTask.getProgress());
        // 维护任务列表
        Map<String, TaskGroupVO.TaskItemVO> taskGroup = tasks.computeIfAbsent(baseTask.getTaskManager().getTaskQueueName(), key -> new HashMap<>());
        TaskGroupVO.TaskItemVO taskItemVO = taskGroup.computeIfAbsent(baseTask.getUuid(), key -> new TaskGroupVO.TaskItemVO());
        taskItemVO.setTaskName(baseTask.getTaskName());
        taskItemVO.setTaskGroupName(baseTask.getTaskManager().getTaskQueueName());
        taskItemVO.setProgress(baseTask.getProgress());
        taskItemVO.setProgressDetail(baseTask.getProgressDetail());
        taskItemVO.setUuid(baseTask.getUuid());
        messageService.notifyTaskStatus("progress", taskItemVO);
    }


    public List<TaskGroupVO> getCurrentTasks() {
        List<TaskGroupVO> list = new ArrayList<>();
        for (String groupName : tasks.keySet()) {
            if (tasks.get(groupName).values().size() <= 0) {
                continue;
            }
            TaskGroupVO taskGroupVO = new TaskGroupVO();
            taskGroupVO.setTaskGroupName(groupName);
            taskGroupVO.setTaskList(tasks.get(groupName).values().stream().toList());
            list.add(taskGroupVO);
        }

        return list;
    }

    public void notifyTaskFinish(BaseTask<?> baseTask) {

        log.info("通知任务结束：taskName:{}", baseTask.getTaskName());
        // 维护任务列表
        Map<String, TaskGroupVO.TaskItemVO> taskGroup = tasks.computeIfAbsent(baseTask.getTaskManager().getTaskQueueName(), key -> new HashMap<>());
        TaskGroupVO.TaskItemVO taskItemVO = taskGroup.remove(baseTask.getUuid());
        messageService.notifyTaskStatus("finish", taskItemVO);
    }

    public void notifyTaskError(BaseTask<?> baseTask) {

        log.info("通知任务异常：taskName:{},errorMsg:{}", baseTask.getTaskName(), baseTask.getErrorMsg());
        Map<String, TaskGroupVO.TaskItemVO> taskGroup = tasks.computeIfAbsent(baseTask.getTaskManager().getTaskQueueName(), key -> new HashMap<>());
        TaskGroupVO.TaskItemVO taskItemVO = taskGroup.remove(baseTask.getUuid());
        taskItemVO.setErrorMessage(baseTask.getErrorMsg());
        messageService.notifyTaskStatus("error", taskItemVO);
    }

    public void notifyTaskStart(BaseTask<?> baseTask) {
        log.info("通知任务开始：taskName:{}", baseTask.getTaskName());
        // 维护任务列表
        Map<String, TaskGroupVO.TaskItemVO> taskGroup = tasks.computeIfAbsent(baseTask.getTaskManager().getTaskQueueName(), key -> new HashMap<>());
        TaskGroupVO.TaskItemVO taskItemVO = taskGroup.computeIfAbsent(baseTask.getUuid(), key -> new TaskGroupVO.TaskItemVO());
        taskItemVO.setTaskName(baseTask.getTaskName());
        taskItemVO.setTaskGroupName(baseTask.getTaskManager().getTaskQueueName());
        taskItemVO.setProgress(baseTask.getProgress());
        taskItemVO.setUuid(baseTask.getUuid());
        messageService.notifyTaskStatus("start", taskItemVO);

    }

    public void notifyTaskPause(BaseTask<?> baseTask) {

        log.info("通知任务暂停：taskName:{}", baseTask.getTaskName());
//TODO
    }

    public void notifyTaskResume(BaseTask<?> baseTask) {
        log.info("通知任务恢复：taskName:{}", baseTask.getTaskName());
//TODO
    }


    public TaskStatusNotifyListener getDefaultProgressListener(BaseTask<?> baseTask) {

        return new TaskStatusNotifyListener() {
            @Override
            public void finish() {
                if (!baseTask.getTaskManager().needNotifyUi()) {
                    return;
                }
                TaskService.this.notifyTaskFinish(baseTask);
            }

            @Override
            public void start() {
                if (!baseTask.getTaskManager().needNotifyUi()) {
                    return;
                }
                TaskService.this.notifyTaskStart(baseTask);

            }

            @Override
            public void progress(Double progress, String detail) {
                if (baseTask.getTaskManager()==null||!baseTask.getTaskManager().needNotifyUi()) {
                    return;
                }
                TaskService.this.notifyTaskProgress(baseTask);
            }

            @Override
            public void error(String message) {
                if (!baseTask.getTaskManager().needNotifyUi()) {
                    return;
                }
                TaskService.this.notifyTaskError(baseTask);
            }
        };
    }


}
