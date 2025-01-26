package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.EntitySimilarityFeature;
import com.qihong.model.mapper.EntitySimilarityFeatureMapper;
import com.qihong.service.EntitySimilarityFeatureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 */
@Service
public class EntitySimilarityFeatureServiceImpl extends ServiceImpl<EntitySimilarityFeatureMapper, EntitySimilarityFeature>
        implements EntitySimilarityFeatureService {

    @Autowired
    private EntitySimilarityFeatureService entitySimilarityFeatureService;


    @Override
    public void removeByLibraryIdAndEntityId(Integer libraryId, Integer entityId) {
        entitySimilarityFeatureService.remove(new QueryWrapper<EntitySimilarityFeature>().eq("library_id", libraryId).eq("entity_id", entityId));
    }

    @Override
    public EntitySimilarityFeature getByLibraryIdAndEntityId(Integer libraryId, Integer entityId) {
        return entitySimilarityFeatureService.getOne(new QueryWrapper<EntitySimilarityFeature>().eq("library_id", libraryId).eq("entity_id", entityId));
    }
}




