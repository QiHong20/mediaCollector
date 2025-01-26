package com.qihong.service;

import com.alibaba.druid.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.Collections;
import com.qihong.model.entity.CollectionsRules;
import com.qihong.model.mapper.CollectionsRulesMapper;
import com.qihong.model.vo.CollectionRuleDataVO;
import com.qihong.model.vo.RuleConditionVO;
import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 *
 */
@Service
@Slf4j
public class CollectionsRulesServiceImpl extends ServiceImpl<CollectionsRulesMapper, CollectionsRules>
        implements ICollectionsRulesService {

    @Autowired
    private ICollectionsRulesService collectionsRulesService;

    @Autowired
    private ICollectionsService collectionsService;

    @Override
    @Transactional
    public void saveRule(CollectionRuleDataVO data, Integer collectionId, Long parentId) {
        if (data == null) {
            return;
        }
        Collections collections = collectionsService.getById(collectionId);

        CollectionsRules collectionsRules = new CollectionsRules();
        collectionsRules.setType(data.getType());
        collectionsRules.setCollectionId(collectionId);
        collectionsRules.setParentId(parentId);
        collectionsRules.setLibraryId(collections.getLibraryId());
        collectionsRules.setOperator(data.getOperator());
        if (data.getCondition() != null) {
            collectionsRules.setCondition(JsonUtils.toJson(data.getCondition()));
        }

        collectionsRulesService.save(collectionsRules);
        if (CollectionUtils.isNotEmpty(data.getChild())) {
            data.getChild().forEach(v -> collectionsRulesService.saveRule(v, collectionId, collectionsRules.getId()));
        }
    }

    @Override
    public List<CollectionsRules> selectByCollectionsId(Integer collectionId) {
        return collectionsRulesService.list(new QueryWrapper<CollectionsRules>().eq("collection_id", collectionId));
    }

    @Override
    public CollectionRuleDataVO getTreeRule(Integer collectionId) {
        List<CollectionsRules> collectionsRulesList = collectionsRulesService.selectByCollectionsId(collectionId);
        List<CollectionRuleDataVO> voList = collectionsRulesList.stream().map(CollectionRuleDataVO::from).toList();
        for (CollectionRuleDataVO collectionsRules : voList) {
            for (CollectionRuleDataVO collectionsRules2 : voList) {
                if (Objects.equals(collectionsRules2.getParentId(), collectionsRules.getId())) {
                    collectionsRules.getChild().add(collectionsRules2);
                }
            }
        }
        List<CollectionRuleDataVO> list = voList.stream().filter(v -> v.getParentId() == null).toList();
        return CollectionUtils.isNotEmpty(list) ? list.get(0) : null;
    }


    /**
     * @param collectionsRules 规则列表
     * @param operator         当前规则列表所属操作类型
     * @param data             check的数据
     * @return true 匹配成功 false 匹配失败
     */
    public static boolean check(List<CollectionRuleDataVO> collectionsRules, String operator, Object data) {
        Boolean nowRes = null;
        for (CollectionRuleDataVO collectionsRule : collectionsRules) {
            if (Objects.equals(collectionsRule.getType(), 2)) {
                RuleConditionVO condition = collectionsRule.getCondition();
                ExpressionParser parser = new SpelExpressionParser();
                Expression expression = parser.parseExpression(condition.getField());
                Object value = expression.getValue(data);
                log.debug(JsonUtils.toJson(value));
                boolean check = condition.operatorEnum().check(value, condition.getValue());
                nowRes = computeLogic(nowRes, check, operator);
            } else {
                nowRes = computeLogic(nowRes, check(collectionsRule.getChild(), collectionsRule.getOperator(), data), operator);
            }
        }
        return nowRes;
    }

    public static Boolean computeLogic(Boolean source, Boolean target, String operator) {
        if (source == null) {
            return target;
        }
        if (StringUtils.equalsIgnoreCase(operator, "and")) {
            return source && target;
        } else if (StringUtils.equalsIgnoreCase(operator, "or")) {
            return source || target;
        } else {
            throw new RuntimeException("未知的操作类型");
        }


    }
}




