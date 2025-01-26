package com.qihong.model.enums;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;


public enum SubtitleTypeEnum {

    ASS(1, "ass"),
    SRT(2, "srt"),
    VTT(3, "vtt");

    private final static Logger logger = LoggerFactory.getLogger(SubtitleTypeEnum.class);
    private static final Map<Integer, SubtitleTypeEnum> DICT = new HashMap<Integer, SubtitleTypeEnum>();
    public static final Map<String, SubtitleTypeEnum> VALUES_MAP = new HashMap<String, SubtitleTypeEnum>();

    public Integer type = null;
    public String tail = null;

    static {

        for (SubtitleTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.tail, item);
        }
    }

    SubtitleTypeEnum(Integer type, String tail) {
        this.type = type;
        this.tail = tail;
    }

    public static SubtitleTypeEnum parse(Integer type) {

        try {
            SubtitleTypeEnum found = DICT.get(type);

            return found;

        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + type, ex);
            return null;
        }
    }

    public static SubtitleTypeEnum parseByMessage(String type) {

        try {
            return VALUES_MAP.get(type);
        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + type, ex);
            return null;
        }
    }


    public Integer getType() {
        return type;
    }
}
