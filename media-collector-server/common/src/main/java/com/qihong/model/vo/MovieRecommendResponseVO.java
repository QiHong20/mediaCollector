package com.qihong.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class MovieRecommendResponseVO {
    /**
     * 继续播放的影片
     */
    private List<MovieListResponseVO> continueMovieList;
    /**
     * 未看的影片
     */
    private List<MovieListResponseVO> unViewedMovieList;
    /**
     * 最近观看的影片
     */
    private List<MovieListResponseVO> lastViewMovieList;
    /**
     * 最近添加的影片
     */
    private List<MovieListResponseVO> lastAddMovieList;
}
