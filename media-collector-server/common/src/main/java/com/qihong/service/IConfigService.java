package com.qihong.service;

import com.qihong.model.entity.SysConfig;
import com.qihong.model.vo.ConfigVo;

import java.util.List;

/**
 * 配置类
 */
public interface IConfigService {
    /**
     * 精确获取一个配置项
     *
     * @param section
     * @param key
     * @see com.qihong.model.constant.SystemKey
     */
    ConfigVo getValue(String section, String key);

    void setConfig(ConfigVo configVo);

    /**
     * @param section
     * @param key
     * @param defaultV
     * @return
     * @see com.qihong.model.constant.SystemKey
     */
    ConfigVo getValue(String section, String key, String defaultV);

    void setValue(String section, String key, String defaultV);

    List<SysConfig> selectBySection(String section);

    <T> T getValue(String section, String config, Class<T> clazz);
}
