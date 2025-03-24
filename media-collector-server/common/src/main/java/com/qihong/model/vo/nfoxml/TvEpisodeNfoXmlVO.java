package com.qihong.model.vo.nfoxml;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import com.qihong.model.entity.Movie;
import com.qihong.model.entity.TvEpisode;
import com.qihong.utils.BeanUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

@JacksonXmlRootElement(localName = "episodedetails")
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public class TvEpisodeNfoXmlVO {

    /**
     * 标题
     */
    private String title;
    /**
     * 季
     */
    private Integer season;
    /**
     * 集
     */
    private Integer episode;


    /**
     * 原名（original movie name）
     */
    @JacksonXmlProperty(localName = "originaltitle")
    private String originalTitle;

    /**
     * 唯一id
     */
    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "uniqueid")
    private List<UniqueidXmlVO> uniqueidList;

    @JacksonXmlProperty(localName = "showtitle")
    private String showTitle;

    /**
     * 编剧（可以有多个
     */
    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "credits ")
    private List<CreditsXmlVO> credits;


    /**
     * 导演
     */
    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "director ")
    private List<DirectorXmlVO> directors;
    /**
     * 排序名（用以排序）
     */
    @JacksonXmlProperty(localName = "sorttitle")
    private String sortTitle;
    /**
     *
     */
    @JacksonXmlProperty(localName = "epbookmark")
    private String epBookMark;
    /**
     * 发行年份
     */
    private String year;
    //TODO ratings
    @JacksonXmlProperty(localName = "userrating")
    private String userRating;
    /**
     *
     */
    private Integer top250;
    /**
     * 影片系列名
     */
    @JacksonXmlProperty(localName = "set")
    @JacksonXmlElementWrapper(useWrapping = false)
    private List<VideoSetXmlVO> set;

    /**
     * 简介
     */
    private String plot;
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
    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "thumb")
    private List<ThumbXmlVO> thumbXmlVO;
    /**
     * 原创图集（最热门图片）
     */
    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "fanart")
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
    @JacksonXmlProperty(localName = "id")
    private String id;

    /**
     * 视频id
     */
    @JacksonXmlProperty(localName = "videoid")
    private String videoId;

    @JacksonXmlProperty(localName = "gechuId")
    private Integer gechuId;

    /**
     * tmbid
     */
    private Integer tmdbid;
    /**
     * 唯一id
     */
    @JacksonXmlElementWrapper(useWrapping = false)
    private List<UniqueidXmlVO> uniqueidXmlVO;
    /**
     * 国家
     */
    @JacksonXmlElementWrapper(useWrapping = false)
    private List<String> country;

    /**
     * 播放状态
     */
    private String status;
    /**
     *
     */
    private String code;
    /**
     * 首映时间 yyyy-MM-dd
     */
    private String premiered;
    /**
     * 发行日期
     */
    private String release;
    /**
     *
     */
    private Boolean watched;
    /**
     * 播放次数
     */
    @JacksonXmlProperty(localName = "playcount")
    private Integer playCount;
    /**
     * 最后一次播放时间
     */
    @JacksonXmlProperty(localName = "lastplayed")
    private String lastPlayed;



    /**
     * 演员
     */
    @JacksonXmlProperty(localName = "actor")
    @JacksonXmlElementWrapper(useWrapping = false)
    private List<MovieActorXmlVO> actor;
    /**
     * 预告片
     */
    private String trailer;
    private String languages;
    /**
     * 添加日期
     */
    @JacksonXmlProperty(localName = "dateadded")
    private String dateAdded;


    @JacksonXmlElementWrapper(localName = "fileinfo")
    @JacksonXmlProperty(localName = "streamdetails")
    private List<FileInfoXmlVO> fileInfoXmlVO;
    private String source;
    private String edition;


    public static TvEpisodeNfoXmlVO from(TvEpisode tvEpisode) {
        TvEpisodeNfoXmlVO copy = BeanUtils.copy(tvEpisode, TvEpisodeNfoXmlVO.class);
        return copy;
    }
}
