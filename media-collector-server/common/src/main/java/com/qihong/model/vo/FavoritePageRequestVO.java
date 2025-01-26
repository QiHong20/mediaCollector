package com.qihong.model.vo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class FavoritePageRequestVO {
    @NotNull
    private Integer libraryId;
}
