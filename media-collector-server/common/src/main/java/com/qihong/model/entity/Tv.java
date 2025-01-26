package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.TvScraperTypeEnum;
import com.qihong.model.vo.ActorListResponseVO;
import com.qihong.model.vo.TvListResponseVO;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 电视剧
 *
 * @TableName tv
 */
@TableName(value = "tv")
@Data
public class Tv implements Serializable {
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
     * 影片标题
     */
    private String title;

    /**
     * 原始标题
     */
    private String originalTitle;
    /**
     * 原始语言
     */
    private String originalLanguage;

    private Integer tmdbId;

    private String imdbId;

    private Integer doubanId;

    private Integer tvdbId;

    @JsonIgnore
    public TvScraperTypeEnum getScraperTypeEnum() {
        return TvScraperTypeEnum.parse(scraperType);
    }


    /**
     * 是否已匹配
     */
    private Integer matched;

    /**
     * 匹配的id，url等
     */
    private String matchedId;

    /**
     * 刮削类型
     */
    private Integer scraperType;

    /**
     * 年份
     */
    @TableField("`year`")
    private String year;

    /**
     * 评分
     */
    private Double rate;
    /**
     * tmdb评分
     */
    private Double tmdbRate;

    private Integer tmdbRateCount;
    private Double imdbRate;
    private Integer imdbRateCount;
    private Double doubanRate;
    private Integer doubanRateCount;
    @TableField(fill = FieldFill.INSERT)
    private Date rateRefreshLastTime;

    /**
     * 是否尝试过自动匹配
     */
    private Integer tryMatched;

    /**
     * 排序标题
     */
    private String sortTitle;

    /**
     * 用户评级
     */
    private String userRating;

    /**
     *
     */
    private Integer top250;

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

    /**
     * 时长
     */
    private Integer runtime;

    /**
     * tvdbid
     */
    private Integer tvdbid;

    /**
     *
     */
    @TableField("`status`")
    private Integer status;

    /**
     *
     */
    @TableField("`code`")
    private String code;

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
     * 海报版本
     */
    private Integer posterVersion;
    /**
     * 背景图版本
     */
    private Integer backgroundVersion;

    /**
     *
     */
    private Integer needAnalysisSimilarity;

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
    private List<TvSeason> seasons = new ArrayList<>();

    @TableField(exist = false)
    private String posterUuid;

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
    private List<TvGenre> genres;

    @TableField(exist = false)
    private List<TvTag> tags;
    @TableField(exist = false)
    private List<TvProducer> producer;

    @TableField(exist = false)
    private List<TvStudio> studio;


    @TableField(exist = false)
    private List<EntityCollection> collections;


    @TableField(exist = false)
    private List<TvActor> actor;


    @TableField(exist = false)
    private List<MovieFile> movieFiles;

    @TableField(exist = false)
    private Integer viewCount;

    @TableField(exist = false)
    private Integer viewed;

    @TableField(exist = false)
    private Boolean isNew = false;


    @TableField(exist = false)
    private String lastViewPoint;

    @TableField(exist = false)
    private Date lastViewTime;


    @TableField(exist = false)
    private Double userAvgRate;


    @TableField(exist = false)
    private Object extendProperty;
    @TableField(exist = false)
    private String extendPropertyType;

    @TableField(exist = false)
    private Double userRate;

    @TableField(exist = false)
    private Integer seasonAmount;

    @TableField(exist = false)
    private List<ActorListResponseVO> actorShowList;

    @TableField(exist = false)
    private List<TvListResponseVO> relationList;

    @TableField(exist = false)
    private List<TvListResponseVO> sameNameList;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * 原始语言
     */
    @TableField(exist = false)
    private String originalLanguageName;
}
