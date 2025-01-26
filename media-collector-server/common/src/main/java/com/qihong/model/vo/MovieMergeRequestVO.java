package com.qihong.model.vo;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class MovieMergeRequestVO {
    /**
     * 合并的影片
     */
    @NotEmpty
    private List<Integer> movieList;

    /**
     * 主体
     */
    @NotNull
    private Integer mainMovieId;


}
