package com.qihong.model.vo.search.base;

import com.qihong.model.enums.MovieScraperTypeEnum;

/**
 * @author qihong
 */
public interface BaseMovieSearchVo {

    String getSearchId();

    String getUrl();


    String getYear();

    String getTitle();

    String getPosterUrl();

    String getBackgroundUrl();

    /**
     * 情节
     */
    String getPlot();

    /**
     * 大纲
     */
     String getOutline();

     MovieScraperTypeEnum getType();

}
