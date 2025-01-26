package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.MoviePreview;
import com.qihong.model.vo.MoviePreviewVO;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

public interface MoviePreviewMapper extends BaseMapper<MoviePreview> {
    Integer insertBatchSomeColumn(Collection<MoviePreview> list);

    List<MoviePreview> selectListJoinLibrary(@Param("ew") QueryWrapper<MoviePreview> wrapper);

    List<MoviePreview> selectPreviewList(@Param("ew") QueryWrapper<MoviePreview> moviePreviewQueryWrapper, @Param("param") MoviePreviewVO moviePreviewVO);
}
