package com.qihong.model.vo.search.tmdb;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.model.enums.TvScraperTypeEnum;
import com.qihong.model.vo.search.base.BaseTvSearchVo;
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
public class TmdbTvSearchVo implements BaseTvSearchVo {
    private Double popularity;
    private Integer id;
    private Boolean video;
    @JsonProperty("vote_count")
    private Integer voteCount;

    @JsonProperty("first_air_date")
    private String firstAirDate;
    @JsonProperty("vote_average")
    private Double voteAverage;

    @JsonProperty("origin_country")
    private List<String> originCountry;
    private String name;
    @JsonProperty("release_date")
    private String releaseDate;
    @JsonProperty("original_language")
    private String originalLanguage;
    @JsonProperty("original_name")
    private String originalName;
    @JsonProperty("genre_ids")
    private List<Integer> genreIds;
    @JsonProperty("backdrop_path")
    private String backdropPath;
    private Boolean adult;
    private String overview;
    @JsonProperty("poster_path")
    private String posterPath;

    @Override
    public String getSearchId() {
        return id + "";
    }

    @Override
    public TvScraperTypeEnum getType() {
        return TvScraperTypeEnum.TMDB;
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
    public String getTitle() {
        return name;
    }

    @Override
    public String getOutline() {
        return null;
    }
}
