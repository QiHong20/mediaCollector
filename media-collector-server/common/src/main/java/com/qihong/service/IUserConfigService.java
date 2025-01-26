package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.UserConfig;

/**
 *
 */
public interface IUserConfigService extends IService<UserConfig> {

    UserConfig.LibrarySortConfig getLibrarySortConfig(Integer userId);

    UserConfig getConfig(Integer userId);
}
