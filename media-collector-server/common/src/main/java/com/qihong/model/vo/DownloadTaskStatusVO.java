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
    /**
     * infoHash
     */
    private String infoHash;
    @JsonIgnore
    private Long resumeLiftTime = System.currentTimeMillis();
    @JsonIgnore
    private Long progressLifeTime = System.currentTimeMillis();
    @JsonIgnore
    private Long resumeSaveTime = System.currentTimeMillis();
    /**
     * 上一个进度的下载量
     */
    private Long lastProgressDownloaded = 0L;
    /**
     * 当前状态
     */
    private TorrentStatus.State state;
    /**
     * 节点数
     */
    private Integer peers;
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
     * 当前进度
     */
    private Float progress;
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
