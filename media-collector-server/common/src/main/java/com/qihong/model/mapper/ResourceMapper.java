package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.Resource;

import java.util.Collection;

/**
 * @Entity generator.domain.Resource
 */
public interface ResourceMapper extends BaseMapper<Resource> {
    Integer insertBatchSomeColumn(Collection<Resource> list);
}




