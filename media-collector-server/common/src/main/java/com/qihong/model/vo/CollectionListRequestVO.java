package com.qihong.model.vo;

import com.qihong.model.enums.orderType.MovieOrderTypeEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CollectionListRequestVO extends PageRequestVO {
    @NotNull
    private Integer libraryId;

    private String name;

    private String keyword;
    /**
     * 属性1
     */
    private String queryProperty1;
    /**
     * 属性2
     */
    private String queryProperty2;
    /**
     * 属性2 Value
     */
    private String queryProperty2Value;
    /**
     * 排序字段
     */
    private String order;
    /**
     * 是否正序
     */
    private Boolean asc;


    /**
     * @see MovieOrderTypeEnum#type
     */
    private String orderType;
}
