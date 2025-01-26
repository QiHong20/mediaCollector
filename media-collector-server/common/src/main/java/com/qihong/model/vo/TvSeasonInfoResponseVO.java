package com.qihong.model.vo;

import com.qihong.model.entity.*;
import com.qihong.utils.BeanUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

@Data
@Slf4j
public class TvSeasonInfoResponseVO {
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
     * 上一次观看事件
     */
    private Date lastViewTime;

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

    /**
     * 标签
     */
    private List<MovieTag> tags;
    /**
     * 类型
     */
    private List<MovieGenre> genres;
    /**
     * 收藏
     */
    private List<EntityCollection> collections;
    /**
     * 制作商
     */
    private List<MovieProducer> producer;

    /**
     * 发行商
     */
    private List<MovieStudio> studio;

    /**
     * 影片文件
     */
    private List<MovieFileShowVO> movieFiles;

    /**
     * 集列表
     */
    private List<TvEpisodeSimpleInfoResponseVO> episodes;


    /**
     * 季度列表
     */
    private List<TvSeasonSimpleResponseVO> seasons;

    private Integer index;

    private String tvTitle;


    /**
     * 编号  第一季第二季
     * 0表示特别篇
     */
    private Integer number;

    private List<ActorListResponseVO> actorShowList;


    /**
     * 电视剧id
     */
    private Integer tvId;



    public static TvSeasonInfoResponseVO from(TvSeason tvSeason) {
        TvSeasonInfoResponseVO copy = BeanUtils.copy(tvSeason, TvSeasonInfoResponseVO.class);
        copy.setEpisodes(tvSeason.getEpisodes().stream().map(TvEpisodeSimpleInfoResponseVO::from).toList());
        copy.setSeasons(tvSeason.getSeasons().stream().map(TvSeasonSimpleResponseVO::from).toList());

        copy.setIndex(IntStream.range(0, tvSeason.getSeasons().size())
                .filter(i -> Objects.equals(tvSeason.getSeasons().get(i).getId(), tvSeason.getId()))
                .boxed()
                .findFirst().orElse(null));
        if (tvSeason.getTv() != null) {
            copy.setTvTitle(tvSeason.getTv().getTitle());
        }
        if (tvSeason.getUserEntity() != null) {
            copy.setViewCount(tvSeason.getUserEntity().getViewCount());
            copy.setUserRate(tvSeason.getUserEntity().getRate());
            copy.setViewed(tvSeason.getUserEntity().getViewed());
            copy.setLastViewTime(tvSeason.getUserEntity().getViewedTime());
        }

//
//        if (tv.getMovieFiles() != null) {
//            copy.setMovieFiles(tv.getMovieFiles().stream().map(MovieFileShowVO::from).toList());
//        }
//
//        copy.setPreviewUrl(MovieFileUrlUtils.getResourceUrl(tv.getPreviewUuid(), 2));
        return copy;
    }
}
