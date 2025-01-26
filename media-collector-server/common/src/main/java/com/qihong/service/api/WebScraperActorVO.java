package com.qihong.service.api;

import lombok.Data;

@Data
public class WebScraperActorVO {
    /**
     * 姓名
     */
    private String name;

    private String nameReading;
    /**
     * 原名
     */
    private String originalName;
    /**
     * 角色
     */
    private String role;
    /**
     * 图片url
     */
    private String url;
    /**
     * 第三方角色id
     */
    private String thirdId;

    private String deathday;

    private String birthday;

    private String sex;
    private String plot;

    private String alias;
    /**
     * 爱好
     */
    private String hobby;
    /**
     * 身高
     */
    private Integer height;
    /**
     * 罩杯
     */
    private String cup;
    /**
     * 胸围
     */
    private Integer bust;
    /**
     * 腰围
     */
    private Integer waist;

    /**
     * 血型
     */
    private String blood;

    /**
     * 星座
     */
    private String constellation;
    /**
     * 臀围
     */
    private Integer hips;

    /**
     * 出生地
     */
    private String placeOfBirth;

}
