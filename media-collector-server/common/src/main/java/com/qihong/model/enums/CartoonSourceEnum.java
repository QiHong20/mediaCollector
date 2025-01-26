package com.qihong.model.enums;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public enum CartoonSourceEnum {
    LOCAL(0, "本地"),
    NETWORK(1, "网络"),
    SHARE(2, "分享");
    private final static Logger logger = LoggerFactory.getLogger(CartoonSourceEnum.class);
    private static final Map<Integer, CartoonSourceEnum> DICT = new HashMap<Integer, CartoonSourceEnum>();
    public static final Map<String, CartoonSourceEnum> VALUES_MAP = new HashMap<String, CartoonSourceEnum>();

    private Integer type = null;
    private String message = null;

    static {

        for (CartoonSourceEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    private CartoonSourceEnum(Integer value, String message) {
        this.type = value;
        this.message = message;
    }

    public static CartoonSourceEnum parse(Integer type) {

        try {
            CartoonSourceEnum found = DICT.get(type);

            return found;

        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + type, ex);
            return null;
        }
    }

    public static CartoonSourceEnum parseByMessage(String message) {

        try {
            CartoonSourceEnum found = VALUES_MAP.get(message);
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
