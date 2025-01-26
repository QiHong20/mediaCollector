package com.qihong.model.enums;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 *
 */
@Slf4j
public enum UserFavoriteTypeEnum {
    MOVIE(1, "影片"),
    CARTOON(2, "漫画"),
    CARTOON_PAGE(3, "漫画page"),
    PREVIEW(4, "视频预览");

    private static final Map<Integer, UserFavoriteTypeEnum> DICT = new HashMap<Integer, UserFavoriteTypeEnum>();
    public static final Map<String, UserFavoriteTypeEnum> VALUES_MAP = new HashMap<String, UserFavoriteTypeEnum>();

    private Integer type;

    private String message;

    static {

        for (UserFavoriteTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    private UserFavoriteTypeEnum(Integer type, String message) {
        this.type = type;
        this.message = message;
    }

    public static UserFavoriteTypeEnum parse(Integer type) {

        UserFavoriteTypeEnum found = DICT.get(type);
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
