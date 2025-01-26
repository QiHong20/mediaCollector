package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.BaiduyunLog;
import com.qihong.model.mapper.BaiduyunLogMapper;
import com.qihong.model.vo.BaiduyunLogVO;
import com.qihong.model.vo.BaiduyunUploadReportVO;
import com.qihong.service.BaiduyunLogService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 *
 */
@Service
public class BaiduyunLogServiceImpl extends ServiceImpl<BaiduyunLogMapper, BaiduyunLog>
        implements BaiduyunLogService {

    @Autowired
    private BaiduyunLogService baiduyunLogService;

    @Override
    public Page<BaiduyunLog> selectPage(Page<BaiduyunLog> baiduyunLogPage, BaiduyunLogVO baiduyunLogVO) {
        QueryWrapper<BaiduyunLog> objectQueryWrapper = new QueryWrapper<>();
        if (!CollectionUtils.isEmpty(baiduyunLogVO.getLibraryIdList())) {
            objectQueryWrapper.in("library_id", baiduyunLogVO.getLibraryIdList());
        }
        objectQueryWrapper.eq(baiduyunLogVO.getLibraryId() != null, "library_id", baiduyunLogVO.getLibraryId());

        objectQueryWrapper.orderByDesc("create_time");
        return baiduyunLogService.page(baiduyunLogPage, objectQueryWrapper);
    }

    @Override
    public List<BaiduyunUploadReportVO> selectReport(List<Integer> libraryIdList) {
        QueryWrapper<BaiduyunLog> objectQueryWrapper = new QueryWrapper<>();
        objectQueryWrapper.in("library_id", libraryIdList);
        objectQueryWrapper.in("type", 1);
        return getBaseMapper().selectReport(objectQueryWrapper);
    }
}




