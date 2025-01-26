package com.qihong.model.vo.search.douban;

import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.search.base.BaseMovieSearchVo;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author qihong
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class DoubanMovieSearchVo implements BaseMovieSearchVo {
    private String title;

    private String year;

    private String posterUrl;

    private String backgroundUrl;

    private String id;

    @Override
    public String getUrl() {
        return null;
    }

    @Override
    public String getSearchId() {
        return id;
    }


    @Override
    public MovieScraperTypeEnum getType() {
        return MovieScraperTypeEnum.Douban;
    }


    @Override
    public String getOutline() {
        return null;
    }

    @Override
    public String getPlot() {
        return null;
    }
}
