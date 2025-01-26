package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.TvTag;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Entity generator.domain.TvTag
 */
public interface TvTagMapper extends BaseMapper<TvTag> {
    List<TvTag> selectAllList(@Param("ew") QueryWrapper<TvTag> wrapper);
}




