package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.MovieTag;
import com.qihong.model.entity.Tag;
import com.qihong.model.enums.MovieScraperTypeEnum;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IMovieTagService extends IService<MovieTag> {

    List<MovieTag> selectAllByMovieId(int movieId);

    void clear(Integer movieId);

    void bind(Integer movieId, List<Tag> tagList, MovieScraperTypeEnum scraperTypeEnum);

    void removeByMovieIdAndInTagIdList(Integer id, List<Integer> collect);

    void removeByMovieIdsAndInTagIdList(List<Integer> movieIds, List<Integer> collect);

    @Transactional
    void bind(Integer movieId, List<Tag> tagList, MovieScraperTypeEnum scraperTypeEnum, Boolean needClear);

    long countByMovieIdAndTagId(Integer movieId, Integer tagId);

    List<MovieTag> selectByInTagId(List<Integer> tagList);

    List<MovieTag> bindWithTagId(Integer movieId, List<Integer> needAddList, MovieScraperTypeEnum scraperTypeEnum, Boolean needClear, Boolean needSave);
    void bindWithTagId(Integer movieId, List<Integer> needAddList, MovieScraperTypeEnum scraperTypeEnum, Boolean needClear);
}
