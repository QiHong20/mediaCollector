package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.Actor;
import com.qihong.model.entity.MovieActor;
import com.qihong.model.vo.MovieActorVO;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IMovieActorService extends IService<MovieActor> {

    List<MovieActor> selectAllByMovieId(Integer movieId);

    void clear(Integer id);

    @Transactional
    void bind(Integer movieId, List<Actor> actorList);

    List<MovieActor> selectAllList(MovieActorVO movieActorVO);

    MovieActor getPrimaryActorByMovieId(Integer movieId);

    @Transactional
    void bind(Integer movieId, List<Actor> actorList, Boolean needClear);

    long countByMovieIdAndActorId(Integer movieId, Integer actorId);
}
