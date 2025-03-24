package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.qihong.model.enums.BindTypeEnum;
import com.qihong.model.vo.SelectItem;
import lombok.Data;

import java.util.Date;

/**
 * 制作人
 *
 * @TableName tv_producer
 */
@TableName(value = "tv_producer")
@Data
public class TvProducer implements RetainItem, SelectItem<Integer> {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;


    @TableField(exist = false)
    private String name;
    /**
     * 电视剧id
     */
    private Integer tvId;

    /**
     * 季id
     */
    private Integer tvSeasonId;
    /**
     * 集id
     */
    private Integer tvEpisodeId;

    /**
     *
     */
    private Integer producerId;

    /**
     *
     */
    private String role;

    /**
     * @see BindTypeEnum#getType()
     */
    private Integer type;

    @TableField(exist = false)
    @JacksonXmlProperty(localName = "thumb")
    private String thumb;

    /**
     *
     */
    private Integer sourceType;

    private Integer sort;


    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    @TableField(exist = false)
    private Integer tmdbId;


    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @TableField(exist = false)
    private String thumbResourceUuid;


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

    /**
     * 原名
     */
    @TableField(exist = false)
    private String originalName;


    /**
     * 原名
     */
    @TableField(exist = false)
    private String placeOfBirth;

    @Override
    public Integer getRetainId() {
        return producerId;
    }

    @Override
    public String getItemLabel() {
        return name;
    }

    @Override
    public Integer getItemId() {
        return producerId;
    }
}
