package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.SysConfig;
import com.qihong.model.mapper.SysConfigMapper;
import com.qihong.model.vo.ConfigVo;
import com.qihong.service.IConfigService;
import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class SysConfigServiceImpl extends ServiceImpl<SysConfigMapper, SysConfig> implements IConfigService {

    @Autowired
    private SysConfigServiceImpl configService;

    @Override
    public ConfigVo getValue(String section, String key) {
        SysConfig one = configService.getOne(new QueryWrapper<SysConfig>().eq("`section`", section)
                .eq("`key`", key)
        );
        if (one == null) {
            return null;
        }
        return new ConfigVo(one.getSection(), one.getKey(), one.getValue());

    }

    @Override
    public ConfigVo getValue(String section, String key, String defaultV) {
        SysConfig one = configService.getOne(new QueryWrapper<SysConfig>().eq("`section`", section)
                .eq("`key`", key)
        );
        if (one == null) {
            return new ConfigVo(section, key, defaultV);
        } else {
            return new ConfigVo(one.getSection(), one.getKey(), one.getValue());
        }
    }

    @Override
    public <T> T getValue(String section, String config, Class<T> clazz) {
        ConfigVo value = getValue(section, config, "");

        if (StringUtils.isEmpty(value.getValue())) {
            return null;
        }
        return (T) JsonUtils.parse(value.getValue(), clazz);
    }

    @Override
    public void setValue(String section, String key, String value) {
        SysConfig one = configService.getOne(new QueryWrapper<SysConfig>().eq("`section`", section)
                .eq("`key`", key)
        );
        if (one == null) {
            SysConfig sysConfig = new SysConfig();
            sysConfig.setSection(section);
            sysConfig.setKey(key);
            sysConfig.setValue(value);
            configService.save(sysConfig);
        } else {
            one.setValue(value);
            configService.updateById(one);
        }

    }

    @Override
    public void setConfig(ConfigVo configVo) {
        configService.setValue(configVo.getSection(), configVo.getKey(), configVo.getValue());
    }


    @Override
    public List<SysConfig> selectBySection(String section) {
        return configService.list(new QueryWrapper<SysConfig>().eq("section", section));
    }
}
