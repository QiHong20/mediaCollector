package com.qihong.model.enums;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public enum MagnetDownloadTaskStatusEnum {
    /**
     * 等待中
     */
    WAITING(0, "等待中"),
    /**
     * 下载中
     */
    DOWNLOADING(1, "下载中"),
    /**
     * 已完成
     */
    FINISHED(2, "已完成"),
    /**
     * 已暂停
     */
    PAUSE(3, "已暂停"),
    /**
     * 做种中
     */
    SEEDING(4, "做种中"),
    /**
     * 失败
     */
    FAILED(5, "失败");


    private final static Logger logger = LoggerFactory.getLogger(MagnetDownloadTaskStatusEnum.class);
    private static final Map<Integer, MagnetDownloadTaskStatusEnum> DICT = new HashMap<Integer, MagnetDownloadTaskStatusEnum>();

    private Integer type = null;
    private String message = null;

    static {

        for (MagnetDownloadTaskStatusEnum item : values()) {
            DICT.put(item.type, item);
        }

    }


    MagnetDownloadTaskStatusEnum(Integer value, String message) {
        this.type = value;
        this.message = message;
    }

    public static MagnetDownloadTaskStatusEnum parse(Integer type) {
        MagnetDownloadTaskStatusEnum found = DICT.get(type);
        if (found == null) {
            logger.error("未知的状态");
            throw new RuntimeException("未知的状态");
        }
        return found;
    }


    public Integer getType() {
        return type;
    }


    public String getMessage() {
        return message;
    }
}
