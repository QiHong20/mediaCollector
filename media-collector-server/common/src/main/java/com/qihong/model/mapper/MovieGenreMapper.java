package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.MovieGenre;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Collection;
import java.util.List;

public interface MovieGenreMapper extends BaseMapper<MovieGenre> {

    @Select("select distinct `movie_genre`.genre from movie_genre left join movie on `movie_genre`.movie_id=`movie`.id where `movie`.type=#{type} group by `movie_genre`.genre ")
    List<String> selectGenresByMovieType(@Param("type") Integer type);

    List<MovieGenre> selectAllList(@Param("ew") QueryWrapper<MovieGenre> wrapper);

    Integer insertBatchSomeColumn(Collection<MovieGenre> list);
}
