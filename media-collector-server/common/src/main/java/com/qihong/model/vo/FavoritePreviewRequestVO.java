package com.qihong.model.vo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class FavoritePreviewRequestVO {
    @NotNull
    private Integer libraryId;
}
