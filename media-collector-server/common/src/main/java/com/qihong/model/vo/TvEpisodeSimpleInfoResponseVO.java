package com.qihong.model.vo;

import com.qihong.model.entity.TvEpisode;
import com.qihong.utils.BeanUtils;
import lombok.Data;

import java.util.Date;

@Data
public class TvEpisodeSimpleInfoResponseVO {
    private Integer id;


    /**
     * 影片标题
     */
    private String title;

    private Integer videoFileId;

    private String imageUrl;

    private String backgroundUrl;

    private Integer number;
    private String matchedId;

    private Integer viewCount;

    private Integer viewed;


    private String lastViewPoint;
    /**
     * 已看百分比
     */
    private Double viewedPercent;

    private Double userRate;

    private Integer runtime;
    private Date lastViewTime;

    /**
     * 电视剧id
     */
    private Integer tvId;


    public static TvEpisodeSimpleInfoResponseVO from(TvEpisode tvEpisode) {
        TvEpisodeSimpleInfoResponseVO copy = BeanUtils.copy(tvEpisode, TvEpisodeSimpleInfoResponseVO.class);
        return copy;

    }
}
