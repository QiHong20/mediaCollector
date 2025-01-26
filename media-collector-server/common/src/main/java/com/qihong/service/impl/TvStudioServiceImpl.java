package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.Studio;
import com.qihong.model.entity.TvStudio;
import com.qihong.model.enums.BindTypeEnum;
import com.qihong.model.enums.TvScraperTypeEnum;
import com.qihong.model.mapper.TvStudioMapper;
import com.qihong.service.ITvService;
import com.qihong.service.ITvStudioService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 *
 */
@Service
public class TvStudioServiceImpl extends ServiceImpl<TvStudioMapper, TvStudio>
        implements ITvStudioService {
    @Autowired
    private ITvStudioService tvStudioService;

    @Autowired
    private ITvService tvService;

    @Override
    public List<TvStudio> selectAllByTvId(int tvId) {
//        return this.list(new QueryWrapper<TvStudio>().eq("tv_id", tvId));

        QueryWrapper<TvStudio> wrapper = new QueryWrapper<>();
        wrapper.eq("`tv_studio`.tv_id", tvId);
        return this.getBaseMapper().selectAllList(wrapper);
    }

    @Override
    public void clear(Integer tvId) {
        tvStudioService.remove(new QueryWrapper<TvStudio>().eq("tv_id", tvId));
    }

    @Override
    @Transactional
    public void bind(Integer tvId, List<Studio> studioList, Boolean needClear) {
        if (needClear) {
            tvStudioService.clear(tvId);
        }

        for (Studio studio : studioList) {
            if (tvStudioService.countByTvIdAndStudioId(tvId, studio.getId()) > 0) {
                continue;
            }
            TvStudio tvStudio = new TvStudio();
            tvStudio.setStudio(studio.getStudio());
            tvStudio.setTvId(tvId);
            tvStudio.setStudioId(studio.getId());
            tvStudioService.save(tvStudio);
        }
    }

    @Override
    @Transactional
    public void removeByTvIdAndInStudioIdList(Integer tvId, List<Integer> studioIdList) {
        if (CollectionUtils.isEmpty(studioIdList)) {
            return;
        }
        tvStudioService.remove(new QueryWrapper<TvStudio>().eq("tv_id", tvId).in("studio_id", studioIdList));

    }

    @Override
    @Transactional
    public List<TvStudio> bindWithStudioId(Integer tvId, List<Integer> studioList, TvScraperTypeEnum sourceTypeEnum, Boolean needClear, Boolean needSave) {
        boolean needReAnalyse = false;
        List<TvStudio> saveList = new ArrayList<>();

        if (needClear) {
            tvStudioService.clear(tvId);
            needReAnalyse = true;
        }

        //保存genre信息
        for (Integer studioId : studioList) {
            if (tvStudioService.countByTvIdAndStudioId(tvId, studioId) > 0) {
                continue;
            }
            needReAnalyse = true;
            TvStudio tvStudio = new TvStudio();
            tvStudio.setTvId(tvId);
            tvStudio.setStudioId(studioId);
            if (sourceTypeEnum != null) {
                tvStudio.setType(BindTypeEnum.SYSTEM.getType());
                tvStudio.setSourceType(sourceTypeEnum.getType());
            } else {
                tvStudio.setType(BindTypeEnum.CUSTOMER.getType());
            }
            saveList.add(tvStudio);
            if (needSave) {
                tvStudioService.save(tvStudio);
            }
        }

        if (needReAnalyse) {
         tvService.markNeedAnalysisSimilarity(tvId);
        }
        return saveList;
    }

    @Override
    public void bind(Integer tvId, List<Studio> studioList) {
        tvStudioService.bind(tvId, studioList, true);
    }

    @Override
    public long countByTvIdAndStudioId(Integer tvId, Integer studioId) {
        return tvStudioService.count(new QueryWrapper<TvStudio>().eq("tv_id", tvId).eq("studio_id", studioId));
    }

    @Override
    public void removeByTvIdsAndInStudioIdList(List<Integer> tvIds, List<Integer> studioIdList) {
        if (CollectionUtils.isEmpty(studioIdList)) {
            return;
        }
        tvStudioService.remove(new QueryWrapper<TvStudio>().in("tv_id", tvIds).in("studio_id", studioIdList));
    }
}




