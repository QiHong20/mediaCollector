package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.BaiduyunLog;
import com.qihong.model.vo.BaiduyunUploadReportVO;
import com.qihong.model.vo.Result;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @Entity generator.domain.BaiduyunLog
 */
public interface BaiduyunLogMapper extends BaseMapper<BaiduyunLog> {
    List<BaiduyunUploadReportVO> selectReport(@Param("ew")QueryWrapper<BaiduyunLog>wrapper);
}




