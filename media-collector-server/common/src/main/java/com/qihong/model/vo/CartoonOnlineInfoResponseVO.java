package com.qihong.model.vo;

import com.qihong.utils.BeanUtils;
import lombok.Data;

import java.util.List;

@Data
public class CartoonOnlineInfoResponseVO {
    /**
     * 标题
     */
    private String title;

    private String coverUrl;

    private Integer scraperType;

    private String matchId;

    private String desc;

    private Integer index = 1;
    private List<String> tagList;

    private List<String> authorList;

    private List<String> previewUrlList;

    /**
     * 章节列表
     */
    private List<CartoonSearchVO> episodeList;

    public static CartoonOnlineInfoResponseVO from(CartoonSearchVO cartoonSearchVO) {
        CartoonOnlineInfoResponseVO copy = BeanUtils.copy(cartoonSearchVO, CartoonOnlineInfoResponseVO.class);
        copy.setTitle(cartoonSearchVO.getTitle());
        copy.setCoverUrl("/cartoon/online/file/byte/" + cartoonSearchVO.getType() + "?url=" + cartoonSearchVO.getCoverUrl());
        copy.setScraperType(cartoonSearchVO.getType());
        copy.setMatchId(cartoonSearchVO.getSearchId());
        return copy;
    }
}
