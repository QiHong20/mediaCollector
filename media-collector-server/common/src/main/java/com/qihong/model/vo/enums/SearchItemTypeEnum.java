package com.qihong.model.vo.enums;

import lombok.Getter;

@Getter
public
enum SearchItemTypeEnum {
    /**
     * 类别
     */
    GENRE(1),
    /**
     * 集合
     */
    COLLECTION(2),
    /**
     * 电影
     */
    MOVIE(3),
    /**
     * 电视剧
     */
    TV(4),
    /**
     * 电视剧集
     */
    TV_EPISODE(5),
    /**
     * 漫画
     */
    CARTOON(6),
    /**
     * 标签
     */
    TAG(7),
    /**
     * 作者
     */
    AUTHOR(8),
    /**
     * 演员
     */
    ACTOR(9);
    private final Integer type;

    SearchItemTypeEnum(Integer type) {
        this.type = type;
    }

}
