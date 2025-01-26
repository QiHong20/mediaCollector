package com.qihong.model.enums;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public enum BackupFileTypeEnum {
    /**
     * 视频文件
     */
    MOVIE_FILE(1, "视频文件"),

    /**
     * 漫画
     */
    CARTOON(2, "漫画"),
    /**
     * 海报
     */
    CARTOON_PAGE(3, "漫画页面"),

    PREVIEW_SET_ZIP(91, "预览图集合zip"),
    PREVIEW_VIDEO_SET_ZIP(90, "预览视频集合zip");

    private final static Logger logger = LoggerFactory.getLogger(BackupFileTypeEnum.class);
    private static final Map<Integer, BackupFileTypeEnum> DICT = new HashMap<Integer, BackupFileTypeEnum>();
    public static final Map<String, BackupFileTypeEnum> VALUES_MAP = new HashMap<String, BackupFileTypeEnum>();

    private Integer type = null;
    private String message = null;

    static {

        for (BackupFileTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }

    }


    BackupFileTypeEnum(Integer value, String message) {
        this.type = value;
        this.message = message;
    }

    public static BackupFileTypeEnum parse(Integer type) {
        BackupFileTypeEnum found = DICT.get(type);
        if (found == null) {
            logger.error("未知的文件类型");
            throw new RuntimeException("未知的文件类型");
        }
        return found;
    }

    public static BackupFileTypeEnum parseByMessage(String message) {

        try {
            BackupFileTypeEnum found = VALUES_MAP.get(message);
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
