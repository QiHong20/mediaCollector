package com.qihong.model.enums.orderType;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public enum CartoonOrderTypeEnum {
    Title("title", false, "标题", "`cartoon`.title"),
    Matched("matched", false, "已匹配", "`cartoon`.matched"),
    UserRate("userRate", false, "用户评价", "`user_entity`.rate"),
    Quality("quality", false, "画质", "( select avg(`cartoon_page`.width * `cartoon_page`.height) FROM `cartoon_page` WHERE `cartoon_page`.`cartoon_id` = `cartoon`.`id`  )"),
    UserAvgRate("userAvgRate", false, "用户综合评价", "( SELECT avg(`u2`.rate) FROM `user_entity` u2 WHERE  `cartoon`.library_id=`u2`.library_id and `cartoon`.id=`u2`.entity_id and `u2`.type=7)"),
    LastViewTime("lastViewTime", false, "最近观看", "`user_entity`.last_view_time"),
    PageAmount("pageAmount", false, "页数", "( select count(1) FROM `cartoon_page` WHERE `cartoon_page`.`cartoon_id` = `cartoon`.`id`  )"),
    CartoonSize("cartoonSize", false, "文件大小", "( select sum(`cartoon_page`.file_size) FROM `cartoon_page` WHERE `cartoon_page`.`cartoon_id` = `cartoon`.`id`  )"),
    AuthorAmount("authorAmount", false, "同类作者数量", " ( select  a.amount from ( SELECT count(1) as amount,author_id FROM `cartoon_author` group by author_id)a where  a.author_id=(select author_id from cartoon_author where cartoon_author.cartoon_ID =cartoon.id limit 1 )) "),
    Author("author", false, "作者", " ( select author.name from cartoon_author left join author on author.id=cartoon_author.author_id where cartoon_author.cartoon_id=cartoon.id limit 1) "),
    CreateTime("createTime", false, "添加时间", "`cartoon`.create_time"),
    UpdateTime("updateTime", false, "更新时间", "`cartoon`.update_time");


    private final static Logger logger = LoggerFactory.getLogger(CartoonOrderTypeEnum.class);
    private static final Map<String, CartoonOrderTypeEnum> DICT = new HashMap<>();
    public static final Map<String, CartoonOrderTypeEnum> VALUES_MAP = new HashMap<>();

    public String type = null;
    public Boolean nsfw = null;
    public String message = null;
    public String sql = null;

    static {

        for (CartoonOrderTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
    }

    CartoonOrderTypeEnum(String value, Boolean nsfw, String message, String sql) {
        this.type = value;
        this.nsfw = nsfw;
        this.message = message;
        this.sql = sql;
    }

    public static CartoonOrderTypeEnum parse(String type) {

        try {
            CartoonOrderTypeEnum found = DICT.get(type);

            return found;

        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + type, ex);
            return null;
        }
    }

    public static CartoonOrderTypeEnum parseByMessage(String message) {

        try {
            CartoonOrderTypeEnum found = VALUES_MAP.get(message);
            return found;
        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + message, ex);

            return null;
        }
    }


}
