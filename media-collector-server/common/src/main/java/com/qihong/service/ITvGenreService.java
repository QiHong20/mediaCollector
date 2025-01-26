package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.Genre;
import com.qihong.model.entity.TvGenre;
import com.qihong.model.enums.TvScraperTypeEnum;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 *
 */
public interface ITvGenreService extends IService<TvGenre> {

    List<TvGenre> selectAllByTvId(int tvId);

    @Transactional
    void clear(Integer tvId);

    @Transactional
    void removeByTvIdAndInGenreIdList(Integer tvId, List<Integer> genreIdList);

    @Transactional
    List<TvGenre> bindWithGenreId(Integer tvId, List<Integer> genreList, TvScraperTypeEnum sourceTypeEnum, Boolean needClear, Boolean needSave);

    List<TvGenre> bindWithGenreId(Integer tvId, List<Integer> genreList, TvScraperTypeEnum sourceTypeEnum, Boolean needClear);

    @Transactional
    void bind(Integer tvId, List<Genre> genreList, TvScraperTypeEnum sourceTypeEnum, Boolean needClear);

    void bind(Integer id, List<Genre> genreList, TvScraperTypeEnum scraperTypeEnum);

    long countByTvIdAndGenreId(Integer tvId, Integer genreId);

    void removeByTvIdsAndInGenreIdList(List<Integer> tvIds, List<Integer> needDeleteList);
}
