package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.Library;
import com.qihong.model.vo.NameCloudReportVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Entity generator.domain.Library
 */
public interface LibraryMapper extends BaseMapper<Library> {

    List<NameCloudReportVO> tagNameCloud(@Param("type")Integer type,@Param("ew") QueryWrapper<Library> wrapper);

    List<NameCloudReportVO> genreNameCloud(@Param("type") Integer type, @Param("ew") QueryWrapper<Library> wrapper);
    List<NameCloudReportVO> actorNameCloud(@Param("type")Integer type,@Param("ew") QueryWrapper<Library> wrapper);

    List<NameCloudReportVO> authorNameCloud(@Param("type") Integer type, @Param("ew") QueryWrapper<Library> wrapper);
}




