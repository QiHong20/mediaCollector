package com.qihong.model.enums;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public enum CartoonPageSourceEnum {
    LOCAL(0, "本地"),
    NETWORK(1, "网络"),
    GENERATE(2, "生成"),
    PDF_PART(4, "pdf部分");
    private final static Logger logger = LoggerFactory.getLogger(CartoonPageSourceEnum.class);
    private static final Map<Integer, CartoonPageSourceEnum> DICT = new HashMap<>();
    public static final Map<String, CartoonPageSourceEnum> VALUES_MAP = new HashMap<>();

    private Integer type = null;
    private String message = null;

    static {

        for (CartoonPageSourceEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    private CartoonPageSourceEnum(Integer type, String message) {
        this.type = type;
        this.message = message;
    }

    public static CartoonPageSourceEnum parse(Integer type) {

        try {
            CartoonPageSourceEnum found = DICT.get(type);

            return found;

        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + type, ex);
            return null;
        }
    }

    public static CartoonPageSourceEnum parseByMessage(String message) {

        try {
            CartoonPageSourceEnum found = VALUES_MAP.get(message);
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
