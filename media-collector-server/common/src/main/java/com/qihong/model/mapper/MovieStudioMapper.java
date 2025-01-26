package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.MovieStudio;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

public interface MovieStudioMapper extends BaseMapper<MovieStudio> {

    List<MovieStudio> selectAllList(@Param("ew") QueryWrapper<MovieStudio> wrapper);

    Integer insertBatchSomeColumn(Collection<MovieStudio> list);
}
