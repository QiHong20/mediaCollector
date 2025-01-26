package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.CartoonScraperTypeEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
public class CartoonMatchListRequestVO {
    /**
     * 漫画名称
     */
    private String title;
    /**
     * 搜索类型
     *
     * @see CartoonScraperTypeEnum#getType()
     */
    @NotNull
    private Integer scraperType;

    private Integer page = 1;

    private Integer libraryId;

    @JsonIgnore
    public CartoonScraperTypeEnum getType() {
        return CartoonScraperTypeEnum.parse(scraperType);
    }
}
