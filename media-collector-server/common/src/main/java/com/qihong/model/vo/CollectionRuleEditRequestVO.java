package com.qihong.model.vo;

import lombok.Data;

@Data
public class CollectionRuleEditRequestVO {

    /**
     * 合集id
     */
    private Integer collectionId;
    /**
     * 规则数据
     */
    private CollectionRuleDataVO data;


}
