package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qihong.model.entity.Tv;
import com.qihong.model.vo.TvVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @Entity generator.domain.Tv
 */
public interface TvMapper extends BaseMapper<Tv> {

    Page<Tv> selectTvList(Page<Tv> page, @Param("ew") QueryWrapper<Tv> wrapper, @Param("param") TvVO tvVO);

    List<Tv> selectTvList(@Param("ew") QueryWrapper<Tv> wrapper, @Param("param") TvVO tvVO);

    @Select("select distinct  `year` from tv where  library_id=#{libraryId} and `year` is not null order by `year` desc ")
    List<String> getYearList(@Param("libraryId") Integer libraryId);


    @Select("select distinct  SUBSTR(cast(`year` AS char),1,3) from tv where  library_id=#{libraryId} and `year` is not null order by `year` desc")
    List<String> getYearsList(@Param("libraryId") Integer libraryId);
}




