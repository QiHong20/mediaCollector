package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.entity.Cartoon;
import com.qihong.model.enums.orderType.CartoonOrderTypeEnum;
import lombok.Data;

import java.util.List;

/**
 * 漫画表
 */
@Data
public class CartoonVO extends Cartoon {

    private List<Integer> typeList;

    private String keyword;

    /**
     * 是否正序
     */
    private Boolean asc;

    private List<Integer> cartoonIdList;

    private List<Integer> tagIdList;

    private List<Integer> authorIdList;


    private List<Integer> notTagIdList;

    private List<Integer> notAuthorIdList;


    private List<String> parentFilePathList;

    private Integer notId;


    private Integer userId;

    private Integer limit;

    private Boolean isSimpleData = false;


    /**
     * @see CartoonOrderTypeEnum#type
     */
    private String orderType;

    private Boolean unViewedMode;

    private Boolean continueMode;

    private List<Integer> notIdList;

    /**
     * 合集显示模式 1 资料库中隐藏合集 2 资料库中显示合集,但不显示合集中的项 3 资料库中合集和项都显示
     */
    private Integer collectionMode;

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

    @JsonIgnore
    public CartoonOrderTypeEnum getOrderTypeEnum() {

        return CartoonOrderTypeEnum.parse(this.getOrderType());
    }
}
