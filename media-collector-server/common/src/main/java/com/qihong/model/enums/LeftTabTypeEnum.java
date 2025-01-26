package com.qihong.model.enums;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;


public enum LeftTabTypeEnum {

    MOVIE(0, "电影"),
    XXX(1, "XXX"),
    CARTOON(2, "漫画");

    private final static Logger logger = LoggerFactory.getLogger(LeftTabTypeEnum.class);
    private static final Map<Integer, LeftTabTypeEnum> DICT = new HashMap<Integer, LeftTabTypeEnum>();
    public static final Map<String, LeftTabTypeEnum> VALUES_MAP = new HashMap<String, LeftTabTypeEnum>();

    private Integer type = null;
    private String message = null;

    static {

        for (LeftTabTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    private LeftTabTypeEnum(Integer value, String message) {
        this.type = value;
        this.message = message;
    }

    public static LeftTabTypeEnum parse(Integer type) {

        try {
            LeftTabTypeEnum found = DICT.get(type);

            return found;

        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + type, ex);
            return null;
        }
    }

    public static LeftTabTypeEnum parseByMessage(String message) {

        try {
            LeftTabTypeEnum found = VALUES_MAP.get(message);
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
