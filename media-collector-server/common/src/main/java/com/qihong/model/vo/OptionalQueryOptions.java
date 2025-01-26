package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.model.vo.enums.RuleConditionOperatorEnum;
import com.qihong.model.vo.rule.FileSize;
import com.qihong.model.vo.rule.Resolution;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class OptionalQueryOptions {
    /**
     * 字段名称
     */
    private String fieldName;
    /**
     * 字段
     */
    private String field;


    /**
     * 操作类型 String  Number
     */
    private String operatorType;
    /**
     * 查询接口
     */
    private String queryUrl;
    /**
     * 查询key
     */
    private String queryKey;

    /**
     * 查询Select接口
     */
    private String selectUrl;
    /**
     * 查询Select key
     */
    private String selectKey;


    @Data
    public static class OperatorType {
        private String value;
        private String name;
    }

    @JsonProperty("operator")
    public List<OperatorType> operator() {
        List<RuleConditionOperatorEnum> ruleConditionOperatorEnumList = new ArrayList<>();

        switch (operatorType) {
            case "String" -> ruleConditionOperatorEnumList = RuleConditionOperatorEnum.typeOperators(String.class);
            case "Number" -> ruleConditionOperatorEnumList = RuleConditionOperatorEnum.typeOperators(Number.class);
            case "List" -> ruleConditionOperatorEnumList = RuleConditionOperatorEnum.typeOperators(List.class);
            case "Date" -> ruleConditionOperatorEnumList = RuleConditionOperatorEnum.typeOperators(Date.class);
            case "Boolean" -> ruleConditionOperatorEnumList = RuleConditionOperatorEnum.typeOperators(Boolean.class);
            case "Resolution" ->
                    ruleConditionOperatorEnumList = RuleConditionOperatorEnum.typeOperators(Resolution.class);
            case "FileSize" -> ruleConditionOperatorEnumList = RuleConditionOperatorEnum.typeOperators(FileSize.class);
        }
        return ruleConditionOperatorEnumList.stream().map(v -> {
            OperatorType operatorType1 = new OperatorType();
            operatorType1.setName(v.getOperatorLabel());
            operatorType1.setValue(v.getOperator());
            return operatorType1;
        }).collect(Collectors.toList());

    }

    /**
     * 值
     */
    private String value;


}
