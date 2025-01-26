package com.qihong.model.vo.search.tmdb;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class TmdbMovieDetailVo {
    /**
     * 影片名称
     */
    private String title;
    /**
     * 是否成人
     */
    private Boolean adult;
    /**
     * 背景图片
     */
    @JsonProperty("backdrop_path")
    private String backdropPath;
    /**
     * 所属集合
     */
    @JsonProperty("belongs_to_collection")
    private BeLongsToCollection beLongsToCollection;
    private Long budget;
    /**
     * 类型
     */
    private List<Genres> genres;
    private String homepage;
    private Integer id;
    @JsonProperty("imdb_id")
    private String imdbId;
    @JsonProperty("original_language")
    private String originalLanguage;
    /**
     * 原作名称
     */
    @JsonProperty("original_title")
    private String originalTitle;
    private String overview;
    private Double popularity;
    @JsonProperty("poster_path")
    private String posterPath;
    @JsonProperty("production_companies")
    private List<ProductionCompanies> productionCompanies;
    @JsonProperty("production_countries")
    private List<ProductionCountries> productionCountries;
    /**
     * 发行时间
     */
    @JsonProperty("release_date")
    private String releaseDate;
    private Long revenue;
    /**
     * 时长
     */
    private Integer runtime;
    @JsonProperty("spoken_languages")
    private List<SpokenLanguages> spokenLanguages;
    /**
     * 状态
     */
    private String status;
    private String tagline;
    /**
     * 是否视频
     */
    private Boolean video;
    /**
     * 投票（平均）
     */
    @JsonProperty("vote_average")
    private Double voteAverage;
    /**
     * 投票数量
     */
    @JsonProperty("vote_count")
    private Integer voteCount;

    @Data
    @NoArgsConstructor
    public static class BeLongsToCollection {

        private Long id;
        private String name;
        @JsonProperty("poster_path")
        private String posterPath;
        @JsonProperty("backdrop_path")
        private String backdropPath;
    }

    @Data
    @NoArgsConstructor
    public static class Genres {
        private Integer id;
        private String name;
    }

    @Data
    @NoArgsConstructor
    public static class ProductionCompanies {
        private Integer id;
        @JsonProperty("logo_path")
        private String logoPath;
        private String name;
        @JsonProperty("origin_country")
        private String originCountry;
    }

    @Data
    @NoArgsConstructor
    public static class ProductionCountries {
        @JsonProperty("iso_3166_1")
        private String iso_3166_1;
        private String name;


    }

    @Data
    @NoArgsConstructor
    public static class SpokenLanguages {
        @JsonProperty("iso_639_1")
        private String iso_639_1;
        private String name;
        @JsonProperty("english_name")
        private String englishName;

    }
}
