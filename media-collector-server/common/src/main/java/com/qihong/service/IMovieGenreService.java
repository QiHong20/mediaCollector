package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.Genre;
import com.qihong.model.entity.MovieGenre;
import com.qihong.model.enums.MovieScraperTypeEnum;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IMovieGenreService extends IService<MovieGenre> {

    List<MovieGenre> selectAllByMovieId(int movieId);

    void clear(Integer movieId);

    void bind(Integer id, List<Genre> genreList, MovieScraperTypeEnum scraperTypeEnum);

    void removeByMovieIdAndInGenreIdList(Integer movieId, List<Integer> genreIdList);

    void removeByMovieIdsAndInGenreIdList(List<Integer> movieId, List<Integer> genreIdList);

    @Transactional
    void bindWithGenreId(Integer movieId, List<Integer> genreList, MovieScraperTypeEnum sourceTypeEnum, Boolean needClear);

    List<MovieGenre> bindWithGenreId(Integer movieId, List<Integer> genreList, MovieScraperTypeEnum sourceTypeEnum, Boolean needClear, Boolean needSave);

    @Transactional
    void bind(Integer movieId, List<Genre> genreList, MovieScraperTypeEnum scraperTypeEnum, Boolean needClear);

    long countByMovieIdAndGenreId(Integer movieId, Integer genreId);
}
