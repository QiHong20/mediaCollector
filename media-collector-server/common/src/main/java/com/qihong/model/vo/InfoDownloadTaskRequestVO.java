package com.qihong.model.vo;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class InfoDownloadTaskRequestVO {
    /**
     * magnet url 或 torrent file base64
     */
    @NotEmpty
    private String url;
}
