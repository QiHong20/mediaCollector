package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.File;
import java.util.Date;

import com.qihong.model.vo.FileEntityType;
import lombok.Data;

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
     * 0-等待中,1-下载中,2-已完成,3-已暂停,4-失败
     */
    private Integer status;

    /**
     * 下载保存路径
     */
    private String downloadPath;

    /**
     * 下载进度0-1
     */
    private Double progress;

    /**
     * 下载速度(B/s)
     */
    private Long downloadSpeed;

    /**
     * 已上传量(字节)
     */
    private Long uploaded;

    @TableField("`index`")
    private Integer index;

    /**
     * 是否需要下载
     */
    private Integer needDownload;

    private Long fileSize;

    /**
     * 已下载量(字节)
     */
    private Long downloaded;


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
