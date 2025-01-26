package com.qihong.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class TaskStatusVO {

    private Integer running;

    private List<TaskGroupVO> taskGroupList;

}
