package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.SelectItem;
import com.qihong.model.vo.search.tmdb.TmdbMovieDetailVo;
import com.qihong.model.vo.search.tmdb.TmdbTvDetailVo;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName genre
 */
@TableName(value = "genre")
@Data
public class Genre implements Serializable, SelectItem<Integer> {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     *
     */
    private String genre;

    /**
     *
     */
    private Integer tmdbId;

    /**
     *
     */
    private Integer scraperType;

    @TableField(exist = false)
    private String libraryIds;


    @JsonIgnore
    public MovieScraperTypeEnum getScraperTypeEnum() {
        return MovieScraperTypeEnum.parse(scraperType);
    }

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    public static Genre from(TmdbMovieDetailVo.Genres genres) {
        Genre genre = new Genre();
        genre.setScraperType(MovieScraperTypeEnum.TMDB.getType());
        genre.setGenre(StringUtils.trim(genres.getName()));
        genre.setTmdbId(genres.getId());
        return genre;

    }

    public static Genre from(TmdbTvDetailVo.Genres genres) {
        Genre genre = new Genre();
        genre.setScraperType(MovieScraperTypeEnum.TMDB.getType());
        genre.setGenre(StringUtils.trim(genres.getName()));
        genre.setTmdbId(genres.getId());
        return genre;
    }

    public static Genre from(String name) {
        Genre genre = new Genre();
        genre.setGenre(StringUtils.trim(name));
        return genre;

    }

    @Override
    public String getItemLabel() {
        return genre;
    }

    @Override
    public Integer getItemId() {
        return id;
    }



}
