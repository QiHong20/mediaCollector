package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 下载任务表
 * @TableName download_tasks
 */
@TableName(value ="download_tasks")
@Data
public class DownloadTasks {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联的资源ID
     */
    private Long resourceId;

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
