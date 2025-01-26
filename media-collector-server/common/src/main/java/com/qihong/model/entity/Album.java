package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 专辑
 *
 * @TableName album
 */
@TableName(value = "album")
@Data
public class Album implements Serializable {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 库id
     */
    private Integer libraryId;

    /**
     * 艺术家
     */
    private Integer artistId;

    /**
     * 专辑标题
     */
    private String title;

    /**
     * 是否已匹配
     */
    private Integer matched;

    /**
     * 刮削类型
     */
    private Integer scraperType;

    /**
     * 年份
     */
    private String year;

    /**
     * 评分
     */
    private BigDecimal rate;

    /**
     * 是否尝试过自动匹配
     */
    private Integer tryMatched;

    /**
     * 原始标题
     */
    private String originalTitle;

    /**
     * 排序标题
     */
    private String sortTitle;

    /**
     * 简介
     */
    private String outline;

    /**
     * 首映
     */
    private String premiered;

    /**
     * 发行
     */
    private String release;

    /**
     *
     */
    private String trailer;

    /**
     *
     */
    private String languages;

    /**
     *
     */
    private Date dateAdded;

    /**
     * 海报图片版本
     */
    private Integer posterVersion;

    /**
     * 背景图片版本
     */
    private Integer backgroundVersion;

    /**
     *
     */
    private Date createTime;

    /**
     *
     */
    private Date updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
