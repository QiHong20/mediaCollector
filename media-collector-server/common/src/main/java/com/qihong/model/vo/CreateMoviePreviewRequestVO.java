package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateMoviePreviewRequestVO {
    @NotNull
    private Integer movieFileId;
    /**
     * 开始时间
     */
    @NotNull
    private Double time;

    /**
     * 持续时间
     */
    @NotNull
    private Double duration;

    @JsonIgnore
    private Integer userId;
}
