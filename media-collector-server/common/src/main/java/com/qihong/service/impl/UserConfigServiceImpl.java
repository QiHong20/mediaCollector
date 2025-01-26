package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.UserConfig;
import com.qihong.service.IUserConfigService;
import com.qihong.model.mapper.UserConfigMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 */
@Service
public class UserConfigServiceImpl extends ServiceImpl<UserConfigMapper, UserConfig>
    implements IUserConfigService {


    @Autowired
    private IUserConfigService userConfigService;


    @Override
    public UserConfig.LibrarySortConfig getLibrarySortConfig(Integer userId) {
        UserConfig config = userConfigService.getConfig(userId);
        return config.getLibrarySortConfigEntity();
    }

    @Override
    public UserConfig getConfig(Integer userId) {
        UserConfig userConfig = userConfigService.getOne(new QueryWrapper<UserConfig>().eq("user_id", userId));
        if (userConfig == null) {
            userConfig = new UserConfig();
            userConfig.setUserId(userId);
            userConfigService.save(userConfig);
        }
        return userConfig;
    }
}




