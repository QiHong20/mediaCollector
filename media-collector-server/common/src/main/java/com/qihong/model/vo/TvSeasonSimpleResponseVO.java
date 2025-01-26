package com.qihong.model.vo;

import com.qihong.model.entity.TvSeason;
import com.qihong.utils.BeanUtils;
import lombok.Data;

import java.util.Date;

@Data
public class TvSeasonSimpleResponseVO {
    private Integer id;


    /**
     * 影片标题
     */
    private String title;

    private String posterUrl;

    private String backgroundUrl;


    /**
     * 编号  第一季第二季
     * 0表示特别篇
     */
    private Integer number;


    private String matchedId;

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

    private Integer episodeAmount;

    public static TvSeasonSimpleResponseVO from(TvSeason tvSeason) {
        TvSeasonSimpleResponseVO copy = BeanUtils.copy(tvSeason, TvSeasonSimpleResponseVO.class
        );
        return copy;
    }
}
