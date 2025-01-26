package com.qihong.model.vo;

import lombok.Data;

import java.util.Date;

@Data
public class BaseBackupTaskInfoVO {
    /**
     * 备份文件id（第三方文件id
     */
    private String backupFileId;
    /**
     * 任务id
     */
    private String taskId;
    /**
     * 进度
     */
    private Double progress;
    /**
     * 备份的文件地址
     */
    private String filePath;
    /**
     * 云端地址
     */
    private String backupFilePath;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 修改时间
     */
    private Date updateTime;
}
