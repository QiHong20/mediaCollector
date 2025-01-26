package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.MovieActor;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface MovieActorMapper extends BaseMapper<MovieActor> {

    List<MovieActor> selectAllList(@Param("ew") QueryWrapper<MovieActor> wrapper);
}
