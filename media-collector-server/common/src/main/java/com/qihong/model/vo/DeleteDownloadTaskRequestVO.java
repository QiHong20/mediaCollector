package com.qihong.model.vo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeleteDownloadTaskRequestVO {
    @NotNull
    private Long taskId;
    @NotNull
    private Boolean needDeleteFiles;
}
