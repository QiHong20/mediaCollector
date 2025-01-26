package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.Studio;
import com.qihong.model.entity.TvStudio;
import com.qihong.model.enums.TvScraperTypeEnum;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 *
 */
public interface ITvStudioService extends IService<TvStudio> {

    List<TvStudio> selectAllByTvId(int tvId);

    void clear(Integer tvId);

    @Transactional
    void bind(Integer tvId, List<Studio> studioList, Boolean needClear);

    @Transactional
    void removeByTvIdAndInStudioIdList(Integer tvId, List<Integer> studioIdList);

    @Transactional
    List<TvStudio> bindWithStudioId(Integer tvId, List<Integer> studioList, TvScraperTypeEnum sourceTypeEnum, Boolean needClear, Boolean needSave);

    void bind(Integer tvId, List<Studio> studioList);

    long countByTvIdAndStudioId(Integer tvId, Integer studioId);

    void removeByTvIdsAndInStudioIdList(List<Integer> tvIds, List<Integer> needDeleteList);
}
