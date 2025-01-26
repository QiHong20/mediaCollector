package com.qihong.model.vo;

import com.qihong.model.vo.enums.RuleConditionOperatorEnum;
import lombok.Data;

@Data
public class RuleConditionVO {
    /**
     * 值
     */
    private Object value;

    /**
     * 字段
     */
    private String field;
    /**
     * 操作
     *
     * @see RuleConditionOperatorEnum#getOperator()
     */
    private String operator;


    public RuleConditionOperatorEnum operatorEnum() {

        return RuleConditionOperatorEnum.parse(operator);
    }


}
