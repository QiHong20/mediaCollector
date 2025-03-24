package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.qihong.model.vo.ActorListResponseVO;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 电视剧季对象
 *
 * @TableName tv_season
 */
@TableName(value = "tv_season")
@Data
public class TvSeason implements Serializable {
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
     * 电视剧id
     */
    private Integer tvId;

    private Integer tmdbId;

    /**
     * 影片标题
     */
    private String title;

    /**
     * 原始标题
     */
    private String originalTitle;

    /**
     * 年份
     */
    @TableField("`year`")
    private String year;

    /**
     * 评分
     */
    private BigDecimal rate;

    /**
     * 简介
     */
    private String outline;

    /**
     * 简介
     */
    private String plot;

    /**
     *
     */
    private String tagline;

    private String matchedId;

    /**
     * 时长
     */
    private Integer runtime;

    /**
     * tvdb season id
     */
    private Integer tvdbSeasonId;

    /**
     * 首映
     */
    private String premiered;

    /**
     * 发行
     */
    @TableField("`release`")
    private String release;

    /**
     * 文件所在文件夹
     */
    private String filePath;

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 文件大小
     */
    private Long fileSize;

    /**
     * 父文件夹
     */
    private String parentFilePath;

    /**
     * 新的父文件夹
     */
    private String newParentFilePath;

    /**
     * 原始文件名称
     */
    private String originalFileName;

    /**
     * 原始文件路径
     */
    private String originalFilePath;

    /**
     * 编号  第一季第二季
     * 0表示特别篇
     */
    private Integer number;

    /**
     *
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /**
     *
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    @TableField(exist = false)
    private String posterUuid;

    @TableField(exist = false)
    private UserEntity userEntity;

    @TableField(exist = false)
    private String jacketImgUuid;

    @TableField(exist = false)
    private String backgroundUuid;

    /**
     * 预览uuid
     */
    @TableField(exist = false)
    private String previewUuid;

    @TableField(exist = false)
    private Integer viewCount;

    @TableField(exist = false)
    private Integer viewed;

    @TableField(exist = false)
    private List<ActorListResponseVO> actorShowList;


    @TableField(exist = false)
    private String lastViewPoint;

    @TableField(exist = false)
    private Double userRate;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @TableField(exist = false)
    private List<TvEpisode> episodes = new ArrayList<>();
    @TableField(exist = false)
    private Tv tv;
    @TableField(exist = false)
    private Integer episodeAmount;
    @TableField(exist = false)
    private List<TvSeason> seasons;

}
