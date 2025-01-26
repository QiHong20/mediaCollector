package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.model.entity.*;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.service.BaseDataService;
import com.qihong.utils.BeanUtils;
import com.qihong.utils.JsonUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Slf4j
public class MovieInfoResponseVO {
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
     * 评分
     */
    private Double rate;

    /**
     * tmbid
     */
    private Integer tmdbId;

    private String imdbId;

    private String dmmId;

    private Integer doubanId;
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

    private Double viewedPercent;

    /**
     * 父文件地址
     */
    private String parentFilePath;

    /**
     * 新的父文件地址
     */
    private String newParentFilePath;
    /**
     * 原始语言
     */
    private String originalLanguage;
    private String originalLanguageName;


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

    private Double dmmRate;
    private Double fc2Rate;

    private Double tmdbRate;
    private Integer tmdbRateCount;
    private Double imdbRate;
    private Integer imdbRateCount;
    private Double doubanRate;
    private Integer doubanRateCount;

    /**
     * 影片文件
     */
    private List<MovieFileShowVO> movieFiles;
    private List<ActorListResponseVO> actorShowList;

    private MoreActorMovieList moreActorMovieList;
    private List<MovieListResponseVO> relationMovieList;
    private List<MovieListResponseVO> sameNameMovieList;

    private List<MoviePreviewListResponseVO> previewList;
    private List<MoviePreviewListResponseVO> extraList;
    private List<MoviePreviewListResponseVO> otherList;

    private List<RelationCollectionMovieListResponseVO> sameCollectionMovieList;

    /**
     * 字幕
     */
    private List<MovieFileSubtitleVO> subtitleList;

    private Boolean isMovie = true;

    /**
     * 海报版本
     */
    private Integer posterVersion;
    /**
     * 背景图版本
     */
    private Integer backgroundVersion;

    private String viewConfigJson;

    /**
     * 刮削类型
     *
     * @see MovieScraperTypeEnum#getType()
     */
    private Integer scraperType;

    @JsonProperty("viewConfig")
    public UserEntityViewConfigVO getViewConfig() {
        if (StringUtils.isEmpty(viewConfigJson)) {
            return new UserEntityViewConfigVO();
        }
        return JsonUtils.parse(viewConfigJson, UserEntityViewConfigVO.class);
    }


    public static MovieInfoResponseVO from(Movie movie) {
        MovieInfoResponseVO copy = BeanUtils.copy(movie, MovieInfoResponseVO.class);
        if (!StringUtils.isEmpty(movie.getLastViewPoint())) {
            try {
                copy.setLastViewPoint(Double.parseDouble(movie.getLastViewPoint()));
            } catch (Exception e) {
                log.error("error is ", e);
            }
        }

        if (movie.getMovieFiles() != null) {
            copy.setMovieFiles(movie.getMovieFiles().stream().map(MovieFileShowVO::from).toList());
        }



        //添加字幕
        copy.setSubtitleList(movie.getSubtitleInfoList().stream().map(MovieFileSubtitleVO::from).collect(Collectors.toList()));
//        copy.getSubtitleList().addAll(movie.getSubtitleInfoList().stream().map(MovieFileSubtitleVO::from).toList());

        copy.setOriginalLanguageName(BaseDataService.getChinese(movie.getOriginalLanguage()));

        return copy;
    }
}
