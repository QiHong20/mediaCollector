package com.qihong.model.enums;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public enum EntitySimilarityTypeEnum {
    /**
     * 属性
     */
    PROPERTY(1, "属性"),
    /**
     * 名称
     */
    NAME(2, "名称");
    private final static Logger logger = LoggerFactory.getLogger(EntitySimilarityTypeEnum.class);
    private static final Map<Integer, EntitySimilarityTypeEnum> DICT = new HashMap<Integer, EntitySimilarityTypeEnum>();
    public static final Map<String, EntitySimilarityTypeEnum> VALUES_MAP = new HashMap<String, EntitySimilarityTypeEnum>();

    private Integer type = null;
    private String message = null;

    static {

        for (EntitySimilarityTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    private EntitySimilarityTypeEnum(Integer value, String message) {
        this.type = value;
        this.message = message;
    }

    public static EntitySimilarityTypeEnum parse(Integer type) {

        try {
            EntitySimilarityTypeEnum found = DICT.get(type);

            return found;

        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + type, ex);
            return null;
        }
    }

    public static EntitySimilarityTypeEnum parseByMessage(String message) {

        try {
            EntitySimilarityTypeEnum found = VALUES_MAP.get(message);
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
