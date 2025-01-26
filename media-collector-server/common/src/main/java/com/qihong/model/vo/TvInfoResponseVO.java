package com.qihong.model.vo;

import com.qihong.model.entity.*;
import com.qihong.service.BaseDataService;
import com.qihong.utils.BeanUtils;
import com.qihong.utils.MovieFileUrlUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Slf4j
public class TvInfoResponseVO {
    /**
     * id
     */
    private Integer id;

    /**
     * 标题
     */
    private String title;

    /**
     * 库id
     */
    private Integer libraryId;

    /**
     * 原名（original movie name）
     */
    private String originalTitle;
    /**
     * 原始语言
     */
    private String originalLanguage;
    private String originalLanguageName;

    /**
     * 发行年份
     */
    private String year;

    /**
     * 简介
     */
    private String plot;

    /**
     * 分钟数
     */
    private Integer runtime;

    /**
     * 海报地址
     */
    private String posterUrl;

    /**
     * 背景地址
     */
    private String backgroundUrl;
    /**
     * 预览地址
     */
    private String previewUrl;

    /**
     * 评分
     */
    private Double rate;

    /**
     * tmbid
     */
    private Integer tmdbId;


    private String imdbId;

    private Integer doubanId;

    private Integer tvdbId;
    /**
     * gechuId
     */
    private Integer gechuId;
    /**
     * 观看次数
     */
    private Integer viewCount;

    /**
     * 用户评分
     */
    private Double userRate;
    /**
     * 是否一看
     */
    private Integer viewed;


    /**
     * 上一次观看的点
     */
    private Double lastViewPoint;

    /**
     * 父文件地址
     */
    private String parentFilePath;

    /**
     * 新的父文件地址
     */
    private String newParentFilePath;

    /**
     * 文件所在文件夹
     */
    private String filePath;

    /**
     * 上一次观看事件
     */
    private Date lastViewTime;

    /**
     * 添加时间
     */
    private Date createTime;
    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 是否尝试过自动匹配
     */
    private Integer tryMatched;
    /**
     * 简介
     */
    public String outline;

    /**
     * 首映时间 yyyy-MM-dd
     */
    private String premiered;

    private String videoId;
    private Double tmdbRate;
    private Integer tmdbRateCount;
    private Double imdbRate;
    private Integer imdbRateCount;
    private Double doubanRate;
    private Integer doubanRateCount;

    /**
     * 标签
     */
    private List<TvTag> tags;
    /**
     * 类型
     */
    private List<TvGenre> genres;
    /**
     * 收藏
     */
    private List<EntityCollection> collections;
    /**
     * 制作商
     */
    private List<TvProducer> producer;

    /**
     * 发行商
     */
    private List<TvStudio> studio;

    /**
     * 影片文件
     */
    private List<MovieFileShowVO> movieFiles;

    /**
     * 季度列表
     */
    private List<TvSeasonSimpleResponseVO> seasons;


    private List<ActorListResponseVO> actorShowList;

    private List<TvListResponseVO> relationList;

    private List<TvListResponseVO> sameNameList;


    public static TvInfoResponseVO from(Tv tv) {
        TvInfoResponseVO copy = BeanUtils.copy(tv, TvInfoResponseVO.class);

        copy.setSeasons(tv.getSeasons().stream().map(TvSeasonSimpleResponseVO::from).collect(Collectors.toList()));


        if (!StringUtils.isEmpty(tv.getBackgroundUuid()) || !StringUtils.isEmpty(tv.getJacketImgUuid())) {
            copy.setBackgroundUrl(MovieFileUrlUtils.getResourceUrl(tv.getBackgroundUuid() == null ? tv.getJacketImgUuid() : tv.getBackgroundUuid(), 2));
        }

        copy.setOriginalLanguageName(BaseDataService.getChinese(tv.getOriginalLanguage()));

        return copy;
    }
}
