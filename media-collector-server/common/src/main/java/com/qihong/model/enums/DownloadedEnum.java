package com.qihong.model.enums;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public enum DownloadedEnum {
    WAIT(0, "未完成"),
    DONE(1, "完成"),
    /**
     * 正在下载
     */
    DOWNLOADING(2, "正在下载"),
    FAILED(3, "下载失败");


    private final static Logger logger = LoggerFactory.getLogger(DownloadedEnum.class);
    private static final Map<Integer, DownloadedEnum> DICT = new HashMap<Integer, DownloadedEnum>();
    public static final Map<String, DownloadedEnum> VALUES_MAP = new HashMap<String, DownloadedEnum>();

    private Integer type = null;
    private String message = null;

    static {

        for (DownloadedEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    private DownloadedEnum(Integer value, String message) {
        this.type = value;
        this.message = message;
    }

    public static DownloadedEnum parse(Integer type) {

        try {
            DownloadedEnum found = DICT.get(type);

            return found;

        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + type, ex);
            return null;
        }
    }

    public static DownloadedEnum parseByMessage(String message) {

        try {
            DownloadedEnum found = VALUES_MAP.get(message);
            return found;
        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + message, ex);

            return null;
        }
    }

    public Integer getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }
}
