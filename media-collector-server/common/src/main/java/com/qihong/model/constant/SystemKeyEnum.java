package com.qihong.model.constant;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public enum SystemKeyEnum {
    /**
     * 代理相关
     */
    SYSTEM_PROXY("system_proxy"),
    SYSTEM("system"),
    /**
     * 刮削相关
     */
    SYSTEM_SCRAPER("system_scraper"),
    /**
     * 右键相关
     */
    SYSTEM_EMAIL("system_email"),
    SYSTEM_DDNS("system_ddns"),
    DOWNLOAD_TASK("download_task"),
    SHARE("share"),
    /**
     * 百度云
     */
    BAIDUYUN("baiduyun");

    public final String section;


    SystemKeyEnum(String key) {
        this.section = key;
    }

    private static final Map<String, SystemKeyEnum> DICT = new HashMap<>();


    static {

        for (SystemKeyEnum item : values()) {
            DICT.put(item.section, item);
        }
    }

    public static SystemKeyEnum parse(String section) {

        try {
            SystemKeyEnum found = DICT.get(section);

            return found;

        } catch (NullPointerException ex) {
            log.debug("Failed to parse the value: " + section, ex);
            return null;
        }
    }

}
