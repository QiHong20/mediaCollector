package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.qihong.model.enums.BackupFileTypeEnum;
import com.qihong.model.vo.BaseBackupTaskInfoVO;
import lombok.Data;

import java.util.Date;
import java.util.Objects;

/**
 * 资源备份表
 *
 * @TableName resource_backup
 */
@TableName(value = "resource_backup")
@Data
public class ResourceBackup {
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
     * @see BackupFileTypeEnum#getType()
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

//    /**
//     * 备份状态 0 待备份 1 正在备份  2 备份成功 3 备份失败
//     */
//    private Integer uploadStatus;
//
//    private String uploadMsg;
//    /**
//     * 备份状态 0 待备份 1 正在备份  2 备份成功 3 备份失败
//     */
//    private Integer moveStatus;
//
//    private String moveMsg;
//    /**
//     * 备份状态 0 待备份 1 正在备份  2 备份成功 3 备份失败
//     */
//    private Integer deleteStatus;
//
//    private String deleteMsg;
    /**
     * 数据编解码密码
     */
    private String dataPwd;


    /**
     * 备份源 （aliyun
     */
    private String backupSource;

    /**
     *
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /**
     *
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;


    @TableField(exist = false)
    public BaseBackupTaskInfoVO taskInfo;


    public boolean isBackuped() {
        return Objects.equals(backupStatus, 2);
    }

    public boolean isBackuping() {
        return Objects.equals(backupStatus, 1);
    }


}
