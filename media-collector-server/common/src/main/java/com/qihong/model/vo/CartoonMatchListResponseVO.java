package com.qihong.model.vo;

import com.qihong.utils.BeanUtils;
import lombok.Data;

@Data
public class CartoonMatchListResponseVO {
    /**
     * 标题
     */
    private String title;

    private String coverUrl;

    private Integer scraperType;

    private String matchId;

    private String desc;

    private Integer cartoonId;


    public static CartoonMatchListResponseVO from(CartoonSearchVO cartoonSearchVO) {
        CartoonMatchListResponseVO copy = BeanUtils.copy(cartoonSearchVO, CartoonMatchListResponseVO.class);
        copy.setTitle(cartoonSearchVO.getTitle());
        copy.setCoverUrl("/cartoon/online/file/byte/" + cartoonSearchVO.getType() + "?url=" + cartoonSearchVO.getCoverUrl());
        copy.setDesc(cartoonSearchVO.getDesc());
        copy.setScraperType(cartoonSearchVO.getType());
        copy.setMatchId(cartoonSearchVO.getSearchId());
        return copy;
    }

}
