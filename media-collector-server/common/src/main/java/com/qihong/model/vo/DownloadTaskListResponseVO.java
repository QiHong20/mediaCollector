package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.model.entity.DownloadTasks;
import com.qihong.utils.BeanUtils;
import lombok.Data;
import org.libtorrent4j.TorrentStatus;

import java.io.File;
import java.util.Date;

@Data
public class DownloadTaskListResponseVO {
    private Long id;

    /**
     * 0-等待中,1-下载中,2-已完成,3-已暂停,4-失败
     */
    private Integer status;

    /**
     * 是否下载完成
     */
    private Integer finished;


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


    @JsonIgnore
    private String downloadPath;
    @JsonIgnore
    private File resumePath;


    @JsonIgnore
    private Long lastNoticeTime = System.currentTimeMillis();
    @JsonIgnore
    private Long lastSaveResumeDataTime = System.currentTimeMillis();
    /**
     * 上一个进度的下载量
     */
    private Long lastProgressDownloaded = 0L;
    /**
     * 上一次的上传量
     */
    private Long lastProgressUploaded = 0L;
    /**
     * 当前状态
     */
    @JsonIgnore
    private TorrentStatus.State state;

    /**
     * 当前连接的 Seed（种子节点）数量（已完成下载的节点）。
     */
    private Integer seeds;
    /**
     * 已完成下载的 Peer 数量（即有多少 Peer 已经下载完毕）。
     */
    private Integer complete;
    /**
     * 已下载的片段（Piece）数量
     */
    private Integer pieces;

    /**
     * 当前总连接数（包括 Peer 和 Seed）。
     */
    private Integer connections;
    /**
     * 当前上传连接数（正在向其他 Peer 上传数据的连接数）。
     */
    private Integer uploads;
    /**
     * 未完成下载的 Peer 数量（仍在下载中的 Peer）。
     */
    private Integer incomplete;

    /**
     * 是否做种中
     */
    private Boolean seeding = false;

    /**
     * 上传速度
     */
    private Long uploadSpeed = 0L;


    /**
     * 检查文件进度
     */
    private Double checkFileProgress;

    @JsonProperty("torrentState")
    public String torrentState() {
        if (state != null) {
            return state.name();
        }
        return "";
    }

    public static DownloadTaskListResponseVO from(DownloadTasks downloadTasks) {
        return BeanUtils.copy(downloadTasks, DownloadTaskListResponseVO.class);
    }
}
