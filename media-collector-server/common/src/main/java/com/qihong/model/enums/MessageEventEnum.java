package com.qihong.model.enums;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;


@Slf4j
public enum MessageEventEnum {

    RefreshEntity("refreshInfo", "刷新信息"),
    DeleteEntity("deleteEntity", "删除实体"),
    AddEntity("addEntity", "添加实体"),
    Resource("resource", "资源"),
    Task("task", "任务"),
    DownloadTask("downloadTask", "下载任务"),
    DownloadTaskPeer("downloadTaskPeer", "下载任务peer节点消息"),
    Log("log", "日志"),
    Message("message", "消息");


    private static final Map<String, MessageEventEnum> DICT = new HashMap<String, MessageEventEnum>();
    public static final Map<String, MessageEventEnum> VALUES_MAP = new HashMap<String, MessageEventEnum>();

    private String event = null;
    private String message = null;

    static {

        for (MessageEventEnum item : values()) {
            DICT.put(item.event, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    private MessageEventEnum(String value, String message) {
        this.event = value;
        this.message = message;
    }

    public static MessageEventEnum parse(String type) {

        try {
            MessageEventEnum found = DICT.get(type);
            return found;

        } catch (NullPointerException ex) {
            log.debug("Failed to parse the value: " + type, ex);
            return null;
        }
    }

    public static MessageEventEnum parseByMessage(String message) {

        try {
            MessageEventEnum found = VALUES_MAP.get(message);
            return found;
        } catch (NullPointerException ex) {
            log.debug("Failed to parse the value: " + message, ex);
            return null;
        }
    }

    public String getType() {
        return event;
    }

}
