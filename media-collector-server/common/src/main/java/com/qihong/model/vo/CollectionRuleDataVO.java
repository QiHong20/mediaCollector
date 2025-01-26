package com.qihong.model.vo;

import com.qihong.model.entity.CollectionsRules;
import com.qihong.utils.BeanUtils;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class CollectionRuleDataVO {

    private Long id;
    /**
     * 类型  1 规则组  2 规则
     */
    private Integer type;

    private Long parentId;
    /**
     * 集合id
     */
    private Integer collectionId;
    /**
     * 规则条件
     */
    private RuleConditionVO condition;

    /**
     * 逻辑操作符 AND/OR
     */
    private String operator;

    private List<CollectionRuleDataVO> child = new ArrayList<>();

    public static CollectionRuleDataVO from(CollectionsRules collectionsRules) {
        CollectionRuleDataVO collectionRuleDataVO = BeanUtils.copy(collectionsRules, CollectionRuleDataVO.class);
        collectionRuleDataVO.setCondition(collectionsRules.getConditionVO());
        return collectionRuleDataVO;
    }
}
