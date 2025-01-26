package com.qihong.model.enums;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * 电影类别美剧
 */
public enum MovieGenreTypeEnum {

    动作(28, "动作"),
    冒险(12, "冒险"),
    动画(16, "动画"),
    喜剧(35, "喜剧"),
    犯罪(80, "犯罪"),
    纪录(99, "纪录"),
    剧情(18, "剧情"),
    家庭(10751, "家庭"),
    奇幻(14, "奇幻"),
    历史(36, "历史"),
    恐怖(27, "恐怖"),
    音乐(10402, "音乐"),
    悬疑(9648, "悬疑"),
    爱情(10749, "爱情"),
    科幻(878, "科幻"),
    电视电影(10770, "电视电影"),
    惊悚(53, "惊悚"),
    战争(10752, "战争"),
    西部(37, "西部");
    private final static Logger logger = LoggerFactory.getLogger(MovieGenreTypeEnum.class);
    private static final Map<Integer, MovieGenreTypeEnum> DICT = new HashMap<Integer, MovieGenreTypeEnum>();
    public static final Map<String, MovieGenreTypeEnum> VALUES_MAP = new HashMap<String, MovieGenreTypeEnum>();

    private Integer type = null;
    private String message = null;

    static {

        for (MovieGenreTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    private MovieGenreTypeEnum(Integer value, String message) {
        this.type = value;
        this.message = message;
    }

    public static MovieGenreTypeEnum parse(Integer type) {

        try {
            MovieGenreTypeEnum found = DICT.get(type);

            return found;

        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + type, ex);
            return null;
        }
    }

    public static MovieGenreTypeEnum parseByMessage(String message) {

        try {
            MovieGenreTypeEnum found = VALUES_MAP.get(message);
            return found;
        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + message, ex);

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
