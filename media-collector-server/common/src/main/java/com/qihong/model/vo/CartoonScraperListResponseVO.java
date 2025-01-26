package com.qihong.model.vo;

import com.qihong.model.enums.CartoonScraperTypeEnum;
import lombok.Data;

@Data
public class CartoonScraperListResponseVO {

    private Integer type;

    private String name;

    public static CartoonScraperListResponseVO from(CartoonScraperTypeEnum movieScraperTypeEnum) {
        CartoonScraperListResponseVO scraperListResponseVO = new CartoonScraperListResponseVO();

        scraperListResponseVO.setType(movieScraperTypeEnum.getType());
        scraperListResponseVO.setName(movieScraperTypeEnum.getMessage());

        return scraperListResponseVO;


    }
}
