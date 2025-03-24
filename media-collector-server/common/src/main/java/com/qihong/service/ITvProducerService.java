package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.Actor;
import com.qihong.model.entity.TvActor;
import com.qihong.model.entity.TvProducer;
import com.qihong.model.enums.TvScraperTypeEnum;
import com.qihong.model.vo.ActorListResponseVO;
import com.qihong.model.vo.TvProducerVO;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 *
 */
public interface ITvProducerService extends IService<TvProducer> {

    List<TvProducer> selectAllByTvId(Integer tvId);

    List<TvProducer> selectAllByTvEpisodeId(Integer tvEpisodeId);

    List<TvProducer> selectAllByTvIdAndRole(Integer tvId, String role);

    List<TvProducer> selectAllByTvSeasonIdAndRole(Integer tvId, String role);

    List<TvProducer> selectAllByTvEpisodeIdAndRole(Integer tvId, String role);

    List<TvProducer> selectAllList(TvProducerVO tvProducerVO);


    void clearByTvId(Integer tvId);

    @Transactional
    void removeByTvIdAndInProducerIdList(Integer tvId, List<Integer> producerIdList);

    @Transactional
    void bindWithProducerId(Integer tvId, List<Integer> producerList, String role, TvScraperTypeEnum sourceTypeEnum, Boolean needClear);

    @Transactional
    void bind(Integer tvId, List<Actor> producerList, Boolean needClear);

    void bind(Integer tvId, List<Actor> producerList);


    @Transactional
    void bind(Integer tvId, Integer tvSeasonId, List<Actor> producerList, Boolean needClear);

    void bind(Integer tvId, Integer tvSeasonId, List<Actor> producerList);

    @Transactional
    void bind(Integer tvId, Integer tvSeasonId, Integer tvEpisodeId, List<Actor> producerList, Boolean needClear);

    void bind(Integer tvId, Integer tvSeasonId, Integer tvEpisodeId, List<Actor> producerList);

    long countByTvIdAndProducerIdAndRole(Integer tvId, Integer id, String role);

    void clearByTvEpisodeId(Integer tvEpisodeId);

    void clearByTvSeasonId(Integer tvSeasonId);

    void clearAllByTvId(Integer tvId);


    void addRole(List<TvProducer> tvProducers, String roleName, List<ActorListResponseVO> collect);

    List<TvProducer> selectAllByTvSeasonId(Integer id);
}
