package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public class MovieActor {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer movieId;
    private Integer actorId;
    private String role;
    private Integer libraryId;
    /**
     * 排序  越靠前越重要
     */
    private Integer sort;

    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;


    @TableField(exist = false)
    private String type;

    /**
     * 头像地址
     */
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

    @TableField(exist = false)
    private Double userRate;

    @TableField(exist = false)
    private Double userAvgRate;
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


    @TableField(exist = false)
    private Integer dmmId;

    @TableField(exist = false)
    private Integer tmdbId;
    /**
     * 臀围
     */
    @TableField(exist = false)
    private Integer hips;
    /**
     * 照片版本
     */
    @TableField(exist = false)
    private Integer thumbVersion;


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

}
