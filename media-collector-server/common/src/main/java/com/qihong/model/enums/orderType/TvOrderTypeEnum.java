package com.qihong.model.enums.orderType;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public enum TvOrderTypeEnum {
    Title("title", false, "标题", "`tv`.title"),
    Year("year", false, "年份", "`tv`.year"),
    Premiered("premiered", false, "首映", "`tv`.premiered"),
    Matched("matched", false, "已匹配", "`tv`.matched"),
    UserAvgRate("userAvgRate", false, "用户综合评价", "( SELECT avg(`u2`.rate) FROM `user_entity` u2 WHERE  `tv`.library_id=`u2`.library_id and `tv`.id=`u2`.entity_id and `u2`.type=3)"),
    UserRate("userRate", false, "用户评价", "`user_entity`.rate"),
    LastViewTime("lastViewTime", false, "最近观看", "`user_entity`.last_view_time"),
    TmdbRate("tmdbRate", false, "tmdb评分", "`tv`.tmdb_rate"),
    ImdbRate("imdbRate", false, "imdb评分", "`tv`.imdb_rate"),
    DoubanRate("doubanRate", false, "豆瓣评分", "`tv`.douban_rate"),
    CreateTime("createTime", false, "添加时间", "`tv`.create_time"),
    UpdateTime("updateTime", false, "更新时间", "`tv`.update_time");

    private final static Logger logger = LoggerFactory.getLogger(TvOrderTypeEnum.class);
    private static final Map<String, TvOrderTypeEnum> DICT = new HashMap<>();
    public static final Map<String, TvOrderTypeEnum> VALUES_MAP = new HashMap<>();

    public String type;
    public Boolean nsfw;
    public String message;
    public String sql;

    static {

        for (TvOrderTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    private TvOrderTypeEnum(String value, Boolean nsfw, String message, String sql) {
        this.type = value;
        this.nsfw = nsfw;
        this.message = message;
        this.sql = sql;
    }

    public static TvOrderTypeEnum parse(String type) {

        try {
            TvOrderTypeEnum found = DICT.get(type);

            return found;

        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + type, ex);
            return null;
        }
    }

    public static TvOrderTypeEnum parseByMessage(String message) {

        try {
            TvOrderTypeEnum found = VALUES_MAP.get(message);
            return found;
        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + message, ex);

            return null;
        }
    }


}
