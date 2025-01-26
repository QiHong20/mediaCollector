package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.TvProducer;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * @Entity generator.domain.TvProducer
 */
public interface TvProducerMapper extends BaseMapper<TvProducer> {
    List<TvProducer> selectAllList(@Param("ew") QueryWrapper<TvProducer> wrapper);

    Integer insertBatchSomeColumn(Collection<TvProducer> list);
}




