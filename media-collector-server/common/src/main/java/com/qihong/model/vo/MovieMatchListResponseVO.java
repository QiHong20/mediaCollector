package com.qihong.model.vo;

import com.qihong.model.vo.search.base.BaseMovieSearchVo;
import com.qihong.utils.BeanUtils;
import lombok.Data;

@Data
public class MovieMatchListResponseVO {
    /**
     * 标题
     */
    private String title;
    /**
     * 简介
     */
    private String overview;
    /**
     * 年份
     */
    private String year;

    private String posterUrl;

    private Integer scraperType;
    /**
     * 列表id 通过url解析出来的 目标原网站的id
     */
    private String matchId;

    private String url;


    public static MovieMatchListResponseVO from(BaseMovieSearchVo baseMovieSearchVo) {
        MovieMatchListResponseVO copy = BeanUtils.copy(baseMovieSearchVo, MovieMatchListResponseVO.class);
        copy.setTitle(baseMovieSearchVo.getTitle());
        copy.setYear(baseMovieSearchVo.getYear());
        copy.setPosterUrl("/movie/match/file/byte/" + baseMovieSearchVo.getType().getType() + "?url=" + baseMovieSearchVo.getPosterUrl());
        copy.setOverview(baseMovieSearchVo.getOutline());
        copy.setScraperType(baseMovieSearchVo.getType().getType());
        copy.setMatchId(baseMovieSearchVo.getSearchId());
        copy.setUrl(baseMovieSearchVo.getUrl());
        return copy;
    }

}
