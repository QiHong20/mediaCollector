package com.qihong.model.vo;

import lombok.Data;
import org.libtorrent4j.TorrentStatus;

import java.io.File;

@Data
public class DownloadTaskStatusVO {
    private String downloadPath;
    private File resumePath;
    private String name;
    private String infoHash;
    private Long resumeLiftTime = System.currentTimeMillis();
    private Long progressLifeTime = System.currentTimeMillis();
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

}
