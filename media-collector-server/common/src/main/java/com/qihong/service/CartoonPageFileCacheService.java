package com.qihong.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 漫画页文件缓存接口
 */
@Service
@Slf4j
public class CartoonPageFileCacheService extends FileCacheService {
    @Override
    int getCache() {
        return 50;
    }

    @Override
    String getDirectory() {
        return "cartoon";
    }
}
