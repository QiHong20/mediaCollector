package com.qihong.model.vo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PropertyRequestVO {
    @NotNull
    private Integer libraryId;

    private String keyword;
}
