package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.Tag;
import com.qihong.model.entity.TvTag;
import com.qihong.model.enums.TvScraperTypeEnum;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 *
 */
public interface ITvTagService extends IService<TvTag> {

    List<TvTag> selectAllByTvId(int tvId);

    @Transactional
    void clear(Integer tvId);

    @Transactional
    void removeByTvIdAndInTagIdList(Integer tvId, List<Integer> collect);

    List<TvTag> bindWithTagId(Integer tvId, List<Integer> tagList, TvScraperTypeEnum sourceTypeEnum, Boolean needClear, Boolean needSave);

    @Transactional
    void bind(Integer tvId, List<Tag> tagList, TvScraperTypeEnum sourceTypeEnum, Boolean needClear);

    void bind(Integer tvId, List<Tag> tagList, TvScraperTypeEnum scraperTypeEnum);

    long countByTvIdAndTagId(Integer tvId, Integer tagId);

    List<TvTag> selectByInTagId(List<Integer> tagList);

    void removeByTvIdsAndInTagIdList(List<Integer> tvIds, List<Integer> needDeleteList);
}
