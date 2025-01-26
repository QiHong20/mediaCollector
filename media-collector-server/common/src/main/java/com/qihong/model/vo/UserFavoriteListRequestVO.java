package com.qihong.model.vo;

import com.qihong.model.enums.orderType.MovieOrderTypeEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class UserFavoriteListRequestVO extends PageRequestVO {


    /**
     * 库id
     */
    private Integer libraryId;

    @NotNull
    private Integer type;
    /**
     * 关键词
     */
    private String keyword;


    /**
     * 排除的id
     */
    private Integer exclude;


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
     * 属性2组合
     */
    private List<PropertyValueVO> queryProperty2List;


}
