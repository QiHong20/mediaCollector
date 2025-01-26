package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.CartoonPageSimilarity;

import java.util.Collection;

/**
 * @Entity generator.domain.CartoonPageSimilarity
 */
public interface CartoonPageSimilarityMapper extends BaseMapper<CartoonPageSimilarity> {
    Integer insertBatchSomeColumn(Collection<CartoonPageSimilarity> list);

}




