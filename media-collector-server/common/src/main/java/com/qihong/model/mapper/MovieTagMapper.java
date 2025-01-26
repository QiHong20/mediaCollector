package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.MovieTag;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

public interface MovieTagMapper extends BaseMapper<MovieTag> {

    List<MovieTag> selectAllList(@Param("ew") QueryWrapper<MovieTag> wrapper);

    Integer insertBatchSomeColumn(Collection<MovieTag> list);
}
