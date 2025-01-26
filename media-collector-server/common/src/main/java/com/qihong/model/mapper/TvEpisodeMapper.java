package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qihong.model.entity.TvEpisode;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Entity generator.domain.TvEpisode
 */
public interface TvEpisodeMapper extends BaseMapper<TvEpisode> {
    Page<TvEpisode> selectTvEpisodeList(Page<TvEpisode> page, @Param("ew") QueryWrapper<TvEpisode> wrapper);

    List<TvEpisode> selectTvEpisodeList(@Param("ew") QueryWrapper<TvEpisode> wrapper);
}




