package com.qihong.model.enums;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 *
 */
@Slf4j
public enum ResourceTypeEnum {
    DB(1, "数据库"),
    LOCAL(2, "本地");

    private static final Map<Integer, ResourceTypeEnum> DICT = new HashMap<Integer, ResourceTypeEnum>();
    public static final Map<String, ResourceTypeEnum> VALUES_MAP = new HashMap<String, ResourceTypeEnum>();

    private Integer type;

    private String message;

    static {

        for (ResourceTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    private ResourceTypeEnum(Integer type, String message) {
        this.type = type;
        this.message = message;
    }

    public static ResourceTypeEnum parse(Integer type) {
        ResourceTypeEnum found = DICT.get(type);
        return found;

    }


    public Integer getType() {
        return type;
    }


    public String getMessage() {
        return message;
    }
}
