package com.qihong.model.vo;

import lombok.Data;

@Data
public class CollectionAddRequestVO {
    /**
     * 库id
     */
    private Integer libraryId;


    private String name;

    private String desc;

    /**
     * 规则数据
     */
    private CollectionRuleDataVO rule;

}
