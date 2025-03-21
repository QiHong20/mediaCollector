package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.MovieTag;
import com.qihong.model.entity.Tag;
import com.qihong.model.enums.BindTypeEnum;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.mapper.MovieTagMapper;
import com.qihong.service.IMovieService;
import com.qihong.service.IMovieTagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author qihong
 */
@Service
public class MovieTagServiceImpl extends ServiceImpl<MovieTagMapper, MovieTag> implements IMovieTagService {

    @Autowired
    private IMovieTagService movieTagService;


    @Autowired
    private IMovieService movieService;

    @Override
    public boolean saveBatch(Collection<MovieTag> entityList) {
        this.getBaseMapper().insertBatchSomeColumn(entityList);
        return true;
    }

    @Override
    public List<MovieTag> selectAllByMovieId(int movieId) {
        QueryWrapper<MovieTag> wrapper = new QueryWrapper<>();
        wrapper.eq("`movie_tag`.movie_id", movieId);
        return this.getBaseMapper().selectAllList(wrapper);

    }

    @Override
    @Transactional
    public void clear(Integer movieId) {
        movieTagService.remove(new QueryWrapper<MovieTag>().eq("movie_id", movieId).ne("type", BindTypeEnum.CUSTOMER.getType()));
    }

    @Override
    @Transactional
    public void removeByMovieIdAndInTagIdList(Integer movieId, List<Integer> collect) {
        if (CollectionUtils.isEmpty(collect)) {
            return;
        }
        movieTagService.remove(new QueryWrapper<MovieTag>().eq("movie_id", movieId).in("tag_id", collect));
    }

    @Override
    @Transactional
    public void removeByMovieIdsAndInTagIdList(List<Integer> movieIds, List<Integer> collect) {
        if (CollectionUtils.isEmpty(collect)) {
            return;
        }
        movieTagService.remove(new QueryWrapper<MovieTag>().in("movie_id", movieIds).in("tag_id", collect));
    }

    @Override
    @Transactional
    public void bindWithTagId(Integer movieId, List<Integer> needAddList, MovieScraperTypeEnum scraperTypeEnum, Boolean needClear) {
        movieTagService.bindWithTagId(movieId, needAddList, scraperTypeEnum, needClear, true);
    }

    @Override
    @Transactional
    public List<MovieTag> bindWithTagId(Integer movieId, List<Integer> tagList, MovieScraperTypeEnum sourceTypeEnum, Boolean needClear, Boolean needSave) {
        boolean needReAnalyse = false;
        if (needClear) {
            needReAnalyse = true;
            movieTagService.clear(movieId);
        }
        List<MovieTag> saveList = new ArrayList<>();
        for (Integer tagId : tagList) {

            if (movieTagService.countByMovieIdAndTagId(movieId, tagId) > 0) {
                continue;
            }
            needReAnalyse = true;
            MovieTag movieTag = new MovieTag();
            movieTag.setMovieId(movieId);
            movieTag.setTagId(tagId);
            if (sourceTypeEnum != null) {
                movieTag.setType(BindTypeEnum.SYSTEM.getType());
                movieTag.setSourceType(sourceTypeEnum.getType());
            } else {
                movieTag.setType(BindTypeEnum.CUSTOMER.getType());
            }
            saveList.add(movieTag);
            if (needSave) {
                movieTagService.save(movieTag);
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
    public void bind(Integer movieId, List<Tag> tagList, MovieScraperTypeEnum sourceTypeEnum, Boolean needClear) {
        bindWithTagId(movieId, tagList.stream().map(Tag::getId).collect(Collectors.toList()), sourceTypeEnum, needClear);
    }

    @Override
    public void bind(Integer movieId, List<Tag> tagList, MovieScraperTypeEnum scraperTypeEnum) {
        movieTagService.bind(movieId, tagList, scraperTypeEnum, true);
    }

    @Override
    public long countByMovieIdAndTagId(Integer movieId, Integer tagId) {
        return movieTagService.count(new QueryWrapper<MovieTag>().eq("movie_id", movieId).eq("tag_id", tagId));
    }

    @Override
    public List<MovieTag> selectByInTagId(List<Integer> tagList) {
        return movieTagService.list(new QueryWrapper<MovieTag>().in("tag_id", tagList));

    }
}
