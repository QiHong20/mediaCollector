package com.qihong.model.vo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MovieChangLibraryVO {
    @NotNull
    private Integer movieId;
    @NotNull
    private Integer libraryId;
}
