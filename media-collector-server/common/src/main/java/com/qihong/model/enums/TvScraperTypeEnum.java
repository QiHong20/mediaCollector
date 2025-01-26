package com.qihong.model.enums;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 *
 */
@Slf4j

public enum TvScraperTypeEnum {
    TVDB(1, false, "thetvdb.com"),
    TMDB(2, false, "thetmdb.com");

    private static final Map<Integer, TvScraperTypeEnum> DICT = new HashMap<Integer, TvScraperTypeEnum>();
    public static final Map<String, TvScraperTypeEnum> VALUES_MAP = new HashMap<String, TvScraperTypeEnum>();

    private Integer type;

    private Boolean nsfw;
    private String message;

    static {

        for (TvScraperTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    private TvScraperTypeEnum(Integer type, Boolean nsfw, String message) {
        this.type = type;
        this.nsfw = nsfw;
        this.message = message;
    }

    public static TvScraperTypeEnum parse(Integer type) {
        TvScraperTypeEnum found = DICT.get(type);
        if (found == null) {
            throw new RuntimeException("未知的刮削类型");
        }
        return found;
    }


    public Integer getType() {
        return type;
    }

    public Boolean isNsfw() {
        return nsfw;
    }

    public String getMessage() {
        return message;
    }
}
