package com.qihong.model.enums;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 *
 */
@Slf4j
public enum EntityCollectionTypeEnum {
    SYSTEM(1, "刮削自动绑定"),
    CUSTOMER(2, "用户手动"),
    SMART(3, "只能合集自动收录");

    private static final Map<Integer, EntityCollectionTypeEnum> DICT = new HashMap<Integer, EntityCollectionTypeEnum>();
    public static final Map<String, EntityCollectionTypeEnum> VALUES_MAP = new HashMap<String, EntityCollectionTypeEnum>();

    private Integer type;

    private String message;

    static {

        for (EntityCollectionTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    private EntityCollectionTypeEnum(Integer type, String message) {
        this.type = type;
        this.message = message;
    }

    public static EntityCollectionTypeEnum parse(Integer type) {

        EntityCollectionTypeEnum found = DICT.get(type);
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
