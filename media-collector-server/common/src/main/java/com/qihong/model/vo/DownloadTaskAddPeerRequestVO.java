package com.qihong.model.vo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DownloadTaskAddPeerRequestVO {
    @NotNull
    private Long taskId;

    private String ipPort;

}
