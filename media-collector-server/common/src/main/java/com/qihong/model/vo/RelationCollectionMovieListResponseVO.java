package com.qihong.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class RelationCollectionMovieListResponseVO {
    private String name;
    private List<MovieListResponseVO> movieList;
}
