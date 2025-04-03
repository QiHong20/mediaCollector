package com.qihong.model.vo;

import lombok.Data;

@Data
public class DownloadTaskNoticeVO {

    private String infoHash;
    private Float progress;
    private String name;
    private Long downloadSpeed;

    private Integer status;
}
