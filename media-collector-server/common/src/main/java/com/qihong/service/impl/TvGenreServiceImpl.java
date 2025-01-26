package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.Genre;
import com.qihong.model.entity.TvGenre;
import com.qihong.model.enums.BindTypeEnum;
import com.qihong.model.enums.TvScraperTypeEnum;
import com.qihong.model.mapper.TvGenreMapper;
import com.qihong.service.ITvGenreService;
import com.qihong.service.ITvService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 */
@Service
public class TvGenreServiceImpl extends ServiceImpl<TvGenreMapper, TvGenre>
        implements ITvGenreService {
    @Autowired
    private ITvGenreService tvGenreService;

    @Autowired
    private ITvService tvService;

    @Override
    public List<TvGenre> selectAllByTvId(int tvId) {

        QueryWrapper<TvGenre> wrapper = new QueryWrapper<>();
        wrapper.eq("`tv_genre`.tv_id", tvId);
        return this.getBaseMapper().selectAllList(wrapper);
    }

    @Override
    @Transactional
    public void clear(Integer tvId) {
        tvGenreService.remove(new QueryWrapper<TvGenre>().eq("tv_id", tvId).ne("type", BindTypeEnum.CUSTOMER.getType()));
    }


    @Override
    @Transactional
    public void removeByTvIdAndInGenreIdList(Integer tvId, List<Integer> genreIdList) {
        if (CollectionUtils.isEmpty(genreIdList)) {
            return;
        }
        tvGenreService.remove(new QueryWrapper<TvGenre>().eq("tv_id", tvId).in("genre_id", genreIdList));

    }

    @Override
    @Transactional
    public List<TvGenre> bindWithGenreId(Integer tvId, List<Integer> genreList, TvScraperTypeEnum sourceTypeEnum, Boolean needClear) {
        return tvGenreService.bindWithGenreId(tvId, genreList, sourceTypeEnum, needClear, true);
    }

    @Override
    @Transactional
    public List<TvGenre> bindWithGenreId(Integer tvId, List<Integer> genreList, TvScraperTypeEnum sourceTypeEnum, Boolean needClear, Boolean needSave) {
        boolean needReAnalyse = false;
        List<TvGenre> saveList = new ArrayList<>();
        if (needClear) {
            tvGenreService.clear(tvId);
            needReAnalyse = true;
        }

        //保存genre信息
        for (Integer genreId : genreList) {
            if (tvGenreService.countByTvIdAndGenreId(tvId, genreId) > 0) {
                continue;
            }
            needReAnalyse = true;
            TvGenre tvGenre = new TvGenre();
            tvGenre.setTvId(tvId);
            tvGenre.setGenreId(genreId);
            if (sourceTypeEnum != null) {
                tvGenre.setType(BindTypeEnum.SYSTEM.getType());
                tvGenre.setSourceType(sourceTypeEnum.getType());
            } else {
                tvGenre.setType(BindTypeEnum.CUSTOMER.getType());
            }
            saveList.add(tvGenre);
            if (needClear) {
                tvGenreService.save(tvGenre);
            }
        }

        if (needReAnalyse) {
            tvService.markNeedAnalysisSimilarity(tvId);
        }
        return saveList;
    }

    @Override
    @Transactional
    public void bind(Integer tvId, List<Genre> genreList, TvScraperTypeEnum sourceTypeEnum, Boolean needClear) {
        bindWithGenreId(tvId, genreList.stream().map(Genre::getId).collect(Collectors.toList()), sourceTypeEnum, needClear, true);
    }

    @Override
    public void bind(Integer id, List<Genre> genreList, TvScraperTypeEnum scraperTypeEnum) {
        tvGenreService.bind(id, genreList, scraperTypeEnum, true);
    }

    @Override
    public long countByTvIdAndGenreId(Integer tvId, Integer genreId) {
        return tvGenreService.count(new QueryWrapper<TvGenre>().eq("tv_id", tvId).eq("genre_id", genreId));
    }

    @Override
    public void removeByTvIdsAndInGenreIdList(List<Integer> tvIds, List<Integer> genreIdList) {
        if (CollectionUtils.isEmpty(genreIdList)) {
            return;
        }
        tvGenreService.remove(new QueryWrapper<TvGenre>().in("tv_id", tvIds).in("genre_id", genreIdList));

    }
}




