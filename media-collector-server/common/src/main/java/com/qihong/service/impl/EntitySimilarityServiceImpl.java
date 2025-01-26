package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.EntitySimilarity;
import com.qihong.model.entity.Library;
import com.qihong.model.enums.EntitySimilarityTypeEnum;
import com.qihong.model.mapper.EntitySimilarityMapper;
import com.qihong.model.vo.FeatureVO;
import com.qihong.service.IEntitySimilarityService;
import com.qihong.utils.SimilarityUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.IntFunction;
import java.util.stream.Collectors;

/**
 *
 */
@Service
@Slf4j
public class EntitySimilarityServiceImpl extends ServiceImpl<EntitySimilarityMapper, EntitySimilarity>
        implements IEntitySimilarityService {

    @Autowired
    private IEntitySimilarityService entitySimilarityService;

    @Override
    public long countByLibraryAndCompareAAndCompareB(Integer libraryId, Integer compareA, Integer compareB) {
        return entitySimilarityService.count(new QueryWrapper<EntitySimilarity>()
                .eq("library_id", libraryId)
                .and(v -> v.or(vv -> vv.eq("compare_a", compareA).eq("compare_b", compareB))
                        .or(vv -> vv.eq("compare_b", compareA).eq("compare_a", compareB))
                )

        );
    }

    @Override
    public long countByLibraryIdAndCompareA(Integer libraryId, Integer compareA) {
        return entitySimilarityService.count(new QueryWrapper<EntitySimilarity>()
                .eq("library_id", libraryId)
                .eq("compare_a", compareA)
        );
    }

    @Override
    public List<Integer> selectByLibraryIdAndSimilarityTypeAndCompareACompareB(Integer libraryId, EntitySimilarityTypeEnum typeEnum, Integer id) {
        List<EntitySimilarity> entitySimilarityList = entitySimilarityService.list(new QueryWrapper<EntitySimilarity>()
                .select("id", "compare_a", "compare_b")
                .eq("similarity_type", typeEnum.getType())
                .eq("library_id", libraryId)
                .and(v -> v.or(vv -> vv.eq("compare_a", id))
                        .or(vv -> vv.eq("compare_b", id))
                )
                .last("limit 50")
                .orderByDesc("similarity")
        );
        Set<Integer> idList = new LinkedHashSet<>();
        for (EntitySimilarity entitySimilarity : entitySimilarityList) {
            idList.add(entitySimilarity.getCompareA());
            idList.add(entitySimilarity.getCompareB());
        }
        return idList.stream().filter(v -> !Objects.equals(id, v)).collect(Collectors.toList());
    }

    @Override
    public boolean saveBatch(Collection<EntitySimilarity> entityList, int batchSize) {
        this.getBaseMapper().insertBatchSomeColumn(entityList);
        return true;
    }

    @Override
    public boolean saveBatch(Collection<EntitySimilarity> entityList) {
        this.getBaseMapper().insertBatchSomeColumn(entityList);
        return true;
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void removeByLibraryIdAndSimilarityTypeAndCompareAOrB(Integer libraryId, EntitySimilarityTypeEnum typeEnum, Integer compareA) {
        entitySimilarityService.remove(new QueryWrapper<EntitySimilarity>()
                .eq("library_id", libraryId)
                .eq("similarity_type", typeEnum.getType())
                .and(v -> v.or(vv -> vv.eq("compare_a", compareA))
                        .or(vv -> vv.eq("compare_b", compareA))
                ));
    }


    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void computeSimilarity(Library library, Integer compareA, List<Integer> compareObjList, IntFunction<FeatureVO> toFeatureFun) {
        FeatureVO aFeature = toFeatureFun.apply(compareA);

        List<EntitySimilarity> entityLabelSimilarityList = new ArrayList<>();
        List<EntitySimilarity> entityNameSimilarityList = new ArrayList<>();
        int count = 0;
        for (Integer compareB : compareObjList) {

            if (Objects.equals(compareA, compareB)) {
                continue;
            }
            log.info("分析第{}个", count++);
            FeatureVO bFeature = toFeatureFun.apply(compareB);
            if (!CollectionUtils.isEmpty(aFeature.getFeatureList())) {
                //计算标签相似度
                EntitySimilarity entityLabelSimilarity = computeLabelSimilarity(library, compareA, aFeature, compareB, bFeature);
                entityLabelSimilarityList.add(entityLabelSimilarity);
            }

            //计算名称相似度
            EntitySimilarity entityNameSimilarity = computeNameSimilarity(library, compareA, aFeature, compareB, bFeature);
            entityNameSimilarityList.add(entityNameSimilarity);
        }
        //排序并保存
        this.sortAndSaveBatch(entityLabelSimilarityList, 100);
        this.sortAndSaveBatch(entityNameSimilarityList, 100);
    }

    @NotNull
    private static EntitySimilarity computeLabelSimilarity(Library library, Integer compareA, FeatureVO aFeature, Integer compareB, FeatureVO bFeature) {

        double similarity = SimilarityUtils.similarity(aFeature.getFeatureList(), bFeature.getFeatureList());

        EntitySimilarity entitySimilarity = new EntitySimilarity();
        entitySimilarity.setSimilarity(similarity);
        entitySimilarity.setSimilarityType(1);
        entitySimilarity.setType(library.getType());

        entitySimilarity.setLibraryId(library.getId());
        entitySimilarity.setCompareA(compareA);
        entitySimilarity.setCompareB(compareB);
        return entitySimilarity;
    }

    @NotNull
    private static EntitySimilarity computeNameSimilarity(Library library, Integer compareA, FeatureVO aFeature, Integer compareB, FeatureVO bFeature) {
        double similarity = SimilarityUtils.similarity(aFeature.getTitle(), bFeature.getTitle());

        EntitySimilarity entitySimilarity = new EntitySimilarity();
        entitySimilarity.setSimilarity(similarity);
        entitySimilarity.setSimilarityType(2);
        entitySimilarity.setType(library.getType());

        entitySimilarity.setLibraryId(library.getId());
        entitySimilarity.setCompareA(compareA);
        entitySimilarity.setCompareB(compareB);
        return entitySimilarity;
    }

    private void sortAndSaveBatch(List<EntitySimilarity> entitySimilarityList, Integer limit) {
        if (CollectionUtils.isEmpty(entitySimilarityList)) {
            return;

        }
        entitySimilarityList.sort((a, b) -> {
            if (Objects.equals(a.getSimilarity(), b.getSimilarity())) {
                return 0;
            }
            return a.getSimilarity() < b.getSimilarity() ? 1 : -1;
        });

        List<EntitySimilarity> entitySimilarities = entitySimilarityList.stream().filter(v -> v.getSimilarity() > 0.0d).limit(limit).toList();
        if (CollectionUtils.isEmpty(entitySimilarities)) {
            return;
        }
        entitySimilarityService.saveBatch(entitySimilarities);
    }
}




