package com.qihong.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class NotifyMovieMatchMessageVO {
    private Integer movieId;
    private List<MovieMatchListResponseVO> list;

    private Integer type;
    private String movieTitle;


}

