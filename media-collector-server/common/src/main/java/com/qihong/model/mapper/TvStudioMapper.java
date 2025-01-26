package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.TvStudio;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Entity generator.domain.TvStudio
 */
public interface TvStudioMapper extends BaseMapper<TvStudio> {
    List<TvStudio> selectAllList(@Param("ew") QueryWrapper<TvStudio> wrapper);
}




