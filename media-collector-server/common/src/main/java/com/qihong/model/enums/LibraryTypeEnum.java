package com.qihong.model.enums;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 *
 */
@Slf4j
public enum LibraryTypeEnum {

    MOVIE(1, "电影"),
    CARTOON(2, "漫画"),
    CARTOON_PAGE(22, "漫画页"),
    TV(3, "电视剧"),
    MUSIC(4, "音乐");

    private static final Map<Integer, LibraryTypeEnum> DICT = new HashMap<>();
    public static final Map<String, LibraryTypeEnum> VALUES_MAP = new HashMap<>();

    private Integer type = null;
    private String message = null;

    static {

        for (LibraryTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    LibraryTypeEnum(Integer value, String message) {
        this.type = value;
        this.message = message;
    }

    public static LibraryTypeEnum parse(Integer type) {
        LibraryTypeEnum found = DICT.get(type);
        if (found == null) {
            throw new RuntimeException("未知的文件类型");
        }
        return found;
    }

    public static LibraryTypeEnum parseByMessage(String message) {

        try {
            LibraryTypeEnum found = VALUES_MAP.get(message);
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
