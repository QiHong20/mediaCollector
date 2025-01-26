package com.qihong.model.vo.search.tmdb;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.search.base.BaseMovieSearchVo;
import com.qihong.utils.DateUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.List;

/**
 * @author qihong
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class TmdbMovieSearchVo implements BaseMovieSearchVo {
    private Double popularity;
    private Integer id;
    private Boolean video;
    @JsonProperty("vote_count")
    private Integer voteCount;
    @JsonProperty("vote_average")
    private Double voteAverage;
    private String title;
    @JsonProperty("release_date")
    private String releaseDate;
    @JsonProperty("original_language")
    private String originalLanguage;
    @JsonProperty("original_title")
    private String originalTitle;
    @JsonProperty("genre_ids")
    private List<Integer> genreIds;
    @JsonProperty("backdrop_path")
    private String backdropPath;
    private Boolean adult;
    private String overview;
    @JsonProperty("poster_path")
    private String posterPath;

    @Override
    public String getUrl() {
        return null;
    }

    @Override
    public String getSearchId() {
        return id + "";
    }

    @Override
    public MovieScraperTypeEnum getType() {
        return MovieScraperTypeEnum.TMDB;
    }

    @Override
    public String getYear() {
        if (StringUtils.isEmpty(releaseDate)) {
            return "0";
        } else {
            Date parse = DateUtils.parse(releaseDate, "yyyy-MM-dd");
            return DateUtils.format(parse, "yyyy");
        }
    }

    @Override
    public String getPosterUrl() {
        return posterPath;
    }

    @Override
    public String getBackgroundUrl() {
        return backdropPath;
    }

    @Override
    public String getTitle() {
        return title;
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
