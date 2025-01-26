package com.qihong.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class CartoonRecommendResponseVO {
    /**
     * 继续播放的漫画
     */
    private List<CartoonListResponseVO> continueCartoonList;
    /**
     * 未看的影片漫画
     */
    private List<CartoonListResponseVO> unViewedCartoonList;
    /**
     * 最近观看的漫画
     */
    private List<CartoonListResponseVO> lastViewCartoonList;
    /**
     * 最近添加的漫画
     */
    private List<CartoonListResponseVO> lastAddCartoonList;
}
