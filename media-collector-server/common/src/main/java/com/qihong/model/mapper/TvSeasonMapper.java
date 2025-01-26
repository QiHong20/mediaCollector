package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qihong.model.entity.TvSeason;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Entity generator.domain.TvSeason
 */
public interface TvSeasonMapper extends BaseMapper<TvSeason> {

    Page<TvSeason> selectTvSeasonList(Page<TvSeason> page, @Param("ew") QueryWrapper<TvSeason> wrapper);

    List<TvSeason> selectTvSeasonList(@Param("ew") QueryWrapper<TvSeason> wrapper);
}




