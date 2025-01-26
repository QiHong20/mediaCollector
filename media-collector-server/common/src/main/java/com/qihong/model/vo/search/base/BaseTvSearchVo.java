package com.qihong.model.vo.search.base;

import com.qihong.model.enums.TvScraperTypeEnum;

/**
 * @author qihong
 */
public interface BaseTvSearchVo {

     String getSearchId();

     String getYear();

     String getTitle();

     String getPosterUrl();

     String getOverview();

     String getOutline();

     TvScraperTypeEnum getType();

}
