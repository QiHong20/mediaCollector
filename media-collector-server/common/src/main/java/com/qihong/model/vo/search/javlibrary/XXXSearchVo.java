package com.qihong.model.vo.search.javlibrary;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.search.base.BaseMovieSearchVo;
import com.qihong.service.api.WebScraperActorVO;
import com.qihong.utils.DateUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author qihong
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@EqualsAndHashCode(callSuper = false)
public class XXXSearchVo implements BaseMovieSearchVo {
    private String id;
    private String query;
    private String url;

    private String title;
    @JsonProperty("release_date")
    private String releaseDate;

    @JsonProperty("original_title")
    private String originalTitle;


    private String runtime;

    private Double rate;

    private String studio;

    private List<String> tags = new ArrayList<>();

    private List<String> genres = new ArrayList<>();

    private List<String> thumbs = new ArrayList<>();

    private List<WebScraperActorVO> actors = new ArrayList<>();

    private String director;
    /**
     * 系列
     */
    private String set;

    /**
     * 故事内容
     */
    private String plot;
    /**
     * 简介
     */
    private String outline;
    private String posterUrl;
    private String backgroundUrl;

    @JsonIgnore
    private MovieScraperTypeEnum scraperType;

    public String getPlot() {
        return plot;
    }


    @Override
    public String getSearchId() {
        return id;
    }





    @Override
    public String getYear() {
        if (StringUtils.isEmpty(releaseDate)) {
            return "0";
        } else {
            try {
                Date parse = DateUtils.parse(releaseDate, "yyyy-MM-dd");
                return DateUtils.format(parse, "yyyy");
            } catch (Exception e) {
            }
            try {
                Date parse = DateUtils.parse(releaseDate, "yyyy/MM/dd");
                return DateUtils.format(parse, "yyyy");
            } catch (Exception e) {
            }


            return releaseDate;

        }
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public MovieScraperTypeEnum getType() {
        return scraperType;
    }
}
