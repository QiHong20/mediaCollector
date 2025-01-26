package com.qihong.model.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qihong.model.entity.CartoonPageHash;

import java.util.Collection;

/**
 * @Entity generator.domain.CartoonPageHash
 */
public interface CartoonPageHashMapper extends BaseMapper<CartoonPageHash> {
    Integer insertBatchSomeColumn(Collection<CartoonPageHash> list);
}




