package com.qihong.model.vo;

import com.qihong.model.entity.DownloadTasks;
import com.qihong.utils.BeanUtils;
import lombok.Data;

import java.util.Date;

@Data
public class DownloadTaskListResponseVO {
    private Long id;

    /**
     * 0-等待中,1-下载中,2-已完成,3-已暂停,4-失败
     */
    private Integer status;

    /**
     * 下载保存路径
     */
    private String downloadPath;

    private Long needDownloadFileSize;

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
     * 资源名称
     */
    private String name;

    /**
     * 类型 1 磁力链  2 torrent
     */
    private Integer type;


    /**
     * 总大小(字节)
     */
    private Long totalSize;

    /**
     * 文件数量
     */
    private Integer fileCount;
    private Integer needDownloadFileCount;

    /**
     * 资源描述
     */
    private String description;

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

    /**
     * 完成的文件数量
     */
    private Integer completeFileCount;

    public static DownloadTaskListResponseVO from(DownloadTasks downloadTasks) {
        return BeanUtils.copy(downloadTasks, DownloadTaskListResponseVO.class);
    }
}
