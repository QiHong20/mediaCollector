package com.qihong.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.BaiduyunLog;
import com.qihong.model.vo.BaiduyunLogVO;
import com.qihong.model.vo.BaiduyunUploadReportVO;
import com.qihong.model.vo.Result;

import java.util.List;

/**
 *
 */
public interface BaiduyunLogService extends IService<BaiduyunLog> {

    Page<BaiduyunLog> selectPage(Page<BaiduyunLog> baiduyunLogPage, BaiduyunLogVO baiduyunLogVO);


    List<BaiduyunUploadReportVO> selectReport(List<Integer> libraryIdList);

}
