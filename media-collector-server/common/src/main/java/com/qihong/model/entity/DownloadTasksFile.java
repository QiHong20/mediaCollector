package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 下载任务文件表
 * @TableName download_tasks_file
 */
@TableName(value ="download_tasks_file")
@Data
public class DownloadTasksFile {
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

    /**
     * 是否需要下载
     */
    private Integer needDownload;

    /**
     * 已下载量(字节)
     */
    private Long downloaded;

    /**
     * 当前连接的对等节点数
     */
    private Integer peers;

    /**
     * 当前种子数
     */
    private Integer seeders;

    /**
     * 磁力链的info_hash，40字符SHA1值
     */
    private String infoHash;

    /**
     * 资源路径
     */
    private String filePath;

    /**
     * 类型 1 磁力链  2 torrent
     */
    private Integer type;

    /**
     * 每个块的大小
     */
    private Integer pieceLength;

    /**
     * 总共的块数量
     */
    private Integer pieceAmount;

    /**
     *
     */
    private Date createTime;

    /**
     *
     */
    private Date updateTime;

    /**
     * 完成时间
     */
    private Date completeTime;
}
