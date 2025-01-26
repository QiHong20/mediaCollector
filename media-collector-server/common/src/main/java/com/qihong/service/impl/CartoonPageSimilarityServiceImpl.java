package com.qihong.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.CartoonPageSimilarity;
import com.qihong.model.mapper.CartoonPageSimilarityMapper;
import com.qihong.service.ICartoonPageSimilarityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;

/**
 *
 */
@Service
public class CartoonPageSimilarityServiceImpl extends ServiceImpl<CartoonPageSimilarityMapper, CartoonPageSimilarity>
        implements ICartoonPageSimilarityService {

    @Autowired
    private ICartoonPageSimilarityService cartoonPageSimilarityService;

    @Override
    public boolean saveBatch(Collection<CartoonPageSimilarity> entityList, int batchSize) {
        getBaseMapper().insertBatchSomeColumn(entityList);
        return true;
    }
}




