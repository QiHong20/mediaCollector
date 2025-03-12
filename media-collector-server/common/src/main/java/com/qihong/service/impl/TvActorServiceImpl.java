package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.Actor;
import com.qihong.model.entity.Tv;
import com.qihong.model.entity.TvActor;
import com.qihong.model.mapper.TvActorMapper;
import com.qihong.model.vo.TvActorVO;
import com.qihong.service.ITvActorService;
import com.qihong.service.ITvService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 *
 */
@Service
public class TvActorServiceImpl extends ServiceImpl<TvActorMapper, TvActor>
        implements ITvActorService {

    @Autowired
    private ITvActorService tvActorService;

    @Autowired
    private ITvService tvService;

    @Override
    public List<TvActor> selectAllList(TvActorVO tvActorVO) {

        QueryWrapper<TvActor> wrapper = new QueryWrapper<>();
        wrapper.eq(tvActorVO.getTvId() != null, "`tv_actor`.tv_id", tvActorVO.getTvId());
        wrapper.eq(tvActorVO.getTvEpisodeId() != null, "`tv_actor`.tv_episode_id", tvActorVO.getTvEpisodeId());
        wrapper.eq(tvActorVO.getTvSeasonId() != null, "`tv_actor`.tv_season_id", tvActorVO.getTvSeasonId());
        wrapper.eq(tvActorVO.getActorId() != null, "`tv_actor`.actor_id", tvActorVO.getActorId());
        wrapper.eq(StringUtils.isNotEmpty(tvActorVO.getRole()), "`tv_actor`.role", tvActorVO.getRole());
        wrapper.eq(StringUtils.isNotEmpty(tvActorVO.getName()), "`actor`.name", tvActorVO.getName());
        return this.getBaseMapper().selectAllList(wrapper);

    }


    @Override
    public List<TvActor> selectAllByTvId(Integer tvId) {
        QueryWrapper<TvActor> wrapper = new QueryWrapper<>();
        wrapper.eq("`tv_actor`.tv_id", tvId);
        wrapper.isNull("`tv_actor`.tv_season_id");
        wrapper.isNull("`tv_actor`.tv_episode_id");
        return this.getBaseMapper().selectAllList(wrapper);
    }

    @Override
    public boolean saveBatch(Collection<TvActor> entityList) {
        this.getBaseMapper().insertBatchSomeColumn(entityList);
        return true;
    }

    @Override
    public List<TvActor> selectAllByTvSeasonId(Integer tvSeasonId) {
        QueryWrapper<TvActor> wrapper = new QueryWrapper<>();
        wrapper.eq("`tv_actor`.tv_season_id", tvSeasonId);
        wrapper.isNull("`tv_actor`.tv_episode_id");
        return this.getBaseMapper().selectAllList(wrapper);
    }

    @Override
    public List<TvActor> selectAllActorByTvSeasonId(Integer tvSeasonId) {
        QueryWrapper<TvActor> wrapper = new QueryWrapper<>();
        wrapper.eq("`tv_actor`.tv_season_id", tvSeasonId);
        return this.getBaseMapper().selectAllList(wrapper);
    }

    @Override
    public List<TvActor> selectAllActorByTvId(Integer tvSeasonId) {
        QueryWrapper<TvActor> wrapper = new QueryWrapper<>();
        wrapper.eq("`tv_actor`.tv_id", tvSeasonId);
        return this.getBaseMapper().selectAllList(wrapper);
    }


    @Override
    public List<TvActor> selectAllByTvEpisodeId(Integer tvEpisodeId) {
        QueryWrapper<TvActor> wrapper = new QueryWrapper<>();
        wrapper.eq("`tv_actor`.tv_episode_id", tvEpisodeId);
        return this.getBaseMapper().selectAllList(wrapper);
    }

    @Override
    public TvActor getPrimaryActorByTvId(Integer tvId) {
        QueryWrapper<TvActor> wrapper = new QueryWrapper<>();
        wrapper.eq("`tv_actor`.tv_id", tvId);
        wrapper.last("limit 1 ");
        List<TvActor> tvActors = this.getBaseMapper().selectAllList(wrapper);

        if (CollectionUtils.isEmpty(tvActors)) {
            return null;
        } else {
            return tvActors.get(0);
        }
    }

    /**
     * 只清除电视剧所属
     *
     * @param tvId 电视剧id
     */
    @Override
    public void clearByTvId(Integer tvId) {
        tvActorService.remove(new QueryWrapper<TvActor>()
                .isNull("tv_season_id")
                .isNull("tv_episode_id")
                .eq("tv_id", tvId));
    }

    /**
     * 清除全部
     *
     * @param tvId 电视剧id
     */
    @Override
    public void clearAllByTvId(Integer tvId) {
        tvActorService.remove(new QueryWrapper<TvActor>()
                .eq("tv_id", tvId));
    }

    @Override
    public void clearByTvEpisodeId(Integer tvEpisodeId) {
        tvActorService.remove(new QueryWrapper<TvActor>().eq("tv_episode_id", tvEpisodeId));
    }

    @Override
    public void clearByTvSeasonId(Integer tvSeasonId) {
        tvActorService.remove(new QueryWrapper<TvActor>()
                .isNull("tv_episode_id")
                .eq("tv_season_id", tvSeasonId));
    }

    @Override
    @Transactional
    public void bind(Integer tvId, List<Actor> actorList, Boolean needClear) {

        if (needClear) {
            tvActorService.clearByTvId(tvId);
        }
        Tv tv = tvService.getById(tvId);
        List<TvActor> batchList = new ArrayList<>();
        int index = 0;
        for (Actor actor : actorList) {
//            if (tvActorService.countByTvIdAndActorId(tvId, actor.getId()) > 0) {
//                continue;
//            }
            TvActor tvActor = new TvActor();
            tvActor.setTvId(tvId);
            tvActor.setLibraryId(tv.getLibraryId());
            tvActor.setRole(actor.getRole());
            tvActor.setSort(index++);
            tvActor.setActorId(actor.getId());
            batchList.add(tvActor);
        }
        if (CollectionUtils.isNotEmpty(batchList)) {
            tvActorService.saveBatch(batchList);
        }

    }

    @Override
    public void bind(Integer tvId, List<Actor> actorList) {
        tvActorService.bind(tvId, actorList, true);
    }

    @Override
    @Transactional
    public void bind(Integer tvId, Integer tvSeasonId, List<Actor> actorList, Boolean needClear) {

        if (needClear) {
            tvActorService.clearByTvSeasonId(tvSeasonId);
        }
        Tv tv = tvService.getById(tvId);

        List<TvActor> batchList = new ArrayList<>();
        int index = 0;
        for (Actor actor : actorList) {
//            if (tvActorService.countByTvIdAndActorId(tvId, actor.getId()) > 0) {
//                continue;
//            }
            TvActor tvActor = new TvActor();
            tvActor.setTvId(tvId);
            tvActor.setTvSeasonId(tvSeasonId);
            tvActor.setLibraryId(tv.getLibraryId());
            tvActor.setRole(actor.getRole());
            tvActor.setSort(index++);

            tvActor.setActorId(actor.getId());
            batchList.add(tvActor);
        }
        if (CollectionUtils.isNotEmpty(batchList)) {
            tvActorService.saveBatch(batchList);
        }

    }

    @Override
    public void bind(Integer tvId, Integer tvSeasonId, List<Actor> actorList) {
        tvActorService.bind(tvId, tvSeasonId, actorList, true);
    }


    @Override
    @Transactional
    public void bind(Integer tvId, Integer tvSeasonId, Integer tvEpisodeId, List<Actor> actorList, Boolean needClear) {

        if (needClear) {
            tvActorService.clearByTvEpisodeId(tvEpisodeId);
        }
        Tv tv = tvService.getById(tvId);

        List<TvActor> batchList = new ArrayList<>();
        int index = 0;
        for (Actor actor : actorList) {
//            if (tvActorService.countByTvIdAndActorId(tvId, actor.getId()) > 0) {
//                continue;
//            }
            TvActor tvActor = new TvActor();
            tvActor.setTvId(tvId);
            tvActor.setTvSeasonId(tvSeasonId);
            tvActor.setTvEpisodeId(tvEpisodeId);
            tvActor.setLibraryId(tv.getLibraryId());
            tvActor.setSort(index++);
            tvActor.setRole(actor.getRole());
            tvActor.setActorId(actor.getId());
            batchList.add(tvActor);
        }
        if (CollectionUtils.isNotEmpty(batchList)) {
            tvActorService.saveBatch(batchList);
        }


    }

    @Override
    public void bind(Integer tvId, Integer tvSeasonId, Integer tvEpisodeId, List<Actor> actorList) {
        tvActorService.bind(tvId, tvSeasonId, tvEpisodeId, actorList, true);
    }


    @Override
    public long countByTvIdAndActorId(Integer tvId, Integer actorId) {
        return tvActorService.count(new QueryWrapper<TvActor>().eq("tv_id", tvId).eq("actor_id", actorId));
    }


}




