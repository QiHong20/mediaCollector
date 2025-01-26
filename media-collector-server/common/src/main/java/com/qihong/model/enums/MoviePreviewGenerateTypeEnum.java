package com.qihong.model.enums;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * 预览图生成规则
 */
public enum MoviePreviewGenerateTypeEnum {
    /**
     * 随机生成
     */
    RANDOM(0, "随机生成"),
    /**
     * 平均步长
     */
    AVG_STEP(1, "平均步长");

    private final static Logger logger = LoggerFactory.getLogger(MoviePreviewGenerateTypeEnum.class);
    private static final Map<Integer, MoviePreviewGenerateTypeEnum> DICT = new HashMap<Integer, MoviePreviewGenerateTypeEnum>();
    public static final Map<String, MoviePreviewGenerateTypeEnum> VALUES_MAP = new HashMap<String, MoviePreviewGenerateTypeEnum>();

    private Integer type = null;
    private String message = null;

    static {

        for (MoviePreviewGenerateTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    private MoviePreviewGenerateTypeEnum(Integer value, String message) {
        this.type = value;
        this.message = message;
    }

    public static MoviePreviewGenerateTypeEnum parse(Integer type) {

        try {
            MoviePreviewGenerateTypeEnum found = DICT.get(type);

            return found;

        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + type, ex);
            return null;
        }
    }

    public static MoviePreviewGenerateTypeEnum parseByMessage(String message) {

        try {
            MoviePreviewGenerateTypeEnum found = VALUES_MAP.get(message);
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
