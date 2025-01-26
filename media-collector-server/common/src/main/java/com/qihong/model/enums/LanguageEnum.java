package com.qihong.model.enums;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;


@Slf4j
public enum LanguageEnum {

    chinese(0, "中文", "zh");


    private static final Map<Integer, LanguageEnum> DICT = new HashMap<Integer, LanguageEnum>();
    public static final Map<String, LanguageEnum> VALUES_MAP = new HashMap<String, LanguageEnum>();

    private Integer type = null;
    private String message = null;
    private String iso = null;

    static {

        for (LanguageEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    private LanguageEnum(Integer value, String message, String iso) {
        this.type = value;
        this.message = message;
        this.iso = iso;
    }

    public static LanguageEnum parse(Integer type) {

        try {
            LanguageEnum found = DICT.get(type);
            return found;

        } catch (NullPointerException ex) {
            log.debug("Failed to parse the value: " + type, ex);
            return null;
        }
    }

    public static LanguageEnum parseByMessage(String message) {

        try {
            LanguageEnum found = VALUES_MAP.get(message);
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

    public String getIso() {
        return iso;
    }
}
