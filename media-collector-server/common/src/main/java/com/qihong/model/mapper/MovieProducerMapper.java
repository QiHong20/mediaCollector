package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.MovieProducer;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface MovieProducerMapper extends BaseMapper<MovieProducer> {

    List<MovieProducer> selectAllList(@Param("ew") QueryWrapper<MovieProducer> wrapper);
}
