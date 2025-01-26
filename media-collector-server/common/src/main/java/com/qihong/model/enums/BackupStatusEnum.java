package com.qihong.model.enums;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 *
 */
@Slf4j
public enum BackupStatusEnum {

    NO(0, "无操作"),
    BACKUPING(1, "正在备份"),
    BACKUP_SUCCESS(2, "已备份"),
    BACKUP_FAILED(3, "备份失败");

    private static final Map<Integer, BackupStatusEnum> DICT = new HashMap<>();
    public static final Map<String, BackupStatusEnum> VALUES_MAP = new HashMap<>();

    private Integer type = null;
    private String message = null;

    static {

        for (BackupStatusEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    BackupStatusEnum(Integer value, String message) {
        this.type = value;
        this.message = message;
    }

    public static BackupStatusEnum parse(Integer type) {
        BackupStatusEnum found = DICT.get(type);
        if (found == null) {
            throw new RuntimeException("未知的文件类型");
        }
        return found;
    }

    public static BackupStatusEnum parseByMessage(String message) {

        try {
            BackupStatusEnum found = VALUES_MAP.get(message);
            return found;
        } catch (NullPointerException ex) {
            log.debug("Failed to parse the value: " + message, ex);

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
