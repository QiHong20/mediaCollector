package com.qihong.model.vo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CollectionUpdateRequestVO {

    @NotNull
    private Integer id;


    private String name;

    private String desc;

    /**
     * 规则数据
     */
    private CollectionRuleDataVO rule;

}
