package com.qihong.model.enums;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public enum MusicFileSourceEnum {
    LOCAL(0, "本地"),
    NETWORK(1, "网络"),
    GENERATE(2, "生成");
    private final static Logger logger = LoggerFactory.getLogger(MusicFileSourceEnum.class);
    private static final Map<Integer, MusicFileSourceEnum> DICT = new HashMap<Integer, MusicFileSourceEnum>();
    public static final Map<String, MusicFileSourceEnum> VALUES_MAP = new HashMap<String, MusicFileSourceEnum>();

    private Integer type = null;
    private String message = null;

    static {

        for (MusicFileSourceEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    private MusicFileSourceEnum(Integer type, String message) {
        this.type = type;
        this.message = message;
    }

    public static MusicFileSourceEnum parse(Integer type) {

        try {
            MusicFileSourceEnum found = DICT.get(type);

            return found;

        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + type, ex);
            return null;
        }
    }

    public static MusicFileSourceEnum parseByMessage(String message) {

        try {
            MusicFileSourceEnum found = VALUES_MAP.get(message);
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
