package com.qihong.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class TvRecommendResponseVO {
    /**
     * 继续播放的影片
     */
    private List<TvListResponseVO> continueTvList;
    /**
     * 未看的影片
     */
    private List<TvListResponseVO> unViewedTvList;
    /**
     * 最近观看的影片
     */
    private List<TvListResponseVO> lastViewTvList;
    /**
     * 最近添加的影片
     */
    private List<TvListResponseVO> lastAddTvList;
}
