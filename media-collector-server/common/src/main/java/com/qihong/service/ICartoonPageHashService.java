package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.CartoonPageHash;

/**
 *
 */
public interface ICartoonPageHashService extends IService<CartoonPageHash> {

    void removeByCartoonId(Integer cartoonId);
}
