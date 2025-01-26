package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.Tag;
import com.qihong.model.entity.TvTag;
import com.qihong.model.enums.BindTypeEnum;
import com.qihong.model.enums.TvScraperTypeEnum;
import com.qihong.model.mapper.TvTagMapper;
import com.qihong.service.ITvService;
import com.qihong.service.ITvTagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 */
@Service
public class TvTagServiceImpl extends ServiceImpl<TvTagMapper, TvTag>
        implements ITvTagService {
    @Autowired
    private ITvTagService tvTagService;


    @Autowired
    private ITvService tvService;

    @Override
    public List<TvTag> selectAllByTvId(int tvId) {
        QueryWrapper<TvTag> wrapper = new QueryWrapper<>();
        wrapper.eq("`tv_tag`.tv_id", tvId);
        return this.getBaseMapper().selectAllList(wrapper);

    }

    @Override
    @Transactional
    public void clear(Integer tvId) {
        tvTagService.remove(new QueryWrapper<TvTag>().eq("tv_id", tvId).ne("type", BindTypeEnum.CUSTOMER.getType()));
    }

    @Override
    @Transactional
    public void removeByTvIdAndInTagIdList(Integer tvId, List<Integer> collect) {
        if (CollectionUtils.isEmpty(collect)) {
            return;
        }
        tvTagService.remove(new QueryWrapper<TvTag>().eq("tv_id", tvId).in("tag_id", collect));
    }

    @Override
    @Transactional
    public List<TvTag> bindWithTagId(Integer tvId, List<Integer> tagList, TvScraperTypeEnum sourceTypeEnum, Boolean needClear, Boolean needSave) {
        boolean needReAnalyse = false;
        if (needClear) {
            needReAnalyse = true;
            tvTagService.clear(tvId);
        }
        List<TvTag> saveList = new ArrayList<>();
        for (Integer tagId : tagList) {

            if (tvTagService.countByTvIdAndTagId(tvId, tagId) > 0) {
                continue;
            }
            needReAnalyse = true;
            TvTag tvTag = new TvTag();
            tvTag.setTvId(tvId);
            tvTag.setTagId(tagId);
            if (sourceTypeEnum != null) {
                tvTag.setType(BindTypeEnum.SYSTEM.getType());
                tvTag.setSourceType(sourceTypeEnum.getType());
            } else {
                tvTag.setType(BindTypeEnum.CUSTOMER.getType());
            }
            saveList.add(tvTag);
            if (needSave) {
                tvTagService.save(tvTag);
            }
        }
        if (needReAnalyse) {
            tvService.markNeedAnalysisSimilarity(tvId);
        }
        return saveList;
    }

    @Override
    @Transactional
    public void bind(Integer tvId, List<Tag> tagList, TvScraperTypeEnum sourceTypeEnum, Boolean needClear) {
        bindWithTagId(tvId, tagList.stream().map(Tag::getId).collect(Collectors.toList()), sourceTypeEnum, needClear, true);
    }

    @Override
    public void bind(Integer tvId, List<Tag> tagList, TvScraperTypeEnum scraperTypeEnum) {
        tvTagService.bind(tvId, tagList, scraperTypeEnum, true);
    }

    @Override
    public long countByTvIdAndTagId(Integer tvId, Integer tagId) {
        return tvTagService.count(new QueryWrapper<TvTag>().eq("tv_id", tvId).eq("tag_id", tagId));
    }

    @Override
    public List<TvTag> selectByInTagId(List<Integer> tagList) {
        return tvTagService.list(new QueryWrapper<TvTag>().in("tag_id", tagList));

    }

    @Override
    public void removeByTvIdsAndInTagIdList(List<Integer> tvIds, List<Integer> collect) {
        if (CollectionUtils.isEmpty(collect)) {
            return;
        }
        tvTagService.remove(new QueryWrapper<TvTag>().in("tv_id", tvIds).in("tag_id", collect));
    }
}




