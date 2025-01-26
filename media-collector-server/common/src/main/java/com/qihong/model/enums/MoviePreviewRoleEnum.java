package com.qihong.model.enums;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public enum MoviePreviewRoleEnum {
    PART(0, "部分预览"),
    PREVIEW(1, "整体预览");

    private final static Logger logger = LoggerFactory.getLogger(MoviePreviewRoleEnum.class);
    private static final Map<Integer, MoviePreviewRoleEnum> DICT = new HashMap<Integer, MoviePreviewRoleEnum>();
    public static final Map<String, MoviePreviewRoleEnum> VALUES_MAP = new HashMap<String, MoviePreviewRoleEnum>();

    private Integer type = null;
    private String message = null;

    static {

        for (MoviePreviewRoleEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    private MoviePreviewRoleEnum(Integer value, String message) {
        this.type = value;
        this.message = message;
    }

    public static MoviePreviewRoleEnum parse(Integer type) {
        MoviePreviewRoleEnum found = DICT.get(type);
        return found;
    }

    public static MoviePreviewRoleEnum parseByMessage(String message) {

        try {
            MoviePreviewRoleEnum found = VALUES_MAP.get(message);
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
