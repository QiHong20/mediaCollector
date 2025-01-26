package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.BaiduDeleteFileTask;

import java.util.Collection;

/**
 * @Entity generator.domain.BaiduDeleteFileTask
 */
public interface BaiduDeleteFileTaskMapper extends BaseMapper<BaiduDeleteFileTask> {
    Integer insertBatchSomeColumn(Collection<BaiduDeleteFileTask> list);
}




