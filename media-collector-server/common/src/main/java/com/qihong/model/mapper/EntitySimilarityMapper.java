package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.EntitySimilarity;

import java.util.Collection;

/**
 * @Entity generator.domain.EntitySimilarity
 */
public interface EntitySimilarityMapper extends BaseMapper<EntitySimilarity> {
    Integer insertBatchSomeColumn(Collection<EntitySimilarity> list);

}




