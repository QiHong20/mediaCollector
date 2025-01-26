package com.qihong.model.enums;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 *
 */
@Slf4j
public enum UserEntityTypeEnum {
    MOVIE(1, "影片"),
    MOVIE_FILE(2, "影片文件"),
    TV(3, "电视剧"),
    TV_SEASON(4, "电视剧季"),
    TV_EPISODE(5, "电视剧集"),
    PARENT_CARTOON(6, "父漫画"),
    CARTOON(7, "漫画"),
    COLLECTION(8, "合集"),
    /**
     * 演员
     */
    ACTOR(9, "演员");


    private static final Map<Integer, UserEntityTypeEnum> DICT = new HashMap<>();
    public static final Map<String, UserEntityTypeEnum> VALUES_MAP = new HashMap<>();
    /**
     * 类型
     */
    public final Integer type;

    public final String message;

    static {

        for (UserEntityTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    UserEntityTypeEnum(Integer type, String message) {
        this.type = type;
        this.message = message;
    }

    public static UserEntityTypeEnum parse(Integer type) {

        UserEntityTypeEnum found = DICT.get(type);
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
