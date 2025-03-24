package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.Actor;
import com.qihong.model.entity.TvActor;
import com.qihong.model.entity.TvProducer;
import com.qihong.model.enums.BindTypeEnum;
import com.qihong.model.enums.TvScraperTypeEnum;
import com.qihong.model.mapper.TvProducerMapper;
import com.qihong.model.vo.ActorListResponseVO;
import com.qihong.model.vo.TvProducerVO;
import com.qihong.service.ITvProducerService;
import com.qihong.service.ITvService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 *
 */
@Service
public class TvProducerServiceImpl extends ServiceImpl<TvProducerMapper, TvProducer>
        implements ITvProducerService {
    @Autowired
    private ITvProducerService tvProducerService;

    @Autowired
    private ITvService tvService;

    @Override
    public List<TvProducer> selectAllByTvId(Integer tvId) {
        TvProducerVO tvProducerVO = new TvProducerVO();
        tvProducerVO.setTvId(tvId);
        tvProducerVO.setIsNull(List.of("`tv_producer`.tv_season_id", "`tv_producer`.tv_episode_id"));
        return selectAllList(tvProducerVO);
    }

    @Override
    public List<TvProducer> selectAllByTvEpisodeId(Integer tvEpisodeId) {
        QueryWrapper<TvProducer> wrapper = new QueryWrapper<>();
        wrapper.eq("`tv_producer`.tv_episode_id", tvEpisodeId);
        return this.getBaseMapper().selectAllList(wrapper);
    }

    @Override
    public List<TvProducer> selectAllByTvIdAndRole(Integer tvId, String role) {
        TvProducerVO tvProducerVO = new TvProducerVO();
        tvProducerVO.setTvId(tvId);
        tvProducerVO.setRole(role);
        tvProducerVO.setIsNull(List.of("`tv_producer`.tv_season_id", "`tv_producer`.tv_episode_id"));
        return selectAllList(tvProducerVO);
    }

    @Override
    public List<TvProducer> selectAllByTvSeasonIdAndRole(Integer tvSeasonId, String role) {
        TvProducerVO tvProducerVO = new TvProducerVO();
        tvProducerVO.setTvSeasonId(tvSeasonId);
        tvProducerVO.setRole(role);
        tvProducerVO.setIsNull(List.of("`tv_producer`.tv_episode_id"));
        return selectAllList(tvProducerVO);
    }

    @Override
    public List<TvProducer> selectAllByTvSeasonId(Integer tvSeasonId) {
        TvProducerVO tvProducerVO = new TvProducerVO();
        tvProducerVO.setTvSeasonId(tvSeasonId);
        tvProducerVO.setIsNull(List.of("`tv_producer`.tv_episode_id"));
        return selectAllList(tvProducerVO);
    }

    @Override
    public boolean saveBatch(Collection<TvProducer> entityList) {
        this.getBaseMapper().insertBatchSomeColumn(entityList);
        return true;
    }

    @Override
    public List<TvProducer> selectAllByTvEpisodeIdAndRole(Integer tvEpisodeId, String role) {
        TvProducerVO tvProducerVO = new TvProducerVO();
        tvProducerVO.setTvEpisodeId(tvEpisodeId);
        tvProducerVO.setRole(role);
        return selectAllList(tvProducerVO);
    }

    @Override
    public List<TvProducer> selectAllList(TvProducerVO tvProducerVO) {
        QueryWrapper<TvProducer> wrapper = new QueryWrapper<>();
        wrapper.eq(tvProducerVO.getTvId() != null, "`tv_producer`.tv_id", tvProducerVO.getTvId());
        wrapper.eq(tvProducerVO.getTvSeasonId() != null, "`tv_producer`.tv_season_id", tvProducerVO.getTvSeasonId());
        wrapper.eq(tvProducerVO.getTvEpisodeId() != null, "`tv_producer`.tv_episode_id", tvProducerVO.getTvEpisodeId());
        wrapper.eq(StringUtils.isNotEmpty(tvProducerVO.getRole()), "UPPER(`tv_producer`.role)", StringUtils.upperCase(
                tvProducerVO.getRole()
        ));

        for (String isNull : tvProducerVO.getIsNull()) {
            wrapper.isNull(isNull);
        }
        return this.getBaseMapper().selectAllList(wrapper);
    }

    @Override
    public void clearByTvId(Integer tvId) {
        tvProducerService.remove(new QueryWrapper<TvProducer>()
                .isNull("tv_season_id")
                .isNull("tv_episode_id")
                .eq("tv_id", tvId));
    }

    @Override
    public void clearByTvEpisodeId(Integer tvEpisodeId) {
        tvProducerService.remove(new QueryWrapper<TvProducer>().eq("tv_episode_id", tvEpisodeId));
    }

    @Override
    public void clearByTvSeasonId(Integer tvSeasonId) {
        tvProducerService.remove(new QueryWrapper<TvProducer>()
                .isNull("tv_episode_id")
                .eq("tv_season_id", tvSeasonId));
    }

    @Override
    public void clearAllByTvId(Integer tvId) {
        tvProducerService.remove(new QueryWrapper<TvProducer>().eq("tv_id", tvId));
    }

    @Override
    @Transactional
    public void removeByTvIdAndInProducerIdList(Integer tvId, List<Integer> producerIdList) {
        if (CollectionUtils.isEmpty(producerIdList)) {
            return;
        }
        tvProducerService.remove(new QueryWrapper<TvProducer>().eq("tv_id", tvId).in("producer_id", producerIdList));

    }

    @Override
    @Transactional
    public void bindWithProducerId(Integer tvId, List<Integer> producerList, String role, TvScraperTypeEnum sourceTypeEnum, Boolean needClear) {
        boolean needReAnalyse = false;
        if (needClear) {
            tvProducerService.clearByTvId(tvId);
            needReAnalyse = true;
        }

        //保存genre信息
        for (Integer producerId : producerList) {
            if (tvProducerService.countByTvIdAndProducerIdAndRole(tvId, producerId, role) > 0) {
                continue;
            }
            needReAnalyse = true;
            TvProducer tvProducer = new TvProducer();
            tvProducer.setTvId(tvId);
            tvProducer.setRole(role);
            tvProducer.setProducerId(producerId);
            if (sourceTypeEnum != null) {
                tvProducer.setType(BindTypeEnum.SYSTEM.getType());
                tvProducer.setSourceType(sourceTypeEnum.getType());
            } else {
                tvProducer.setType(BindTypeEnum.CUSTOMER.getType());
            }
            tvProducerService.save(tvProducer);
        }

        if (needReAnalyse) {
            tvService.markNeedAnalysisSimilarity(tvId);
        }
    }

    @Override
    @Transactional
    public void bind(Integer tvId, List<Actor> producerList, Boolean needClear) {
        if (needClear) {
            tvProducerService.clearByTvId(tvId);
        }
        List<TvProducer> batchList = new ArrayList<>();
        for (Actor producer : producerList) {
//            if (tvProducerService.countByTvIdAndProducerIdAndRole(tvId, producer.getId(), producer.getRole()) > 0) {
//                continue;
//            }
            TvProducer tvProducer = new TvProducer();
            tvProducer.setTvId(tvId);
            tvProducer.setProducerId(producer.getId());
            tvProducer.setRole(producer.getRole());
            batchList.add(tvProducer);
        }
        if (CollectionUtils.isNotEmpty(batchList)) {
            tvProducerService.saveBatch(batchList);
        }

    }

    @Override
    public void bind(Integer tvId, List<Actor> producerList) {
        tvProducerService.bind(tvId, producerList, true);
    }


    @Override
    @Transactional
    public void bind(Integer tvId, Integer tvSeasonId, List<Actor> producerList, Boolean needClear) {
        if (needClear) {
            tvProducerService.clearByTvSeasonId(tvSeasonId);
        }
        List<TvProducer> batchList = new ArrayList<>();
        for (Actor producer : producerList) {
//            if (tvProducerService.countByTvIdAndProducerIdAndRole(tvId, producer.getId(), producer.getRole()) > 0) {
//                continue;
//            }
            TvProducer tvProducer = new TvProducer();
            tvProducer.setTvId(tvId);
            tvProducer.setTvSeasonId(tvSeasonId);
            tvProducer.setProducerId(producer.getId());
            tvProducer.setRole(producer.getRole());
            batchList.add(tvProducer);
        }
        if (CollectionUtils.isNotEmpty(batchList)) {
            tvProducerService.saveBatch(batchList);
        }
    }

    @Override
    public void bind(Integer tvId, Integer tvSeasonId, List<Actor> producerList) {
        tvProducerService.bind(tvId, tvSeasonId, producerList, true);
    }


    @Override
    @Transactional
    public void bind(Integer tvId, Integer tvSeasonId, Integer tvEpisodeId, List<Actor> producerList, Boolean needClear) {
        if (needClear) {
            tvProducerService.clearByTvEpisodeId(tvEpisodeId);
        }
        List<TvProducer> batchList = new ArrayList<>();
        for (Actor producer : producerList) {
//            if (tvProducerService.countByTvIdAndProducerIdAndRole(tvId, producer.getId(), producer.getRole()) > 0) {
//                continue;
//            }
            TvProducer tvProducer = new TvProducer();
            tvProducer.setTvId(tvId);
            tvProducer.setTvSeasonId(tvSeasonId);
            tvProducer.setTvEpisodeId(tvEpisodeId);
            tvProducer.setProducerId(producer.getId());
            tvProducer.setRole(producer.getRole());
            batchList.add(tvProducer);
        }
        if (CollectionUtils.isNotEmpty(batchList)) {
            tvProducerService.saveBatch(batchList);
        }
    }

    @Override
    public void bind(Integer tvId, Integer tvSeasonId, Integer tvEpisodeId, List<Actor> producerList) {
        tvProducerService.bind(tvId, tvSeasonId, tvEpisodeId, producerList, true);
    }


    @Override
    public long countByTvIdAndProducerIdAndRole(Integer tvId, Integer producerId, String role) {
        return tvProducerService.count(new QueryWrapper<TvProducer>().eq("tv_id", tvId)
                .eq("producer_id", producerId)
                .eq("role", role)
        );

    }


    /**
     * 添加原作
     */
    @Override
    public void addRole(List<TvProducer> tvProducers, String roleName, List<ActorListResponseVO> collect) {
        List<TvProducer> needAddProducer = new ArrayList<>();
        for (TvProducer tvProducer : tvProducers) {
            boolean isMatched = false;
            for (ActorListResponseVO tvActorResponseVO : collect) {
                if (Objects.equals(tvActorResponseVO.getActorId(), tvProducer.getProducerId())) {
                    tvActorResponseVO.setRole(roleName + " / " + tvActorResponseVO.getRole());
                    isMatched = true;
                    break;
                }
            }
            if (!isMatched) {
                needAddProducer.add(tvProducer);
            }
        }

        collect.addAll(0, needAddProducer.stream().map(ActorListResponseVO::from).peek(v -> v.setRole(roleName)).toList());
    }


}




