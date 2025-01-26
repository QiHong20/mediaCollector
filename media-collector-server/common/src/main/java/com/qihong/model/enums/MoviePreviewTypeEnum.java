package com.qihong.model.enums;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public enum MoviePreviewTypeEnum {
    IMAGE(0, "图片", ".jpg"),
    VIDEO(1, "webm视频片段", ".webm");

    private final static Logger logger = LoggerFactory.getLogger(MoviePreviewTypeEnum.class);
    private static final Map<Integer, MoviePreviewTypeEnum> DICT = new HashMap<Integer, MoviePreviewTypeEnum>();
    public static final Map<String, MoviePreviewTypeEnum> VALUES_MAP = new HashMap<String, MoviePreviewTypeEnum>();

    private Integer type = null;
    private String message = null;
    private String suffix = null;

    static {

        for (MoviePreviewTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    private MoviePreviewTypeEnum(Integer value, String message, String suffix) {
        this.type = value;
        this.message = message;
        this.suffix = suffix;
    }

    public static MoviePreviewTypeEnum parse(Integer type) {

        try {
            MoviePreviewTypeEnum found = DICT.get(type);

            return found;

        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + type, ex);
            return null;
        }
    }

    public static MoviePreviewTypeEnum parseByMessage(String message) {

        try {
            MoviePreviewTypeEnum found = VALUES_MAP.get(message);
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

    public String getSuffix() {
        return suffix;
    }
}
