package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.CartoonPageHash;
import com.qihong.model.mapper.CartoonPageHashMapper;
import com.qihong.service.ICartoonPageHashService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;

/**
 *
 */
@Service
public class CartoonPageHashServiceImpl extends ServiceImpl<CartoonPageHashMapper, CartoonPageHash>
        implements ICartoonPageHashService {

    @Autowired
    private ICartoonPageHashService cartoonPageHashService;


    @Override
    public boolean saveBatch(Collection<CartoonPageHash> entityList, int batchSize) {
        getBaseMapper().insertBatchSomeColumn(entityList);
        return true;
    }

    @Override
    public void removeByCartoonId(Integer cartoonId) {
        cartoonPageHashService.remove(new QueryWrapper<CartoonPageHash>().eq("cartoon_id", cartoonId));
    }
}




