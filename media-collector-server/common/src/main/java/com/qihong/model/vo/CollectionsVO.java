package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.entity.Collections;
import com.qihong.model.enums.orderType.CollectionOrderTypeEnum;
import lombok.Data;

/**
 * @TableName collection
 */
@Data
public class CollectionsVO extends Collections {

    private Integer notType;

    private Integer userId;

    /**
     * @see CollectionOrderTypeEnum#type
     */
    private String orderType;

    /**
     * 属性1
     */
    private String queryProperty1;
    /**
     * 是否正序
     */
    private Boolean asc = false;
    /**
     * 属性2
     */
    private String queryProperty2;
    /**
     * 属性2 Value
     */
    private String queryProperty2Value;

    private String keyword;


    @JsonIgnore
    public CollectionOrderTypeEnum getOrderTypeEnum() {

        return CollectionOrderTypeEnum.parse(this.getOrderType());
    }
}
