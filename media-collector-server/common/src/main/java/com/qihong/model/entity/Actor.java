package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.SelectItem;
import com.qihong.service.api.WebScraperActorVO;
import com.qihong.utils.BeanUtils;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName actor
 */
@TableName(value = "actor")
@Data
public class Actor implements Serializable, SelectItem<Integer> {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 类型
     * @see MovieScraperTypeEnum#getType()
     */
    private Integer scraperType;

    @JsonIgnore
    public MovieScraperTypeEnum getScraperTypeEnum() {
        return MovieScraperTypeEnum.parse(scraperType);
    }


    /**
     * 第三方id
     */
    private Integer tmdbId;

    /**
     * 原名
     */
    private String originalName;
    /**
     * 出生地
     */
    private String placeOfBirth;

    /**
     * 姓名
     */
    private String name;
    /**
     * 日语读音
     */
    private String nameReading;
    /**
     * 是否需要下载头像
     */
    private Integer needDownloadThumb;
    /**
     * 照片版本
     */
    private Integer thumbVersion;
    /**
     * 头像数据id
     */
    private String thumbResourceUuid;
    /**
     * 头像地址
     */
    private String thumbUrl;

    @TableField(exist = false)
    private String libraryIds;
    /**
     * 第三方id
     */
    private String thirdId;

    private Integer dmmId;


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
     * 星座
     */
    private String constellation;
    /**
     * 血型
     */
    private String blood;
    /**
     * 臀围
     */
    private Integer hips;

    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    @TableField(exist = false)
    private String role;

    @TableField(exist = false)
    private Integer movieAmount;

    @TableField(exist = false)
    private Double userRate;

    @TableField(exist = false)
    private Double userAvgRate;


    /**
     * 额外的参数
     */
    @TableField(exist = false)
    private Object extendProperty;

    @TableField(exist = false)
    private String extendPropertyType;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    public static Actor from(WebScraperActorVO webScraperActorVO) {
        Actor actor = BeanUtils.copy(webScraperActorVO, Actor.class);
        actor.setName(StringUtils.trim(webScraperActorVO.getName()));
        if (!StringUtils.isEmpty(webScraperActorVO.getUrl())) {
            actor.setThumbUrl(webScraperActorVO.getUrl());
        }
        actor.setRole(StringUtils.isEmpty(webScraperActorVO.getRole()) ? "cast" : StringUtils.trim(webScraperActorVO.getRole()));
        return actor;

    }


    public static Actor from(String name) {
        Actor actor = new Actor();
        actor.setName(StringUtils.trim(name));

        return actor;
    }

    @Override
    public String getItemLabel() {
        return name;
    }

    @Override
    public Integer getItemId() {
        return id;
    }
}
