package com.qihong.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class GetRepeatMovieResponseVO {
    private long fileSize;
    private String md5;

    private String matchedId;
    private String title;
    private List<MovieListResponseVO> movieList;
}
