package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.Actor;
import com.qihong.model.entity.MovieProducer;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.ActorListResponseVO;
import com.qihong.model.vo.MovieProducerVO;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IMovieProducerService extends IService<MovieProducer> {

    List<MovieProducer> selectAllByMovieId(Integer movieId);

    List<MovieProducer> selectAllByMovieIdAndRole(Integer movieId, String role);

    List<MovieProducer> selectAllList(MovieProducerVO movieProducerVO);

    void clear(Integer id);


    @Transactional
    void bind(Integer movieId, List<Actor> producerList);

    @Transactional
    void removeByMovieIdAndInProducerIdList(Integer movieId, List<Integer> producerIdList);

    @Transactional
    void bindWithProducerId(Integer movieId, List<Integer> producerList, String role, MovieScraperTypeEnum sourceTypeEnum, Boolean needClear);

    @Transactional
    void bind(Integer movieId, List<Actor> producerList, Boolean needClear);

    long countByMovieIdAndProducerIdAndRole(Integer movieId, Integer producerId, String role);

    void addRole(List<MovieProducer> movieProducers, String roleName, List<ActorListResponseVO> collect);
}
