package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 艺术家
 *
 * @TableName artist
 */
@TableName(value = "artist")
@Data
public class Artist implements Serializable {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 类型
     */
    private Integer scraperType;

    /**
     * 出生地
     */
    private String placeOfBirth;

    /**
     * 第三方id
     */
    private String thirdId;

    /**
     * 原名
     */
    private String originalName;

    /**
     * 姓名
     */
    private String name;

    /**
     * 日语读音
     */
    private String nameReading;

    /**
     * 星座
     */
    private String constellation;

    /**
     * 头像数据id
     */
    private String thumbResourceUuid;

    /**
     * 是否需要下载头像
     */
    private Integer needDownloadThumb;

    /**
     * 照片版本
     */
    private Integer thumbVersion;

    /**
     * 头像地址
     */
    private String thumbUrl;

    /**
     * 死亡日期
     */
    private String deathday;

    /**
     * 出生日期
     */
    private String birthday;

    /**
     * 性别
     */
    private String sex;

    /**
     * 人物介绍
     */
    private String plot;

    /**
     *
     */
    private Date updateTime;

    /**
     *
     */
    private Date createTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
