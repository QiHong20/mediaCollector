package com.qihong.model.vo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetRepeatMovieRequestVO {
    /**
     *
     */
    @NotNull
    private Integer libraryId;
    /**
     * 1 md5 2 匹配值
     */
    @NotNull
    private Integer queryProperty1;
}
