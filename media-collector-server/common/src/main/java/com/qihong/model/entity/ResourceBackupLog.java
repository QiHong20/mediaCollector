package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 资源备份日志表
 *
 * @TableName resource_backup_log
 */
@TableName(value = "resource_backup_log")
@Data
public class ResourceBackupLog {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     *
     */
    private String uuid;

    /**
     * 文件类型
     */
    private Integer fileType;

    /**
     *
     */
    private Long fileSize;

    /**
     * 文件地址
     */
    private String filePath;

    /**
     * 备份文件地址
     */
    private String backupFilePath;

    /**
     * 第三方备份任务id
     */
    private String backupTaskId;

    /**
     * 第三方备份文件id
     */
    private String backupFileId;

    /**
     * 备份的结果
     */
    private String backupData;

    /**
     * 备份的细节
     */
    private String backupDetail;
    /**
     * 备份状态 0 未备份 1 正在备份  2 备份成功 3 备份失败
     */
    private Integer backupStatus;
    /**
     * 当前操作
     * 0 无 1 备份  2 移动  3 删除
     *
     */
    private Integer operate;
    /**
     * 操作状态 0 待操作 1 正在操作 2 操作成功 3 操作失败
     */
    private Integer operateStatus;
    /**
     * 操作失败原因
     */
    private String operateMsg;
//
//
//    /**
//     * 备份状态 0 待备份 1 正在备份  2 备份成功 3 备份失败
//     */
//    private Integer uploadStatus;
//    /**
//     * 备份状态 0 待备份 1 正在备份  2 备份成功 3 备份失败
//     */
//    private Integer moveStatus;
//    /**
//     * 备份状态 0 待备份 1 正在备份  2 备份成功 3 备份失败
//     */
//    private Integer deleteStatus;

    /**
     * 备份源 （aliyun
     */
    private String backupSource;

    /**
     *
     */
    private Date createTime;

    /**
     *
     */
    private Date updateTime;
}
