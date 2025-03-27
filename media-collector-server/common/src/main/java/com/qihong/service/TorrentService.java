package com.qihong.service;

import com.aliyuncs.utils.StringUtils;
import com.qihong.utils.FileUtils;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.libtorrent4j.LibTorrent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class TorrentService {

    @Value("${libtorrnet4j.path:}")
    private String dllPath;

    private Boolean enabled = false;


    public Boolean isEnabled() {
        return enabled;
    }

    @PostConstruct
    public void init() {
        if (StringUtils.isEmpty(dllPath)) {
            enabled = false;
            return;
        }
        if (!FileUtils.isExist(dllPath)) {
            enabled = false;
            return;
        }
        log.info("正在初始化torrent");
        System.setProperty("libtorrent4j.jni.path", dllPath);
        try {
            log.info("Using libtorrent version: {}", LibTorrent.version());
        } catch (Exception e) {
            log.error("error is ", e);
        }
        log.info("初始化torrent结束");

    }
}
