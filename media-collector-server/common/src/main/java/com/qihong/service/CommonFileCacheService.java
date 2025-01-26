package com.qihong.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 通用文件缓存接口
 */
@Service
@Slf4j
public class CommonFileCacheService extends FileCacheService {

    @Override
    int getCache() {
        return 40;
    }

    @Override
    String getDirectory() {
        return "common";
    }
}
