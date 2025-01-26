package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.EntitySimilarityFeature;

/**
 *
 */
public interface EntitySimilarityFeatureService extends IService<EntitySimilarityFeature> {

    void removeByLibraryIdAndEntityId(Integer libraryId, Integer entityId);

    EntitySimilarityFeature getByLibraryIdAndEntityId(Integer libraryId, Integer entityId);
}
