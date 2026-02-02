package com.qihong.model.vo;

import lombok.Data;

@Data
public class DownloadFileInfo {

    private Integer index;
    /**
     * 文件路径
     */
    private String path;

    /**
     * 是否需要下载
     */
    private Boolean needDownload;
    /**
     * 文件大小
     */
    private Long fileSize;

    private Boolean isPaddingFile;

}
