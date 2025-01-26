package com.qihong.model.enums.orderType;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public enum MovieOrderTypeEnum {
    Title("title", false, "标题", "`movie`.title"),
    Year("year", false, "年份", "`movie`.year"),
    Premiered("premiered", false, "首映", "`movie`.premiered"),
    Matched("matched", false, "已匹配", "`movie`.matched"),
    UserRate("userRate", false, "用户评价", "`user_entity`.rate"),
    UserAvgRate("userAvgRate", false, "用户综合评价", "( SELECT avg(`u2`.rate) FROM `user_entity` u2 WHERE  `movie`.library_id=`u2`.library_id and `movie`.id=`u2`.entity_id and `u2`.type=1)"),
    LastViewTime("lastViewTime", false, "最近观看", "`user_entity`.last_view_time"),
    TmdbRate("tmdbRate", false, "tmdb评分", "`movie`.tmdb_rate"),
    ImdbRate("imdbRate", false, "imdb评分", "`movie`.imdb_rate"),
    Fc2Rate("fc2Rate", true, "fc2评分", "`movie`.fc2_rate"),
    DoubanRate("doubanRate", false, "豆瓣评分", "`movie`.douban_rate"),
    DmmRate("dmmRate", true, "DMM评分", "`movie`.dmm_rate"),
    Duration("duration", false, "时长", "( SELECT `movie_file`.`runtime` FROM `movie_file` WHERE `movie_file`.`movie_id` = `movie`.`id` AND `movie_file`.`type` = 0 limit 1)"),
    PlayAmount("playAmount", false, "播放次数", "( SELECT count(1) FROM `view_log` WHERE `view_log`.`movie_id` = `movie`.`id` and `view_log`.user_id=#{param.userId} )"),
    ViewedPercent("viewedPercent", false, "进度", "`user_entity`.viewed_percent"),
    MovieSize("movieSize", false, "影片大小", "( SELECT `movie_file`.`file_size` FROM `movie_file` WHERE `movie_file`.`movie_id` = `movie`.`id` AND `movie_file`.`type` = 0 limit 1)"),
    Resolution("resolution", false, "分辨率", "( SELECT `video_info`.`width` FROM `video_info`  WHERE `video_info`.`movie_id` = `movie`.`id` limit 1)"),
    BitRate("bitRate", false, "比特率", "( SELECT `video_info`.`BIT_RATE` FROM `video_info`  WHERE `video_info`.`movie_id` = `movie`.`id` limit 1)"),
    FrameRate("frameRate", false, "帧率", "( SELECT `video_info`.`FRAME_RATE` FROM `video_info`  WHERE `video_info`.`movie_id` = `movie`.`id`  limit 1)"),
    CreateTime("createTime", false, "添加时间", "`movie`.create_time"),
    UpdateTime("updateTime", false, "更新时间", "`movie`.update_time");

    private final static Logger logger = LoggerFactory.getLogger(MovieOrderTypeEnum.class);
    private static final Map<String, MovieOrderTypeEnum> DICT = new HashMap<>();
    public static final Map<String, MovieOrderTypeEnum> VALUES_MAP = new HashMap<>();

    public String type;
    public Boolean nsfw;
    public String message;
    public String sql;

    static {

        for (MovieOrderTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    MovieOrderTypeEnum(String value, Boolean nsfw, String message, String sql) {
        this.type = value;
        this.nsfw = nsfw;
        this.message = message;
        this.sql = sql;
    }

    public static MovieOrderTypeEnum parse(String type) {

        try {
            MovieOrderTypeEnum found = DICT.get(type);

            return found;

        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + type, ex);
            return null;
        }
    }

    public static MovieOrderTypeEnum parseByMessage(String message) {

        try {
            MovieOrderTypeEnum found = VALUES_MAP.get(message);
            return found;
        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + message, ex);

            return null;
        }
    }


}
