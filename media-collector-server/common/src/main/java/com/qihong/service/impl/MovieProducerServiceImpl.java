package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.Actor;
import com.qihong.model.entity.Movie;
import com.qihong.model.entity.MovieProducer;
import com.qihong.model.enums.BindTypeEnum;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.mapper.MovieProducerMapper;
import com.qihong.model.vo.ActorListResponseVO;
import com.qihong.model.vo.MovieProducerVO;
import com.qihong.service.IMovieProducerService;
import com.qihong.service.IMovieService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author qihong
 */
@Service
public class MovieProducerServiceImpl extends ServiceImpl<MovieProducerMapper, MovieProducer> implements IMovieProducerService {

    @Autowired
    private IMovieProducerService movieProducerService;

    @Autowired
    private IMovieService movieService;

    @Override
    public List<MovieProducer> selectAllByMovieId(Integer movieId) {
        MovieProducerVO movieProducerVO = new MovieProducerVO();
        movieProducerVO.setMovieId(movieId);
        return movieProducerService.selectAllList(movieProducerVO);
    }

    @Override
    public List<MovieProducer> selectAllByMovieIdAndRole(Integer movieId, String role) {
        MovieProducerVO movieProducerVO = new MovieProducerVO();
        movieProducerVO.setMovieId(movieId);
        movieProducerVO.setRole(role);
        return selectAllList(movieProducerVO);
    }


    @Override
    public List<MovieProducer> selectAllList(MovieProducerVO movieProducerVO) {
        QueryWrapper<MovieProducer> wrapper = new QueryWrapper<>();
        wrapper.eq(movieProducerVO.getMovieId() != null, "`movie_producer`.movie_id", movieProducerVO.getMovieId());
        wrapper.eq(StringUtils.isNotEmpty(movieProducerVO.getRole()), "UPPER(`movie_producer`.role)", StringUtils.upperCase(
                movieProducerVO.getRole()
        ));
        return this.getBaseMapper().selectAllList(wrapper);
    }

    @Override
    public void clear(Integer movieId) {
        movieProducerService.remove(new QueryWrapper<MovieProducer>().eq("movie_id", movieId));
    }

    @Override
    @Transactional
    public void removeByMovieIdAndInProducerIdList(Integer movieId, List<Integer> producerIdList) {
        if (CollectionUtils.isEmpty(producerIdList)) {
            return;
        }
        movieProducerService.remove(new QueryWrapper<MovieProducer>().eq("movie_id", movieId).in("producer_id", producerIdList));

    }

    @Override
    @Transactional
    public void bindWithProducerId(Integer movieId, List<Integer> producerList, String role, MovieScraperTypeEnum sourceTypeEnum, Boolean needClear) {
        boolean needReAnalyse = false;
        if (needClear) {
            movieProducerService.clear(movieId);
            needReAnalyse = true;
        }
        Movie movie = movieService.getById(movieId);

        //保存genre信息
        for (Integer producerId : producerList) {
            if (movieProducerService.countByMovieIdAndProducerIdAndRole(movieId, producerId, role) > 0) {
                continue;
            }
            needReAnalyse = true;
            MovieProducer movieProducer = new MovieProducer();
            movieProducer.setMovieId(movieId);
            movieProducer.setRole(role);
            movieProducer.setLibraryId(movie.getLibraryId());
            movieProducer.setProducerId(producerId);
            if (sourceTypeEnum != null) {
                movieProducer.setType(BindTypeEnum.SYSTEM.getType());
                movieProducer.setSourceType(sourceTypeEnum.getType());
            } else {
                movieProducer.setType(BindTypeEnum.CUSTOMER.getType());
            }
            movieProducerService.save(movieProducer);
        }

        if (needReAnalyse) {
            movieService.markNeedAnalysisSimilarity(movieId);
        }
    }

    @Override
    @Transactional
    public void bind(Integer movieId, List<Actor> producerList, Boolean needClear) {
        if (needClear) {
            movieProducerService.clear(movieId);
        }
        Movie movie = movieService.getById(movieId);
        int index = 0;
        for (Actor producer : producerList) {
            if (movieProducerService.countByMovieIdAndProducerIdAndRole(movieId, producer.getId(), producer.getRole()) > 0) {
                continue;
            }
            MovieProducer movieProducer = new MovieProducer();
            movieProducer.setMovieId(movieId);
            movieProducer.setSort(index++);
            movieProducer.setLibraryId(movie.getLibraryId());
            movieProducer.setRole(producer.getRole());
            movieProducer.setProducerId(producer.getId());
            movieProducerService.save(movieProducer);
        }
    }

    @Override
    public void bind(Integer movieId, List<Actor> producerList) {
        movieProducerService.bind(movieId, producerList, true);
    }

    @Override
    public long countByMovieIdAndProducerIdAndRole(Integer movieId, Integer producerId, String role) {
        return movieProducerService.count(new QueryWrapper<MovieProducer>()
                .eq("movie_id", movieId)
                .eq("role", role)
                .eq("producer_id", producerId));
    }


    /**
     * 添加原作
     */
    @Override
    public void addRole(List<MovieProducer> movieProducers, String roleName, List<ActorListResponseVO> collect) {
        List<MovieProducer> needAddProducer = new ArrayList<>();
        for (MovieProducer movieProducer : movieProducers) {
            boolean isMatched = false;
            for (ActorListResponseVO actorListResponseVO : collect) {
                if (Objects.equals(actorListResponseVO.getActorId(), movieProducer.getProducerId())) {
                    actorListResponseVO.setRole(roleName + " / " + actorListResponseVO.getRole());
                    isMatched = true;
                    break;
                }
            }
            if (!isMatched) {
                needAddProducer.add(movieProducer);
            }
        }

        collect.addAll(0, needAddProducer.stream().map(ActorListResponseVO::from).peek(v -> v.setRole(roleName)).toList());
    }

}
