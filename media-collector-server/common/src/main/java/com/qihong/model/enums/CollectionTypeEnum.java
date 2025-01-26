package com.qihong.model.enums;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 *
 */
@Slf4j
public enum CollectionTypeEnum {
    SYSTEM(1, "官方"),
    CUSTOMER(2, "用户自定义"),
    DIRECTORY(3, "文件夹");

    private static final Map<Integer, CollectionTypeEnum> DICT = new HashMap<Integer, CollectionTypeEnum>();
    public static final Map<String, CollectionTypeEnum> VALUES_MAP = new HashMap<String, CollectionTypeEnum>();

    private Integer type;

    private String message;

    static {

        for (CollectionTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    private CollectionTypeEnum(Integer type, String message) {
        this.type = type;
        this.message = message;
    }

    public static CollectionTypeEnum parse(Integer type) {

        CollectionTypeEnum found = DICT.get(type);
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
