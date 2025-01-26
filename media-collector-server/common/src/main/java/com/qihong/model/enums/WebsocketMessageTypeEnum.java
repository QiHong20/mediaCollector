package com.qihong.model.enums;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public enum WebsocketMessageTypeEnum {
    SYSTEM_MEMORY(0, "服务器内存消息");
    private final static Logger logger = LoggerFactory.getLogger(WebsocketMessageTypeEnum.class);
    private static final Map<Integer, WebsocketMessageTypeEnum> DICT = new HashMap<Integer, WebsocketMessageTypeEnum>();
    public static final Map<String, WebsocketMessageTypeEnum> VALUES_MAP = new HashMap<String, WebsocketMessageTypeEnum>();

    private Integer type = null;
    private String message = null;

    static {

        for (WebsocketMessageTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    private WebsocketMessageTypeEnum(Integer value, String message) {
        this.type = value;
        this.message = message;
    }

    public static WebsocketMessageTypeEnum parse(Integer type) {

        try {
            WebsocketMessageTypeEnum found = DICT.get(type);

            return found;

        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + type, ex);
            return null;
        }
    }

    public static WebsocketMessageTypeEnum parseByMessage(String message) {

        try {
            WebsocketMessageTypeEnum found = VALUES_MAP.get(message);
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
