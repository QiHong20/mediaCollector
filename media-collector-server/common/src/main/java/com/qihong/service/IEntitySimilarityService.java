package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.EntitySimilarity;
import com.qihong.model.entity.Library;
import com.qihong.model.enums.EntitySimilarityTypeEnum;
import com.qihong.model.vo.FeatureVO;

import java.util.List;
import java.util.function.IntFunction;

/**
 *
 */
public interface IEntitySimilarityService extends IService<EntitySimilarity> {

    long countByLibraryAndCompareAAndCompareB(Integer libraryId, Integer compareA, Integer compareB);

    long countByLibraryIdAndCompareA(Integer libraryId, Integer compareA);

    List<Integer> selectByLibraryIdAndSimilarityTypeAndCompareACompareB(Integer libraryId, EntitySimilarityTypeEnum property, Integer id);

    void removeByLibraryIdAndSimilarityTypeAndCompareAOrB(Integer libraryId, EntitySimilarityTypeEnum typeEnum, Integer compareA);


    void computeSimilarity(Library library, Integer compareA, List<Integer> compareObjList, IntFunction<FeatureVO> toFeatureFun);

}
