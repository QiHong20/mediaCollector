package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.*;
import com.qihong.model.vo.nfoxml.FanartThumbXmlVO;
import com.qihong.model.vo.nfoxml.ThumbXmlVO;
import com.qihong.model.vo.nfoxml.UniqueidXmlVO;
import com.qihong.model.vo.nfoxml.VideoSetXmlVO;
import com.qihong.utils.FileUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

//@JacksonXmlRootElement(localName = "movie")
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public class Movie {

    @TableId(type = IdType.AUTO)
//    @JsonIgnore
    private Integer id;

    /**
     * 库id
     */
    private Integer libraryId;
    /**
     * 标题
     */
    private String title;


    @TableField(exist = false)
    private String _title;

    public void setTitle(String title) {
        this._title = title;
        this.title = FileUtils.getCanSaveFileName(title);
    }

    /**
     * 原名（original movie name）
     */
//    @JacksonXmlProperty(localName = "originaltitle")
    private String originalTitle;
    /**
     * 排序名（用以排序）
     */
//    @JacksonXmlProperty(localName = "sorttitle")
    private String sortTitle;
    /**
     *
     */
//    @JacksonXmlProperty(localName = "epbookmark")
    private String epBookMark;
    /**
     * 发行年份
     */
    @TableField("`year`")
    private String year;
    // ratings
//    @JacksonXmlProperty(localName = "userrating")
    private String userRating;
    /**
     * 是否需要分析相似度
     */
    private Integer needAnalysisSimilarity;
    /**
     *
     */
    private Integer top250;
    /**
     * 影片系列名
     */
//    @JacksonXmlProperty(localName = "set")
//    @JacksonXmlElementWrapper(useWrapping = false)
    @TableField(exist = false)
    private List<VideoSetXmlVO> set;

    /**
     * 是否尝试过自动匹配
     */
    private Integer tryMatched;
    /**
     * 大纲
     */
    public String outline;
    /**
     * 情节
     */
    private String plot;

    private Double tmdbRate;

    private Integer tmdbRateCount;
    private Double imdbRate;
    private Integer imdbRateCount;
    private Double doubanRate;
    private Integer doubanRateCount;

    @TableField(fill = FieldFill.INSERT)
    private Date rateRefreshLastTime;
    /**
     * 标签行;副标题
     */
    private String tagline;
    /**
     * 分钟数
     */
    private Integer runtime;
    /**
     * 略缩图相关
     */
//    @JacksonXmlElementWrapper(useWrapping = false)
//    @JacksonXmlProperty(localName = "thumb")
    @TableField(exist = false)
//    @JsonIgnore
    private ThumbXmlVO thumbXmlVO;
    /**
     * 原创图集（最热门图片）
     */
//    @JacksonXmlElementWrapper(localName = "fanart")
    @TableField(exist = false)
    private List<FanartThumbXmlVO> fanartThumbXmlVOS;
    /**
     * 分级
     */
    private String mpaa;
    /**
     * certification
     */
    private String certification;
    /**
     * 视频id
     */
//    @JacksonXmlProperty(localName = "id")
    private String videoId;

    private String fc2Id;

    private Double fc2Rate;

    private String imdbId;

    private String dmmId;

    private Double dmmRate;


    private Integer doubanId;
    /**
     * tmbid
     */
    private Integer tmdbId;
    /**
     * gechuId
     */
    private Integer gechuId;
    /**
     * 唯一id
     */
//    @JacksonXmlElementWrapper(useWrapping = false)
    @TableField(exist = false)
    private List<UniqueidXmlVO> uniqueidXmlVO;
    /**
     * 国家
     */
//    @JacksonXmlElementWrapper(useWrapping = false)
    @TableField(exist = false)
    private List<String> country;
    /**
     * 标签
     */
//    @JacksonXmlElementWrapper(useWrapping = false)
//    @JacksonXmlProperty(localName = "tag")
    @TableField(exist = false)
    private List<MovieTag> tags;
    /**
     * 状态  1 正常  2 正在刮削
     */
    @TableField("`status`")
    private Integer status;
    /**
     *
     */
    @TableField("`code`")
    private String code;
    /**
     * 首映时间 yyyy-MM-dd
     */
    private String premiered;
    /**
     * 发行日期
     */
    @TableField("`release`")
    private String release;
    /**
     * 海报版本
     */
    private Integer posterVersion;
    /**
     * 海报预览图id
     */
    private Integer posterPreviewId;
    /**
     * 背景图版本
     */
    private Integer backgroundVersion;
    /**
     * 背景图片预览id
     */
    private Integer backgroundPreviewId;

    /**
     * 评分（平均）
     */
    private Double rate;
    /**
     * 影片类别（可以有多个）
     */
//    @JacksonXmlElementWrapper(useWrapping = false)
//    @JacksonXmlProperty(localName = "genre")
    @TableField(exist = false)
    private List<MovieGenre> genres;


    @TableField(exist = false)
    private List<EntityCollection> collections;
    /**
     * 编剧（可以有多个
     */
//    @JacksonXmlElementWrapper(useWrapping = false)
    @TableField(exist = false)
    private List<String> credits;
    /**
     * 导演
     */
//    @JacksonXmlElementWrapper(useWrapping = false)
    @TableField(exist = false)
    private List<String> director;
    /**
     * videoFileId
     */
    @TableField(exist = false)
    private Integer videoFileId;
    /**
     * 制作商;出品公司
     */
//    @JacksonXmlElementWrapper(useWrapping = false)
    @TableField(exist = false)
    private List<MovieStudio> studio;
    /**
     * 演员
     */
//    @JacksonXmlProperty(localName = "actor")
//    @JacksonXmlElementWrapper(useWrapping = false)
    @TableField(exist = false)
    private List<MovieActor> actor;
    /**
     * 演员
     */
//    @JacksonXmlProperty(localName = "producer")
//    @JacksonXmlElementWrapper(useWrapping = false)
    @TableField(exist = false)
    private List<MovieProducer> producer;
    /**
     * 内嵌的字幕
     */
    @TableField(exist = false)
    private List<SubtitleInfo> subtitleInfoList = new ArrayList<>();

    /**
     * 预告片
     */
    private String trailer;
    private String languages;
    /**
     * 原始语言
     */
    private String originalLanguage;

    /**
     * 原始语言
     */
    @TableField(exist = false)
    private String originalLanguageName;


    private String source;
    private String edition;


    /**
     * 父文件夹地址
     */
    private String parentFilePath;

    /**
     * 新的父文件夹地址
     */
    private String newParentFilePath;


    private String originalFileName;
    private String originalFilePath;


    /**
     * 是否已经匹配过 1 匹配过 0 未匹配
     */
//    @JsonIgnore
    private Integer matched;

    /**
     * 刮削的id ，url等
     */
    @JsonIgnore
    private String matchedId;
    /**
     * 刮削类型
     *
     * @see MovieScraperTypeEnum#getType()
     */
    @JsonIgnore
    private Integer scraperType;

    @JsonIgnore
    public MovieScraperTypeEnum getScraperTypeEnum() {
        return MovieScraperTypeEnum.parse(scraperType);
    }


    /**
     * 添加日期
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @JsonIgnore
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;


    //    @JsonIgnore
    @TableField(exist = false)
    private List<MovieFile> movieFiles;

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
    /**
     * 预览uuid
     */
    @TableField(exist = false)
    private String previewGifUuid;

    @TableField(exist = false)
    private Date lastViewTime;

    @TableField(exist = false)
    private Integer viewCount;

    @TableField(exist = false)
    private Integer viewed;


    @TableField(exist = false)
    private String lastViewPoint;

    @TableField(exist = false)
    private Double viewedPercent;

    @TableField(exist = false)
    private Double userRate;

    @TableField(exist = false)
    private String viewConfigJson;


    @TableField(exist = false)
    private List<ActorListResponseVO> actorShowList;
    @TableField(exist = false)
    private MoreActorMovieList moreActorMovieList;
    @TableField(exist = false)
    private List<MovieListResponseVO> relationMovieList;
    @TableField(exist = false)
    private List<MovieListResponseVO> sameNameMovieList;
    @TableField(exist = false)
    private List<RelationCollectionMovieListResponseVO> sameCollectionMovieList;
    @TableField(exist = false)
    private List<MoviePreviewListResponseVO> previewList;

    @TableField(exist = false)
    private List<MoviePreviewListResponseVO> interviewList;

    @TableField(exist = false)
    private List<MoviePreviewListResponseVO> otherList;

    @TableField(exist = false)
    private Object extendProperty;

    @TableField(exist = false)
    private String extendPropertyType;

    @TableField(exist = false)
    private Integer bitRate;
    @TableField(exist = false)
    private Long movieSize;

    @TableField(exist = false)
    private Float frameRate;

    @TableField(exist = false)
    private Float userAvgRate;


    @TableField(exist = false)
    private Integer width;

    @TableField(exist = false)
    private Integer playAmount;


    @TableField(exist = false)
    private Integer height;
    @TableField(exist = false)
    private Long duration;

}
