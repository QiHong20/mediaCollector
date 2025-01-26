package com.qihong.model.vo;

import com.qihong.model.enums.MovieScraperTypeEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class MovieScraperMeta {
    /**
     * 刮削类别
     */
    private MovieScraperTypeEnum movieScraperTypeEnum;
//    /**
//     * 电影名称
//     */
//    private String movieName;
    /**
     * 平台id（TMDB ID ,IMDBID等）
     */
    private String target;

    private Integer movieId;
    /**
     * 附带的
     */
    private Object attach;

    public MovieScraperMeta(MovieScraperTypeEnum movieScraperTypeEnum, Integer movieId, String target) {
        this(movieScraperTypeEnum, movieId, target, null);
    }

    public MovieScraperMeta(MovieScraperTypeEnum movieScraperTypeEnum, Integer movieId, String target, Object attach) {
        this.movieScraperTypeEnum = movieScraperTypeEnum;
        this.target = target;
        this.movieId = movieId;
        this.attach = attach;
    }


}
