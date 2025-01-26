package com.qihong.model.enums;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 *
 */
@Slf4j

public enum MovieScraperTypeEnum {
    DMM(77, true, true, "DMM"),
    JAVLIBRARY(0, true, true, "javlibrary"),
    JAVBUS(1, true, true, "javbus"),
    JAVMOO(2, true, true, "javMoo"),
    JAVSOX(3, true, true, "javSox"),
    Getchu(4, true, true, "Getchu"),

    Fc2ContentsMarket(5, true, true, "Fc2ContentsMarket"),
    Douban(6, false, false, "豆瓣"),

    DMM_DVD(7, true, false, "DMM_DVD"),
    DMM_ANIMATE(8, true, false, "DMM_ANIMATE"),
    DMM_RENTAL(9, true,false,  "DMM_RENTAL"),
    DMM_DOUJIN(10, true, false, "DMM_DOUJIN"),
    DMM_MONO_DOUJIN(12, true, false, "DMM_MONO_DOUJIN"),
    DMM_DIGITAL_ANIMATE(13, true,false,  "DMM_DIGITAL_ANIMATE"),
    DMM_DIGITAL_VIDEO(14, true, false, "DMM_DIGITAL_VIDEO"),
    DMM_MonthlyAnimech(15, true, false, "DMM_MONTHLY_ANIMECH"),

    TMDB(11, false, true, "themoviedb.org");

    private static final Map<Integer, MovieScraperTypeEnum> DICT = new HashMap<Integer, MovieScraperTypeEnum>();
    public static final Map<String, MovieScraperTypeEnum> VALUES_MAP = new HashMap<String, MovieScraperTypeEnum>();

    private Integer type;

    private Boolean nsfw;
    /**
     * 是否可以刮削
     */
    private Boolean canScraper;
    private String message;


    static {

        for (MovieScraperTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    MovieScraperTypeEnum(Integer type, Boolean nsfw,Boolean canScraper, String message) {
        this.type = type;
        this.nsfw = nsfw;
        this.canScraper = canScraper;
        this.message = message;
    }

    public static MovieScraperTypeEnum parse(Integer type) {
        MovieScraperTypeEnum found = DICT.get(type);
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

    public Boolean canScraper() {
        return canScraper;
    }

    public String getMessage() {
        return message;
    }
}
