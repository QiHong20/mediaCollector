package com.qihong.model.vo;

import com.qihong.common.task.executor.BaseTask;
import com.qihong.utils.BeanUtils;
import lombok.Data;

import java.util.Date;

@Data
public class TaskListItemVO {

    private Boolean isRunning = false;

    private Boolean isStop = false;

    private Double progress = 0.0d;

    private String desc;

    private String taskName;
    private String uuid;

    private Date startTime;

    private Date createTime;

    public static TaskListItemVO from(BaseTask baseTask) {
        TaskListItemVO copy = BeanUtils.copy(baseTask, TaskListItemVO.class);
        return copy;
    }
}
