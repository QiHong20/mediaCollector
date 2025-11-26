package com.qihong.model.vo;

import com.qihong.model.entity.Collections;
import com.qihong.model.entity.Movie;
import com.qihong.model.enums.LibraryTypeEnum;
import com.qihong.utils.BeanUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;

@Data
@Slf4j
public class MovieListResponseVO extends EntityListResponseVO {
    private Integer id;

    /**
     * 标题
     */
    private String title;

    /**
     * 类别
     */
    private Integer type;


    /**
     * 原名（original movie name）
     */
//    @JacksonXmlProperty(localName = "originaltitle")
    private String originalTitle;

    private Integer libraryType = LibraryTypeEnum.MOVIE.getType();

    /**
     * 发行年份
     */
    private String year;

//    /**
//     * 简介
//     */
//    private String plot;

    /**
     * 是否已经匹配过 1 匹配过 0 未匹配
     */
    private Integer matched;

    /**
     * 库id
     */
    private Integer libraryId;
    /**
     * 刮削类型
     */
    private Integer scraperType;
    /**
     * 评价
     */
    private Double rate;

    /**
     * 观看次数
     */
    private Integer viewCount;

    /**
     * 上一次观看的点
     */
    private Double lastViewPoint;
    /**
     * 用户评价
     */
    private Double userRate;
    /**
     * 是否已看
     */
    private Integer viewed;

    /**
     * 上一次观看事件
     */
    private Date lastViewTime;

    private Double viewedPercent;

    /**
     * 海报版本
     */
    private Integer posterVersion;
    /**
     * 背景图版本
     */
    private Integer backgroundVersion;

    /**
     * 是否是合集
     */
    private Boolean isCollections = false;

    private String name;

    /**
     * 影片数量
     */
    private Long movieAmount;

    /**
     * 额外的参数
     */
    private Object extendProperty;
    /**
     * @see com.qihong.model.enums.orderType.MovieOrderTypeEnum#type
     */
    private String extendPropertyType;
    /**
     * 视频文件id movieFile type ===0
     */
    private Integer videoFileId;

    @Override
    public Integer getLibraryType() {
        return LibraryTypeEnum.MOVIE.getType();
    }

    public static MovieListResponseVO from(Movie movie) {
        MovieListResponseVO copy = BeanUtils.copy(movie, MovieListResponseVO.class);
        if (!StringUtils.isEmpty(movie.getLastViewPoint())) {
            try {
                copy.setLastViewPoint(Double.parseDouble(movie.getLastViewPoint()));
            } catch (Exception e) {
                log.error("error is ", e);
            }
        }
        return copy;
    }

    public static MovieListResponseVO from(Collections collections) {
        MovieListResponseVO copy = BeanUtils.copy(collections, MovieListResponseVO.class);
        copy.setIsCollections(true);
        copy.setTitle(collections.getName());
        return copy;
    }


}
