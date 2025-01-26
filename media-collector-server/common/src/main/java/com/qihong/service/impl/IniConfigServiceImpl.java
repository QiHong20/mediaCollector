//package com.qihong.service.impl;
//
//import com.qihong.model.constant.SystemKey;
//import com.qihong.model.vo.ConfigVo;
//import com.qihong.service.IConfigService;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang3.StringUtils;
//import org.ini4j.Ini;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import jakarta.annotation.PostConstruct;
//import java.io.File;
//import java.io.IOException;
//
////@Service
//@Slf4j
//public class IniConfigServiceImpl implements IConfigService {
//
//
//    @Autowired
//    private IniConfigServiceImpl configService;
//
//    protected String configPath = "nas-tool-config.ini";
//
//    @PostConstruct
//    public void init() throws IOException {
//        File file = new File(configPath);
//        if (!file.exists()) {
//            try {
//                file.createNewFile();
//            } catch (IOException e) {
//                throw new RuntimeException("无法创建配置文件", e);
//            }
//        }
//    }
//
//    @Override
//    public ConfigVo getValue(String section, String key) {
//        try {
//            Ini ini = new Ini();
//            ini.load(new File(this.configPath));
//            String value = ini.get(section, key);
//            if (StringUtils.isEmpty(value)) {
//                return null;
//            }
//            return new ConfigVo(section, key, value);
//        } catch (IOException e) {
//            throw new RuntimeException("无法读取配置文件", e);
//        }
//    }
//
//    @Override
//    public ConfigVo getValue(String section, String key, String defaultV) {
//        ConfigVo value = this.getValue(section, key);
//        if (value == null) {
//            return new ConfigVo(section, key, defaultV);
//        }
//        return value;
//    }
//
//    @Override
//    public void setValue(String section, String key, String value) {
//        this.setConfig(new ConfigVo(section, key, value));
//    }
//
//
//    @Override
//    public void setConfig(ConfigVo configVo) {
//        try {
//            Ini ini = new Ini();
//            File file = new File(this.configPath);
//            ini.load(file);
//            ini.put(configVo.getSection(), configVo.getKey(), configVo.getValue());
//            ini.store(file);
//        } catch (IOException e) {
//            throw new RuntimeException("无法读取配置文件", e);
//        }
//    }
//
//    @Override
//    public File getPreviewTempFile() {
//        ConfigVo cachePathConfig = configService.getValue(SystemKey.BASE_NAME, SystemKey.Key.PREVIEW_CACHE_PATH, SystemKey.DefaultValue.PREVIEW_CACHE_PATH);
//        File tempFile = new File(cachePathConfig.getValue());
//        if (!tempFile.exists()) {
//            tempFile.mkdirs();
//        }
//        return tempFile;
//    }
//
//}
