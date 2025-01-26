package com.qihong.model.enums;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 *
 */
@Slf4j
public enum ResourceSourceTypeEnum {
    MOVIE_FILE(1, "影片文件"),
    ACTOR(2, "演员头像"),
    COLLECTION(3, "收藏略缩图"),
    MOVIE_PREVIEW(4, "预览图"),
    MOVIE_PRODUCER(5, "制作商logo"),
    MUSIC_FILE(6, "音乐文件"),

    UNKNOWN(999, "未知");

    private static final Map<Integer, ResourceSourceTypeEnum> DICT = new HashMap<Integer, ResourceSourceTypeEnum>();
    public static final Map<String, ResourceSourceTypeEnum> VALUES_MAP = new HashMap<String, ResourceSourceTypeEnum>();

    private Integer type;

    private String message;

    static {

        for (ResourceSourceTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    private ResourceSourceTypeEnum(Integer type, String message) {
        this.type = type;
        this.message = message;
    }

    public static ResourceSourceTypeEnum parse(Integer type) {
        if (type == null) {
            return UNKNOWN;
        }
        ResourceSourceTypeEnum found = DICT.get(type);
        if (found == null) {
            return UNKNOWN;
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
