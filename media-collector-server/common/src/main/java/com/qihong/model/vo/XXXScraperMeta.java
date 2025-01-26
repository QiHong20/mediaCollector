package com.qihong.model.vo;

import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.search.base.BaseMovieSearchVo;
import com.qihong.model.vo.search.javlibrary.XXXSearchVo;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class XXXScraperMeta {
    /**
     * 刮削类别
     */
    private MovieScraperTypeEnum xxxScraperTypeEnum;
    /**
     * 电影名称
     */
    private String movieName;

    private BaseMovieSearchVo movieSearchVo;

    public XXXScraperMeta(XXXSearchVo xxxSearchVo) {
        this.xxxScraperTypeEnum = xxxSearchVo.getScraperType();
        this.movieSearchVo = xxxSearchVo;
    }

    public XXXScraperMeta(MovieScraperTypeEnum xxxScraperTypeEnum, String movieName) {
        this.xxxScraperTypeEnum = xxxScraperTypeEnum;
        this.movieName = movieName;
    }
}
