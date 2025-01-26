package com.qihong.model.vo;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MovieFileAddSubtitleRequestVO {
    @NotNull
    private Long movieFileId;
    /**
     * base64
     */
    @NotEmpty
    private String fileData;


    @NotEmpty
    private String fileName;
}
