package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName tv_actor
 */
@TableName(value = "tv_actor")
@Data
public class TvActor implements Serializable {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 电视剧id
     */
    private Integer tvId;

    private Integer libraryId;

    /**
     * 季id
     */
    private Integer tvSeasonId;
    /**
     * 集id
     */
    private Integer tvEpisodeId;

    /**
     * 演员id
     */
    private Integer actorId;

    /**
     * 角色
     */
    private String role;

    private Integer sort;

    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;


    @TableField(exist = false)
    private String type;

    @TableField(exist = false)
    private String thumbUrl;


    @TableField(exist = false)
    private String thumbResourceUuid;

    @TableField(exist = false)
    private String name;

    @TableField(exist = false)
    private String deathday;
    @TableField(exist = false)
    private String birthday;
    @TableField(exist = false)
    private String sex;
    @TableField(exist = false)
    private String plot;
    @TableField(exist = false)
    private String alias;

    @TableField(exist = false)
    private Integer tmdbId;

    /**
     * 原名
     */
    @TableField(exist = false)
    private String originalName;


    /**
     * 出生地
     */
    @TableField(exist = false)
    private String placeOfBirth;

    /**
     * 爱好
     */
    @TableField(exist = false)
    private String hobby;
    /**
     * 身高
     */
    @TableField(exist = false)
    private Integer height;
    /**
     * 罩杯
     */
    @TableField(exist = false)
    private String cup;
    /**
     * 胸围
     */
    @TableField(exist = false)
    private Integer bust;
    /**
     * 腰围
     */
    @TableField(exist = false)
    private Integer waist;
    /**
     * 臀围
     */
    @TableField(exist = false)
    private Integer hips;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
