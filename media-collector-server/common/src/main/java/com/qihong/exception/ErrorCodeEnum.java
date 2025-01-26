package com.qihong.exception;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public enum ErrorCodeEnum {

    FAILED(111111, "服务");


    private static final Map<Integer, ErrorCodeEnum> DICT = new HashMap<>();
    public static final Map<String, ErrorCodeEnum> VALUES_MAP = new HashMap<>();

    private Integer code = null;
    private String message = null;

    static {
        for (ErrorCodeEnum item : values()) {
            DICT.put(item.code, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    ErrorCodeEnum(Integer value, String message) {
        this.code = value;
        this.message = message;
    }

    public static ErrorCodeEnum parse(Integer value) {
        ErrorCodeEnum found = DICT.get(value);
        if (found == null) {
            log.error("未知的值:{}", value);
            throw new ServiceException(40002, "错误的值");
        }
        return found;

    }

    public static ErrorCodeEnum parseByDisplayName(String value) {

        try {
            ErrorCodeEnum found = VALUES_MAP.get(value);

            return found;

        } catch (NullPointerException ex) {
            log.error("Failed to parse the value: " + value, ex);
            return null;
        }
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}

