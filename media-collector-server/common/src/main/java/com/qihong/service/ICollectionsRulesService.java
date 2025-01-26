package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.CollectionsRules;
import com.qihong.model.vo.CollectionRuleDataVO;

import java.util.List;

/**
 *
 */
public interface ICollectionsRulesService extends IService<CollectionsRules> {
    /**
     * 递归保存
     */
    void saveRule(CollectionRuleDataVO data, Integer collectionId, Long parentId);

    CollectionRuleDataVO getTreeRule(Integer collectionId);

    List<CollectionsRules> selectByCollectionsId(Integer collectionId);
}
