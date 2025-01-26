package com.qihong.controller;

import com.qihong.annotations.ModifyData;
import com.qihong.common.task.executor.BaseTask;
import com.qihong.common.task.executor.FastFfmpegTaskManager;
import com.qihong.common.task.executor.SlowFfmpegTaskManager;
import com.qihong.service.TaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/task")
@Slf4j
public class TaskManagerController extends BaseController {

    @Autowired
    private SlowFfmpegTaskManager slowFfmpegTaskManager;

    @Autowired
    private FastFfmpegTaskManager fastFfmpegTaskManager;

    @Autowired
    private TaskService taskService;

    /**
     * 添加一个任务
     */
    @RequestMapping("addSingleTask")
    @ModifyData
    public void add() {
        BaseTask<Void> task = new BaseTask<>() {
            @Override
            public Void task() throws InterruptedException {
                //100ms 一次
                for (int i = 1; i <= 5000; i++) {
                    setProgress((1 / (float) 5000) * (i - 1), "当前进度：" + (1 / (float) 5000) * (i - 1));
//                    log.info("{},处理至{}%", getTaskName(), getProgress());
                    sleep(10);
                }
                return null;
            }

            @Override
            public String getTaskName() {
                return "处理mp4";
            }
        };
        task.addProgressListener(taskService.getDefaultProgressListener(task));
        fastFfmpegTaskManager.addTask(task);
        BaseTask<Void> task2 = new BaseTask<>() {
            @Override
            public Void task() throws InterruptedException {
                //100ms 一次
                for (int i = 1; i <= 5000; i++) {
                    setProgress((1 / (float) 5000) * (i - 1), null);
//                    log.info("{},处理至{}%", getTaskName(), getProgress());
                    sleep(10);
                }
                return null;
            }

            @Override
            public String getTaskName() {
                return "处理mp4 slow";
            }
        };
        task2.addProgressListener(taskService.getDefaultProgressListener(task2));
        slowFfmpegTaskManager.addTask(task2);
    }


//    @RequestMapping("/stop/{uuid}")
//    @ModifyData
//    public Result<Void> stop(@PathVariable String uuid) {
//        slowFfmpegTaskManager.kill(uuid);
//        return Result.success();
//    }

}
