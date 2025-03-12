package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.Actor;
import com.qihong.model.entity.TvActor;
import com.qihong.model.vo.TvActorVO;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 *
 */
public interface ITvActorService extends IService<TvActor> {


    List<TvActor> selectAllList(TvActorVO tvActorVO);

    List<TvActor> selectAllByTvId(Integer tvId);

    List<TvActor> selectAllByTvSeasonId(Integer tvSeasonId);

    List<TvActor> selectAllActorByTvSeasonId(Integer tvSeasonId);

    List<TvActor> selectAllActorByTvId(Integer tvSeasonId);

    List<TvActor> selectAllByTvEpisodeId(Integer tvEpisodeId);

    TvActor getPrimaryActorByTvId(Integer tvId);

    void clearByTvId(Integer tvId);

    @Transactional
    void bind(Integer tvId, List<Actor> actorList, Boolean needClear);

    void bind(Integer tvId, List<Actor> actorList);

    @Transactional
    void bind(Integer tvId, Integer tvSeasonId, List<Actor> actorList, Boolean needClear);

    void bind(Integer tvId, Integer tvSeasonId, List<Actor> actorList);

    @Transactional
    void bind(Integer tvId, Integer tvSeasonId, Integer tvEpisodeId, List<Actor> actorList, Boolean needClear);

    void bind(Integer tvId, Integer tvSeasonId, Integer tvEpisodeId, List<Actor> actorList);

    long countByTvIdAndActorId(Integer tvId, Integer actorId);

    void clearAllByTvId(Integer tvId);

    void clearByTvEpisodeId(Integer tvEpisodeId);

    void clearByTvSeasonId(Integer tvSeasonId);
}
