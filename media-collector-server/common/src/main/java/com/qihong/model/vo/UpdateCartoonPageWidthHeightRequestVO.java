package com.qihong.model.vo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateCartoonPageWidthHeightRequestVO {
    @NotNull
    private Integer id;
    @NotNull
    private Integer width;
    @NotNull
    private Integer height;
}
