package com.qihong.model.enums;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 *
 */
@Slf4j
public enum CartoonScraperTypeEnum {
    JMTT(1, true, "禁漫天堂"),
    E_HENTAIL(2, true, "e-hentai"),
    N_HENTAIL(3, true, "n-hentai");

    private static final Map<Integer, CartoonScraperTypeEnum> DICT = new HashMap<Integer, CartoonScraperTypeEnum>();
    public static final Map<String, CartoonScraperTypeEnum> VALUES_MAP = new HashMap<String, CartoonScraperTypeEnum>();

    private Integer type;

    private Boolean nsfw;
    private String message;

    static {

        for (CartoonScraperTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

     CartoonScraperTypeEnum(Integer type, Boolean nsfw, String message) {
         this.type = type;
         this.nsfw = nsfw;
         this.message = message;
     }

    public static CartoonScraperTypeEnum parse(Integer type) {

        CartoonScraperTypeEnum found = DICT.get(type);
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
