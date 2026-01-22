package com.qihong.model.vo;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DownloadTaskHardLinkRequestVO {
    @NotNull
    private Long taskId;

    @NotEmpty
    private String path;


}
