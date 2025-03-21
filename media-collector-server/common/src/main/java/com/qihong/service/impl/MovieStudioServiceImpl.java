package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.MovieStudio;
import com.qihong.model.entity.Studio;
import com.qihong.model.enums.BindTypeEnum;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.mapper.MovieStudioMapper;
import com.qihong.service.IMovieService;
import com.qihong.service.IMovieStudioService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @author qihong
 */
@Service
public class MovieStudioServiceImpl extends ServiceImpl<MovieStudioMapper, MovieStudio> implements IMovieStudioService {

    @Autowired
    private IMovieStudioService movieStudioService;

    @Autowired
    private IMovieService movieService;

    @Override
    public List<MovieStudio> selectAllByMovieId(int movieId) {
//        return this.list(new QueryWrapper<MovieStudio>().eq("movie_id", movieId));

        QueryWrapper<MovieStudio> wrapper = new QueryWrapper<>();
        wrapper.eq("`movie_studio`.movie_id", movieId);
        return this.getBaseMapper().selectAllList(wrapper);
    }

    @Override
    public void clear(Integer movieId) {
        movieStudioService.remove(new QueryWrapper<MovieStudio>().eq("movie_id", movieId));
    }

    @Override
    @Transactional
    public void bind(Integer movieId, List<Studio> studioList, Boolean needClear) {
        if (needClear) {
            movieStudioService.clear(movieId);
        }

        for (Studio studio : studioList) {
            if (movieStudioService.countByMovieIdAndStudioId(movieId, studio.getId()) > 0) {
                continue;
            }
            MovieStudio movieStudio = new MovieStudio();
            movieStudio.setStudio(studio.getStudio());
            movieStudio.setMovieId(movieId);
            movieStudio.setStudioId(studio.getId());
            movieStudioService.save(movieStudio);
        }
        movieService.clearCache(movieId);
    }

    @Override
    public boolean saveBatch(Collection<MovieStudio> entityList) {
        this.getBaseMapper().insertBatchSomeColumn(entityList);
        return true;
    }

    @Override
    @Transactional
    public void removeByMovieIdAndInStudioIdList(Integer movieId, List<Integer> studioIdList) {
        if (CollectionUtils.isEmpty(studioIdList)) {
            return;
        }
        movieStudioService.remove(new QueryWrapper<MovieStudio>().eq("movie_id", movieId).in("studio_id", studioIdList));

    }

    @Override
    @Transactional
    public void removeByMovieIdsAndInStudioIdList(List<Integer> movieId, List<Integer> studioIdList) {
        if (CollectionUtils.isEmpty(studioIdList)) {
            return;
        }
        movieStudioService.remove(new QueryWrapper<MovieStudio>().in("movie_id", movieId).in("studio_id", studioIdList));

    }
    @Override
    @Transactional
    public void bindWithStudioId(Integer movieId, List<Integer> studioList, MovieScraperTypeEnum sourceTypeEnum, Boolean needClear) {
        movieStudioService.bindWithStudioId(movieId, studioList, sourceTypeEnum, needClear, true);
    }

    @Override
    @Transactional
    public List<MovieStudio> bindWithStudioId(Integer movieId, List<Integer> studioList, MovieScraperTypeEnum sourceTypeEnum, Boolean needClear, Boolean needSave) {
        boolean needReAnalyse = false;
        if (needClear) {
            movieStudioService.clear(movieId);
            needReAnalyse = true;
        }
        List<MovieStudio> saveList = new ArrayList<>();

        //保存genre信息
        for (Integer studioId : studioList) {
            if (movieStudioService.countByMovieIdAndStudioId(movieId, studioId) > 0) {
                continue;
            }
            needReAnalyse = true;
            MovieStudio movieStudio = new MovieStudio();
            movieStudio.setMovieId(movieId);
            movieStudio.setStudioId(studioId);
            if (sourceTypeEnum != null) {
                movieStudio.setType(BindTypeEnum.SYSTEM.getType());
                movieStudio.setSourceType(sourceTypeEnum.getType());
            } else {
                movieStudio.setType(BindTypeEnum.CUSTOMER.getType());
            }
            saveList.add(movieStudio);
            if (needSave) {
                movieStudioService.save(movieStudio);

            }
        }

        if (needReAnalyse) {
            movieService.markNeedAnalysisSimilarity(movieId);
        }
        return saveList;
    }

    @Override
    public void bind(Integer movieId, List<Studio> studioList) {
        movieStudioService.bind(movieId, studioList, true);
    }

    @Override
    public long countByMovieIdAndStudioId(Integer movieId, Integer studioId) {
        return movieStudioService.count(new QueryWrapper<MovieStudio>().eq("movie_id", movieId).eq("studio_id", studioId));
    }
}
