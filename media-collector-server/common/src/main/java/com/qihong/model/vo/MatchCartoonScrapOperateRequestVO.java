package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.CartoonScraperTypeEnum;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MatchCartoonScrapOperateRequestVO {
    /**
     * 漫画id
     */
    @NotNull
    private Integer id;
    /**
     * 匹配的漫画
     */
    @NotEmpty
    private String matchedId;

    /**
     * 类型
     *
     * @see CartoonScraperTypeEnum#getType()
     */
    @NotNull
    private Integer scraperType;

    private String attach;

    @JsonIgnore
    public CartoonScraperTypeEnum getType() {
        return CartoonScraperTypeEnum.parse(scraperType);
    }
}
