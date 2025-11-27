package com.qihong.model.enums;

import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

@Getter
public enum MovieFileSourceEnum {
    LOCAL(0, "本地"),
    NETWORK(1, "网络刮削"),
    GENERATE(2, "生成"),
    UPLOAD(3, "上传"),
    PART(4, "部分");
    private final static Logger logger = LoggerFactory.getLogger(MovieFileSourceEnum.class);
    private static final Map<Integer, MovieFileSourceEnum> DICT = new HashMap<Integer, MovieFileSourceEnum>();
    public static final Map<String, MovieFileSourceEnum> VALUES_MAP = new HashMap<String, MovieFileSourceEnum>();

    private Integer type = null;
    private String message = null;

    static {

        for (MovieFileSourceEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    MovieFileSourceEnum(Integer type, String message) {
        this.type = type;
        this.message = message;
    }

    public static MovieFileSourceEnum parse(Integer type) {

        try {
            MovieFileSourceEnum found = DICT.get(type);

            return found;

        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + type, ex);
            return null;
        }
    }

    public static MovieFileSourceEnum parseByMessage(String message) {

        try {
            MovieFileSourceEnum found = VALUES_MAP.get(message);
            return found;
        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + message, ex);

            return null;
        }
    }

}
