package com.qihong.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class TaskGroupVO {

    /**
     * 任务组名称
     */
    private String taskGroupName;

    /**
     * 任务列表
     */
    private List<TaskItemVO> taskList;


    @Data
    public static class TaskItemVO {
        /**
         * 任务uuid
         */
        private String uuid;
        /**
         * 任务名称
         */
        private String taskName;
        /**
         * 任务组名称
         */
        private String taskGroupName;

        /**
         * 进度
         */
        private Double progress;
        /**
         * 进度细节名称
         */
        private String progressDetail;

        private String errorMessage;

    }
}
