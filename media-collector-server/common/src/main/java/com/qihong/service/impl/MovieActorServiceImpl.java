package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.Actor;
import com.qihong.model.entity.Movie;
import com.qihong.model.entity.MovieActor;
import com.qihong.model.mapper.MovieActorMapper;
import com.qihong.model.vo.MovieActorVO;
import com.qihong.service.IMovieActorService;
import com.qihong.service.IMovieService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author qihong
 */
@Service
public class MovieActorServiceImpl extends ServiceImpl<MovieActorMapper, MovieActor> implements IMovieActorService {

    @Autowired
    private IMovieActorService movieActorService;

    @Autowired
    private IMovieService movieService;

    @Override
    public List<MovieActor> selectAllByMovieId(Integer movieId) {

        MovieActorVO movieActorVO = new MovieActorVO();
        movieActorVO.setMovieId(movieId);
        return movieActorService.selectAllList(movieActorVO);

    }

    @Override
    public List<MovieActor> selectAllList(MovieActorVO movieActorVO) {

        QueryWrapper<MovieActor> wrapper = new QueryWrapper<>();
        wrapper.eq(movieActorVO.getMovieId() != null, "`movie_actor`.movie_id", movieActorVO.getMovieId());
        wrapper.eq(movieActorVO.getActorId() != null, "`movie_actor`.actor_id", movieActorVO.getActorId());
        wrapper.eq(StringUtils.isNotEmpty(movieActorVO.getRole()), "`movie_actor`.role", movieActorVO.getRole());
        wrapper.eq(StringUtils.isNotEmpty(movieActorVO.getName()), "`actor`.name", movieActorVO.getName());
        return this.getBaseMapper().selectAllList(wrapper);

    }

    @Override
    public MovieActor getPrimaryActorByMovieId(Integer movieId) {
        QueryWrapper<MovieActor> wrapper = new QueryWrapper<>();
        wrapper.eq("`movie_actor`.movie_id", movieId);
        wrapper.last("limit 1 ");
        List<MovieActor> movieActors = this.getBaseMapper().selectAllList(wrapper);

        if (CollectionUtils.isEmpty(movieActors)) {
            return null;
        } else {
            return movieActors.get(0);
        }
    }

    @Override
    public void clear(Integer movieId) {
        movieActorService.remove(new QueryWrapper<MovieActor>().eq("movie_id", movieId));
    }

    @Override
    @Transactional
    public void bind(Integer movieId, List<Actor> actorList, Boolean needClear) {

        if (needClear) {
            movieActorService.clear(movieId);
        }

        Movie movie = movieService.getById(movieId);
        int index = 0;
        for (Actor actor : actorList) {
            if (movieActorService.countByMovieIdAndActorId(movieId, actor.getId()) > 0) {
                continue;
            }
            MovieActor movieActor = new MovieActor();
            movieActor.setMovieId(movieId);
            movieActor.setRole(actor.getRole());
            movieActor.setSort(index++);
            movieActor.setLibraryId(movie.getLibraryId());
            movieActor.setActorId(actor.getId());
            movieActorService.save(movieActor);
        }
        movieService.clearCache(movieId);


    }

    @Override
    public void bind(Integer movieId, List<Actor> actorList) {
        movieActorService.bind(movieId, actorList, true);
    }

    @Override
    public long countByMovieIdAndActorId(Integer movieId, Integer actorId) {
        return movieActorService.count(new QueryWrapper<MovieActor>().eq("movie_id", movieId).eq("actor_id", actorId));
    }
}
