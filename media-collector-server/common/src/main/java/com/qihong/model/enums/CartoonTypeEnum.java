package com.qihong.model.enums;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 *
 */
@Slf4j
public enum CartoonTypeEnum {

    NORMAL(1, "普通漫画"),
    MAIN(2, "主漫画"),
    EPISODE(3, "章节");

    private static final Map<Integer, CartoonTypeEnum> DICT = new HashMap<>();
    public static final Map<String, CartoonTypeEnum> VALUES_MAP = new HashMap<>();

    private Integer type = null;
    private String message = null;

    static {

        for (CartoonTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    CartoonTypeEnum(Integer value, String message) {
        this.type = value;
        this.message = message;
    }

    public static CartoonTypeEnum parse(Integer type) {
        CartoonTypeEnum found = DICT.get(type);
        if (found == null) {
            throw new RuntimeException("未知的文件类型");
        }
        return found;
    }

    public static CartoonTypeEnum parseByMessage(String message) {

        try {
            CartoonTypeEnum found = VALUES_MAP.get(message);
            return found;
        } catch (NullPointerException ex) {
            log.debug("Failed to parse the value: " + message, ex);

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
