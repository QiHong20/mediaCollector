package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.CartoonScraperTypeEnum;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CartoonOnlineDownloadOperateRequestVO {

    /**
     * 匹配的id
     */
    @NotEmpty
    private String matchedId;

    @NotNull
    private Integer libraryId;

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
