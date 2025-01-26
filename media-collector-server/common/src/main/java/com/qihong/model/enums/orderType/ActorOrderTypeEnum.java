package com.qihong.model.enums.orderType;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public enum ActorOrderTypeEnum {
    Name("name", false, "姓名", "`actor`.name"),
    Year("year", false, "年龄", "`actor`.birthday"),
    PlaceOfBirth("placeOfBirth", false, "出生地", "`actor`.place_of_birth"),
    MovieAmount("movieAmount", false, "参演数量", "( select count(1) FROM `movie_actor` WHERE `movie_actor`.`actor_id` = `actor`.`id` and `movie_actor`.library_id=#{param.libraryId}  )"),
    UserRate("userRate", false, "用户评价", "`user_entity`.rate"),
    UserAvgRate("userAvgRate", false, "用户综合评价", "( SELECT avg(`u2`.rate) FROM `user_entity` u2 WHERE `actor`.id=`u2`.entity_id and `u2`.type=9)"),
    Cup("cup", true, "罩杯", "`actor`.cup"),
    Bust("bust", true, "胸围", "`actor`.bust"),
    Waist("waist", true, "腰围", "`actor`.waist"),
    Hips("hips", true, "臀围", "`actor`.hips"),
    CreateTime("createTime", false, "添加时间", "`actor`.create_time"),
    UpdateTime("updateTime", false, "更新时间", "`actor`.update_time");
    private final static Logger logger = LoggerFactory.getLogger(ActorOrderTypeEnum.class);
    private static final Map<String, ActorOrderTypeEnum> DICT = new HashMap<>();
    public static final Map<String, ActorOrderTypeEnum> VALUES_MAP = new HashMap<>();

    public final String type;
    public final Boolean nsfw;
    public final String message;
    public final String sql;

    static {

        for (ActorOrderTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    ActorOrderTypeEnum(String value, Boolean nsfw, String message, String sql) {
        this.type = value;
        this.nsfw = nsfw;
        this.message = message;
        this.sql = sql;
    }

    public static ActorOrderTypeEnum parse(String type) {

        try {
            ActorOrderTypeEnum found = DICT.get(type);

            return found;

        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + type, ex);
            return null;
        }
    }

    public static ActorOrderTypeEnum parseByMessage(String message) {

        try {
            ActorOrderTypeEnum found = VALUES_MAP.get(message);
            return found;
        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + message, ex);

            return null;
        }
    }


}
