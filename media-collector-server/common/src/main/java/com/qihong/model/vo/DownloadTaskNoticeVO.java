package com.qihong.model.vo;

import lombok.Data;

@Data
public class DownloadTaskNoticeVO {
    /**
     *
     */
    private String infoHash;
    /**
     * 当前进度
     */
    private Float progress;
    /**
     * 任务名称
     */
    private String name;
    /**
     * 下载速度
     */
    private Long downloadSpeed;
    /**
     * 任务装填
     */
    private Integer status;
    /**
     * 当前状态
     */
    private String torrentState;
}
