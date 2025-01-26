package com.qihong.model.vo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class SingleMovieSettingVO {
    @NotNull
    private Integer movieId;


    /**
     * 标签
     */
    private List<String> tagList;
    /**
     * 类别
     */
    private List<String> genreList;
}
