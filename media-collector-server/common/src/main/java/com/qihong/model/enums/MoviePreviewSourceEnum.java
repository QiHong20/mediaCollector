package com.qihong.model.enums;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 *
 */
@Slf4j
public enum MoviePreviewSourceEnum {
    SYSTEM(1, "官方"),
    CUSTOMER(2, "用户自定义");

    private static final Map<Integer, MoviePreviewSourceEnum> DICT = new HashMap<Integer, MoviePreviewSourceEnum>();
    public static final Map<String, MoviePreviewSourceEnum> VALUES_MAP = new HashMap<String, MoviePreviewSourceEnum>();

    private Integer type;

    private String message;

    static {

        for (MoviePreviewSourceEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    MoviePreviewSourceEnum(Integer type, String message) {
        this.type = type;
        this.message = message;
    }

    public static MoviePreviewSourceEnum parse(Integer type) {

        MoviePreviewSourceEnum found = DICT.get(type);
        if (found == null) {
            throw new RuntimeException("未知的刮削类型");
        }
        return found;

    }


    public Integer getType() {
        return type;
    }


    public String getMessage() {
        return message;
    }
}
