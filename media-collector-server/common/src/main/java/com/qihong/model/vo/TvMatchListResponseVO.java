package com.qihong.model.vo;

import com.qihong.model.vo.search.base.BaseTvSearchVo;
import com.qihong.utils.BeanUtils;
import lombok.Data;

@Data
public class TvMatchListResponseVO {
    /**
     * 标题
     */
    private String title;
    /**
     * 简介
     */
    private String overview;
    /**
     * 年份
     */
    private String year;

    private String posterUrl;

    private Integer scraperType;

    private String matchId;


    public static TvMatchListResponseVO from(BaseTvSearchVo baseTvSearchVo) {
        TvMatchListResponseVO copy = BeanUtils.copy(baseTvSearchVo, TvMatchListResponseVO.class);
        copy.setTitle(baseTvSearchVo.getTitle());
        copy.setYear(baseTvSearchVo.getYear());
        copy.setPosterUrl("/tv/match/file/byte/" + baseTvSearchVo.getType().getType() + "?url=" + baseTvSearchVo.getPosterUrl());
        copy.setOverview(baseTvSearchVo.getOverview());
        copy.setScraperType(baseTvSearchVo.getType().getType());
        copy.setMatchId(baseTvSearchVo.getSearchId());
        return copy;
    }

}
