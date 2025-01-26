package com.qihong.model.enums;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;


public enum SubtitleSourceEnum {

    EXTERNAL(0, "外挂"),
    BUILTIN(1, "内嵌");

    private final static Logger logger = LoggerFactory.getLogger(SubtitleSourceEnum.class);
    private static final Map<Integer, SubtitleSourceEnum> DICT = new HashMap<Integer, SubtitleSourceEnum>();
    public static final Map<String, SubtitleSourceEnum> VALUES_MAP = new HashMap<String, SubtitleSourceEnum>();

    private Integer type = null;
    private String message = null;

    static {

        for (SubtitleSourceEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    private SubtitleSourceEnum(Integer value, String message) {
        this.type = value;
        this.message = message;
    }

    public static SubtitleSourceEnum parse(Integer type) {

        try {
            SubtitleSourceEnum found = DICT.get(type);

            return found;

        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + type, ex);
            return null;
        }
    }

    public static SubtitleSourceEnum parseByMessage(String message) {

        try {
            SubtitleSourceEnum found = VALUES_MAP.get(message);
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
