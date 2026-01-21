package com.qihong.model.vo;

import lombok.Data;

@Data
public class InfoDownloadTaskRequestVO {
    /**
     * magnet url 或 torrent file base64
     */
    private String magnetUrl;

    private String torrentData;
}
