package com.qihong.model.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class MoreActorMovieList {
    private Integer actorId;

    private String actorName;

    private List<MovieListResponseVO> movieList = new ArrayList<>();
}
