package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.qihong.model.enums.MagnetDownloadTaskStatusEnum;
import com.qihong.model.vo.DownloadFileInfo;
import com.torrent4j.model.MetadataInfo;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 下载任务表
 *
 * @TableName download_tasks
 */
@TableName(value = "download_tasks")
@Data
public class DownloadTasks {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 状态
     * @see MagnetDownloadTaskStatusEnum#getType()
     */
    private Integer status;
    /**
     * 是否下载完成
     */
    private Integer finished;


    /**
     * 下载保存路径
     */
    private String downloadPath;
    /**
     * 所属库id
     */
    private Integer libraryId;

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

    /**
     * 每个块的大小
     */
    private Integer pieceLength;

    /**
     * 总共的块数量
     */
    private Integer pieceAmount;

    /**
     * 已下载量(字节)
     */
    private Long downloaded;


    /**
     * 磁力链的info_hash，40字符SHA1值
     */
    private String infoHash;

    /**
     * 资源名称
     */
    private String name;

    /**
     * 类型 1 磁力链  2 torrent
     */
    private Integer type;
    /**
     * 原始磁力链
     */
    private String magnetUrl;

    @TableField(select = false)
    private String torrentData;

    /**
     * 需要下载的file index列表，为空表示下载所有文件
     */
    private String files;


    /**
     * 总大小(字节)
     */
    private Long totalSize;
    /**
     * 需要下载的大小
     */
    private Long needDownloadFileSize;

    /**
     * 文件数量(总
     */
    private Integer fileCount;
    /**
     * 需要下载的文件数量
     */
    private Integer needDownloadFileCount;


    /**
     * 完成的文件数量
     */
    private Integer completeFileCount;


    /**
     * 资源描述
     */
    private String description;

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


    @TableField(exist = false)
    private List<DownloadFileInfo> fileList;
    @TableField(exist = false)
    private MetadataInfo torrentInfo;
}
