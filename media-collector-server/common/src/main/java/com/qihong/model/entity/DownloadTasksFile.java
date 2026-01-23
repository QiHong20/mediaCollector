package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.qihong.model.vo.FileEntityType;
import lombok.Data;

import java.util.Date;

/**
 * 下载任务文件表
 *
 * @TableName download_tasks_file
 */
@TableName(value = "download_tasks_file")
@Data
public class DownloadTasksFile  implements FileEntityType {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 任务id
     */
    private Long taskId;
    /**
     * 任务的hash
     */
    private String infoHash;

    /**
     * 下载保存路径
     */
    private String downloadPath;

    @TableField("`index`")
    private Integer index;

    /**
     * 是否需要下载
     */
    private Integer needDownload;

    private Long fileSize;


    /**
     * 资源路径
     */
    private String filePath;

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

    /**
     * 完成时间
     */
    private Date completeTime;
}
