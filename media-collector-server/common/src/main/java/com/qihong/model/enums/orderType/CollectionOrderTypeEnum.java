package com.qihong.model.enums.orderType;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public enum CollectionOrderTypeEnum {
    Title("title", "标题", "`collections`.name"),
    Amount("amount", "数量", "`collections`.movie_amount"),
    UserRate("userRate", "用户评价", "`user_entity`.rate"),
    CreateTime("createTime", "添加时间", "`collections`.create_time"),
    UpdateTime("updateTime", "更新时间", "`collections`.update_time");


    private static final Map<String, CollectionOrderTypeEnum> DICT = new HashMap<>();
    public static final Map<String, CollectionOrderTypeEnum> VALUES_MAP = new HashMap<>();

    public String type = null;
    public String message = null;
    public String sql = null;

    static {

        for (CollectionOrderTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    private CollectionOrderTypeEnum(String value, String message, String sql) {
        this.type = value;
        this.message = message;
        this.sql = sql;
    }

    public static CollectionOrderTypeEnum parse(String type) {

        try {
            CollectionOrderTypeEnum found = DICT.get(type);

            return found;

        } catch (NullPointerException ex) {
            log.debug("Failed to parse the value: " + type, ex);
            return null;
        }
    }

    public static CollectionOrderTypeEnum parseByMessage(String message) {

        try {
            CollectionOrderTypeEnum found = VALUES_MAP.get(message);
            return found;
        } catch (NullPointerException ex) {
            log.debug("Failed to parse the value: " + message, ex);

            return null;
        }
    }


}
