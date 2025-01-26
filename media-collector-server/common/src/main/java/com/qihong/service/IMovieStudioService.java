package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.MovieStudio;
import com.qihong.model.entity.Studio;
import com.qihong.model.enums.MovieScraperTypeEnum;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IMovieStudioService extends IService<MovieStudio> {

    List<MovieStudio> selectAllByMovieId(int movieId);

    void clear(Integer movieId);

    @Transactional
    void removeByMovieIdAndInStudioIdList(Integer movieId, List<Integer> studioIdList);

    void removeByMovieIdsAndInStudioIdList(List<Integer> movieIds, List<Integer> studioIdList);

    @Transactional
    void bindWithStudioId(Integer movieId, List<Integer> studioList, MovieScraperTypeEnum sourceTypeEnum, Boolean needClear);

    List<MovieStudio> bindWithStudioId(Integer movieId, List<Integer> studioList, MovieScraperTypeEnum sourceTypeEnum, Boolean needClear, Boolean needSave);

    void bind(Integer movieId, List<Studio> studioList);

    @Transactional
    void bind(Integer movieId, List<Studio> studioList, Boolean needClear);

    long countByMovieIdAndStudioId(Integer movieId, Integer studioId);

}
