package com.qihong.model.vo;

import com.qihong.model.entity.Tv;
import com.qihong.model.enums.LibraryTypeEnum;
import com.qihong.utils.BeanUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;

@Data
@Slf4j
public class TvListResponseVO extends EntityListResponseVO {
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



    private Integer libraryType = LibraryTypeEnum.TV.getType();

    /**
     * 发行年份
     */
    private String year;
    /**
     * 季数量
     */
    private Integer seasonAmount;
    /**
     * 额外
     */
    private Object extendProperty;
    private String extendPropertyType;

//    /**
//     * 简介
//     */
//    private String plot;

    /**
     * 是否已经匹配过 1 匹配过 0 未匹配
     */
    private Integer matched;

    private String posterUrl;

    private String backgroundUrl;

    private String previewUrl;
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
     * 是否一看
     */
    private Integer viewed;

    /**
     * 上一次观看事件
     */
    private Date lastViewTime;

    /**
     * 海报版本
     */
    private Integer posterVersion;
    /**
     * 背景图版本
     */
    private Integer backgroundVersion;


    public static TvListResponseVO from(Tv tv) {
        TvListResponseVO copy = BeanUtils.copy(tv, TvListResponseVO.class);
//        if (!StringUtils.isEmpty(tv.getLastViewPoint())) {
//            try {
//                copy.setLastViewPoint(Double.parseDouble(tv.getLastViewPoint()));
//            } catch (Exception e) {
//                log.error("error is ", e);
//            }
//        }
//
//

//        copy.setPreviewUrl(MovieFileUrlUtils.getResourceUrl(tv.getPreviewUuid(), 2));


        return copy;

    }
}
