package com.qihong.model.vo;

import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.enums.TvScraperTypeEnum;
import lombok.Data;

@Data
public class ScraperListResponseVO {

    private Integer type;

    private String name;

    public static ScraperListResponseVO from(MovieScraperTypeEnum movieScraperTypeEnum) {
        ScraperListResponseVO scraperListResponseVO = new ScraperListResponseVO();

        scraperListResponseVO.setType(movieScraperTypeEnum.getType());
        scraperListResponseVO.setName(movieScraperTypeEnum.getMessage());

        return scraperListResponseVO;


    }

    public static ScraperListResponseVO from(TvScraperTypeEnum tvScraperTypeEnum) {
        ScraperListResponseVO scraperListResponseVO = new ScraperListResponseVO();

        scraperListResponseVO.setType(tvScraperTypeEnum.getType());
        scraperListResponseVO.setName(tvScraperTypeEnum.getMessage());

        return scraperListResponseVO;


    }
}
