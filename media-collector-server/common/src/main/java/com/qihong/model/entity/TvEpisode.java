package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.qihong.model.vo.ActorListResponseVO;
import com.qihong.model.vo.MoviePreviewListResponseVO;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 电视剧集对象
 *
 * @TableName tv_episode
 */
@TableName(value = "tv_episode")
@Data
public class TvEpisode implements Serializable {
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
     * 电视剧季id
     */
    private Integer seasonId;

    /**
     * 影片标题
     */
    private String title;

    private String matchedId;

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
     * 编号  第一集第二集
     */
    private Integer number;
    /**
     * 海报版本
     */
    private Integer posterVersion;
    /**
     * 背景版本
     */
    private Integer backgroundVersion;


    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    @TableField(exist = false)
    private String imageUuid;

    @TableField(exist = false)
    private String jacketImgUuid;

    @TableField(exist = false)
    private String backgroundUuid;

    @TableField(exist = false)
    private Integer videoFileId;

    /**
     * 预览uuid
     */
    @TableField(exist = false)
    private String previewUuid;

    @TableField(exist = false)
    private String previewGifUuid;

    @TableField(exist = false)
    private List<SubtitleInfo> subtitleInfoList;
    @TableField(exist = false)
    private List<MovieFile> movieFileList;


    @TableField(exist = false)
    private Integer viewCount;

    @TableField(exist = false)
    private Integer viewed;

    @TableField(exist = false)
    private Tv tv;

    @TableField(exist = false)
    private TvSeason tvSeason;


    @TableField(exist = false)
    private String lastViewPoint;
    @TableField(exist = false)
    private Date lastViewTime;
    /**
     * 已看百分比
     */
    @TableField(exist = false)
    private Double viewedPercent;

    @TableField(exist = false)
    private Double userRate;

    @TableField(exist = false)
    private List<ActorListResponseVO> actorShowList;
    @TableField(exist = false)
    private List<MoviePreviewListResponseVO> previewList;
    @TableField(exist = false)
    private List<TvEpisode> episodes;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
