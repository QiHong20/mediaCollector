package com.qihong.model.vo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MovieFileDeleteSubtitleRequestVO {
    @NotNull
    private Long movieFileId;
    /**
     *
     */
    @NotNull
    private Integer subtitleInfoId;


}
