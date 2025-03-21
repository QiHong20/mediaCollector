package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.Genre;
import com.qihong.model.entity.MovieGenre;
import com.qihong.model.enums.BindTypeEnum;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.mapper.MovieGenreMapper;
import com.qihong.service.IMovieGenreService;
import com.qihong.service.IMovieService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author qihong
 */
@Service
public class MovieGenreServiceImpl extends ServiceImpl<MovieGenreMapper, MovieGenre> implements IMovieGenreService {

    @Autowired
    private IMovieGenreService movieGenreService;

    @Autowired
    private IMovieService movieService;

    @Override
    public boolean saveBatch(Collection<MovieGenre> entityList) {
        this.getBaseMapper().insertBatchSomeColumn(entityList);
        return true;
    }

    @Override
    public List<MovieGenre> selectAllByMovieId(int movieId) {

        QueryWrapper<MovieGenre> wrapper = new QueryWrapper<>();
        wrapper.eq("`movie_genre`.movie_id", movieId);
        return this.getBaseMapper().selectAllList(wrapper);
    }

    @Override
    @Transactional
    public void clear(Integer movieId) {
        movieGenreService.remove(new QueryWrapper<MovieGenre>().eq("movie_id", movieId).ne("type", BindTypeEnum.CUSTOMER.getType()));
    }


    @Override
    @Transactional
    public void removeByMovieIdAndInGenreIdList(Integer movieId, List<Integer> genreIdList) {
        if (CollectionUtils.isEmpty(genreIdList)) {
            return;
        }
        movieGenreService.remove(new QueryWrapper<MovieGenre>().eq("movie_id", movieId).in("genre_id", genreIdList));

    }

    @Override
    @Transactional
    public void removeByMovieIdsAndInGenreIdList(List<Integer> movieIds, List<Integer> genreIdList) {
        if (CollectionUtils.isEmpty(genreIdList)) {
            return;
        }
        movieGenreService.remove(new QueryWrapper<MovieGenre>().in("movie_id", movieIds).in("genre_id", genreIdList));

    }

    @Override
    @Transactional
    public void bindWithGenreId(Integer movieId, List<Integer> genreList, MovieScraperTypeEnum sourceTypeEnum, Boolean needClear) {
        movieGenreService.bindWithGenreId(movieId, genreList, sourceTypeEnum, needClear, true);
    }

    @Override
    @Transactional
    public List<MovieGenre> bindWithGenreId(Integer movieId, List<Integer> genreList, MovieScraperTypeEnum sourceTypeEnum, Boolean needClear, Boolean needSave) {
        boolean needReAnalyse = false;
        if (needClear) {
            movieGenreService.clear(movieId);
            needReAnalyse = true;
        }
        List<MovieGenre> saveList = new ArrayList<>();
        //保存genre信息
        for (Integer genreId : genreList) {
            if (movieGenreService.countByMovieIdAndGenreId(movieId, genreId) > 0) {
                continue;
            }
            needReAnalyse = true;
            MovieGenre movieGenre = new MovieGenre();
            movieGenre.setMovieId(movieId);
            movieGenre.setGenreId(genreId);
            if (sourceTypeEnum != null) {
                movieGenre.setType(BindTypeEnum.SYSTEM.getType());
                movieGenre.setSourceType(sourceTypeEnum.getType());
            } else {
                movieGenre.setType(BindTypeEnum.CUSTOMER.getType());
            }
            saveList.add(movieGenre);
            if (needSave) {
                movieGenreService.save(movieGenre);

            }
        }

        if (needReAnalyse) {
            movieService.markNeedAnalysisSimilarity(movieId);
        }
        movieService.clearCache(movieId);
        return saveList;
    }

    @Override
    @Transactional
    public void bind(Integer movieId, List<Genre> genreList, MovieScraperTypeEnum sourceTypeEnum, Boolean needClear) {
        bindWithGenreId(movieId, genreList.stream().map(Genre::getId).collect(Collectors.toList()), sourceTypeEnum, needClear);
    }

    @Override
    public void bind(Integer id, List<Genre> genreList, MovieScraperTypeEnum scraperTypeEnum) {
        movieGenreService.bind(id, genreList, scraperTypeEnum, true);
    }

    @Override
    public long countByMovieIdAndGenreId(Integer movieId, Integer genreId) {
        return movieGenreService.count(new QueryWrapper<MovieGenre>().eq("movie_id", movieId).eq("genre_id", genreId));
    }
}
