package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.model.enums.MagnetDownloadTaskStatusEnum;
import lombok.Data;
import org.libtorrent4j.TorrentStatus;

import java.io.File;

@Data
public class DownloadTaskStatusVO {
    @JsonIgnore
    private String downloadPath;
    @JsonIgnore
    private File resumePath;
    /**
     * 任务名称
     */
    private String name;

    private Long needDownloadFileSize;
    private Integer needDownloadFileCount;
    private Integer completeFileCount;
    /**
     * infoHash
     */
    private String infoHash;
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
    private TorrentStatus.State state;
    /**
     *下载连接数（当前正在下载的 Peer 数量，包括普通 Peer + Seed）
     */
    private Integer peers;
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
     * 当前状态
     *
     * @see MagnetDownloadTaskStatusEnum#getType()
     */
    private Integer status;
    /**
     * 下载速度
     */
    private Long downloadSpeed = 0L;
    /**
     * 上传速度
     */
    private Long uploadSpeed = 0L;
    /**
     * 当前进度
     */
    private Float progress;
    /**
     * 总下载量
     */
    private Long downloaded;
    /**
     * 总上传量
     */
    private Long uploaded;
    @JsonIgnore
    private Long initUploaded;
    /**
     * 检查文件进度
     */
    private Float checkFileProgress;

    @JsonProperty("torrentState")
    public String torrentState() {
        if (state != null) {
            return state.name();
        }
        return "";
    }

}
