package com.qihong.model.vo;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class InfoDownloadTaskRequestVO {
    @NotEmpty
    private String url;
}
