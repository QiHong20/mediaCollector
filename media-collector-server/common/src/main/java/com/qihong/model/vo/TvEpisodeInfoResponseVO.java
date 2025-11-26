package com.qihong.model.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.qihong.model.entity.*;
import com.qihong.utils.BeanUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Data
@Slf4j
public class TvEpisodeInfoResponseVO {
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
    private String imageUrl;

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
     * 父文件地址
     */
    private String parentFilePath;

    /**
     * 新的父文件地址
     */
    private String newParentFilePath;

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
     * 季度列表
     */
    private List<TvSeasonSimpleResponseVO> seasons;


    @TableField(exist = false)
    private Integer videoFileId;

    /**
     * 字幕
     */
    private List<MovieFileSubtitleVO> subtitleList;

    private Boolean isTv = true;

    private List<ActorListResponseVO> actorShowList;

    private List<MoviePreviewListResponseVO> previewList;

    /**
     * 集列表
     */
    private List<TvEpisodeSimpleInfoResponseVO> episodes;

    private TvListResponseVO tvInfo;
    private TvSeasonSimpleResponseVO tvSeasonInfo;

    private Integer index;


    /**
     * 电视剧id
     */
    private Integer tvId;

    /**
     * 编号  第一集第二集
     */
    private Integer number;
    public static TvEpisodeInfoResponseVO from(TvEpisode tvEpisode) {
        TvEpisodeInfoResponseVO copy = BeanUtils.copy(tvEpisode, TvEpisodeInfoResponseVO.class);

        if (CollectionUtils.isNotEmpty(tvEpisode.getSubtitleInfoList())) {
            copy.setSubtitleList(tvEpisode.getSubtitleInfoList().stream().map(MovieFileSubtitleVO::from).collect(Collectors.toList()));
        }
        copy.setEpisodes(tvEpisode.getEpisodes().stream().map(TvEpisodeSimpleInfoResponseVO::from).toList());
        if (tvEpisode.getTv() != null) {
            copy.setTvInfo(TvListResponseVO.from(tvEpisode.getTv()));
        }
        if (tvEpisode.getTvSeason() != null) {
            copy.setTvSeasonInfo(TvSeasonSimpleResponseVO.from(tvEpisode.getTvSeason()));
        }
        copy.setMovieFiles(tvEpisode.getMovieFileList().stream().map(MovieFileShowVO::from).collect(Collectors.toList()));

        copy.setIndex(IntStream.range(0, tvEpisode.getEpisodes().size())
                .filter(i -> Objects.equals(tvEpisode.getEpisodes().get(i).getId(), tvEpisode.getId()))
                .boxed()
                .findFirst().orElse(null));
        return copy;
    }
}
