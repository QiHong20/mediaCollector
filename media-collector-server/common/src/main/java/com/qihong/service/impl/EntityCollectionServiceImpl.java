package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.Collections;
import com.qihong.model.entity.EntityCollection;
import com.qihong.model.enums.CollectionTypeEnum;
import com.qihong.model.enums.EntityCollectionTypeEnum;
import com.qihong.model.mapper.EntityCollectionMapper;
import com.qihong.model.vo.EntityCollectionBindReturnVO;
import com.qihong.service.ICollectionsService;
import com.qihong.service.IEntityCollectionService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 *
 */
@Service
public class EntityCollectionServiceImpl extends ServiceImpl<EntityCollectionMapper, EntityCollection>
        implements IEntityCollectionService {
    @Autowired
    private IEntityCollectionService entityCollectionService;

    @Autowired
    private ICollectionsService collectionService;

    @Override
    public boolean saveBatch(Collection<EntityCollection> entityList) {
        this.getBaseMapper().insertBatchSomeColumn(entityList);
        return true;
    }

    @Override
    public List<EntityCollection> selectAllByLibraryIdAndEntityId(Integer libraryId, Integer entityId) {
        QueryWrapper<EntityCollection> wrapper = new QueryWrapper<>();
        wrapper.eq("`movie_collection`.entity_id", entityId);
        wrapper.eq("`movie_collection`.library_id", libraryId);
        return this.getBaseMapper().selectAllList(wrapper);
    }


    @Override
    @Transactional
    public void removeByLibraryIdEntityIdAndType(Integer libraryId, Integer entityId, CollectionTypeEnum collectionTypeEnum) {
        entityCollectionService.remove(new QueryWrapper<EntityCollection>()

                .eq("library_id", libraryId)
                .eq("entity_id", entityId)
                .eq("type", collectionTypeEnum.getType()));
    }


    @Override
    @Transactional
    public void removeByLibraryIdAndMovieIdAndTypeAndInCollectionIdList(Integer libraryId, Integer entityId, CollectionTypeEnum collectionTypeEnum, List<Integer> collectionIdList) {
        if (CollectionUtils.isEmpty(collectionIdList)) {
            return;
        }
        entityCollectionService.remove(new QueryWrapper<EntityCollection>()
                .eq("library_id", libraryId)
                .eq("entity_id", entityId)
                .in("collection_id", collectionIdList)
                .eq("type", collectionTypeEnum.getType()));

    }

    @Override
    @Transactional
    public void removeByLibraryIdAndEntityIdsAndTypeAndInCollectionIdList(Integer libraryId, List<Integer> entityIds, EntityCollectionTypeEnum entityCollectionTypeEnum, List<Integer> collectionIdList) {
        if (CollectionUtils.isEmpty(collectionIdList)) {
            return;
        }
        if (CollectionUtils.isEmpty(entityIds)) {
            return;
        }
        entityCollectionService.remove(new QueryWrapper<EntityCollection>()
                .eq("library_id", libraryId)
                .in("entity_id", entityIds)
                .in("collection_id", collectionIdList)
                .eq("type", entityCollectionTypeEnum.getType()));

    }

    @Override
    public void removeByEntityIdsAndTypeAndInCollectionIdList(List<Integer> entityIds, EntityCollectionTypeEnum entityCollectionTypeEnum, List<Integer> collectionIdList) {
        if (CollectionUtils.isEmpty(collectionIdList)) {
            return;
        }
        if (CollectionUtils.isEmpty(entityIds)) {
            return;
        }
        entityCollectionService.remove(new QueryWrapper<EntityCollection>()
                .in("entity_id", entityIds)
                .in("collection_id", collectionIdList)
                .eq("type", entityCollectionTypeEnum.getType()));
    }

    @Override
    public List<EntityCollection> selectByLibraryIdAndEntityId(Integer libraryId, Integer entityId) {
        return entityCollectionService.list(new QueryWrapper<EntityCollection>()
                .eq("library_id", libraryId)
                .eq("entity_id", entityId));
    }

    @Override
    public List<EntityCollection> selectByLibraryId(Integer libraryId) {
        return entityCollectionService.list(new QueryWrapper<EntityCollection>()
                .eq("library_id", libraryId));
    }

    @Override
    public long countByCollectionIdAndLibraryIdAndMovieIdAndType(Integer collectionsId, Integer libraryId, Integer entityId, EntityCollectionTypeEnum entityCollectionTypeEnum) {
        return entityCollectionService.count(new QueryWrapper<EntityCollection>()
                .eq("collections_id", collectionsId)
                .eq("library_id", libraryId)
                .eq("type", entityCollectionTypeEnum.getType())
                .eq("entity_id", entityId)
        );
    }

    @Override
    public List<EntityCollection> selectByLibraryIdAndEntityIds(Integer libraryId, List<Integer> entityIds) {
        return entityCollectionService.list(new QueryWrapper<EntityCollection>()
                .eq("library_id", libraryId)
                .in("entity_id", entityIds)
        );
    }

    @Override
    public void removeByLibraryIdAndCollectionIdAndType(Integer libraryId, Integer collectionsId, EntityCollectionTypeEnum entityCollectionTypeEnum) {
        entityCollectionService.remove(new QueryWrapper<EntityCollection>()
                .eq("library_id", libraryId)
                .eq("collection_id", collectionsId)
                .eq("type", entityCollectionTypeEnum.getType())
        );
    }


    @Override
    public List<EntityCollection> selectByLibraryIdAndCollectionIdAndNeType(Integer libraryId, Integer collectionsId, EntityCollectionTypeEnum entityCollectionTypeEnum) {
        return entityCollectionService.list(new QueryWrapper<EntityCollection>()
                .eq("library_id", libraryId)
                .eq("collection_id", collectionsId)
                .ne("type", entityCollectionTypeEnum.getType())
        );
    }

    @Override
    public List<EntityCollection> selectByCollectionIdAndNeType(Integer collectionsId, EntityCollectionTypeEnum entityCollectionTypeEnum) {
        return entityCollectionService.list(new QueryWrapper<EntityCollection>()
                .eq("collection_id", collectionsId)
                .ne("type", entityCollectionTypeEnum.getType())
        );
    }

    @Override
    public List<EntityCollection> selectByLibraryIdAndCollectionIdAndType(Integer libraryId, Integer collectionsId, EntityCollectionTypeEnum entityCollectionTypeEnum) {
        return entityCollectionService.list(new QueryWrapper<EntityCollection>()
                .eq("library_id", libraryId)
                .eq("collection_id", collectionsId)
                .eq("type", entityCollectionTypeEnum.getType())
        );
    }

    @Override
    public List<EntityCollection> selectByCollectionIdAndType(Integer collectionId, EntityCollectionTypeEnum entityCollectionTypeEnum) {
        return entityCollectionService.list(new QueryWrapper<EntityCollection>()
                .eq("collection_id", collectionId)
                .eq("type", entityCollectionTypeEnum.getType())
        );
    }

    @Override
    public long countByCollectionIdAndLibraryIdAndMovieId(Integer collectionsId, Integer libraryId, Integer entityId) {
        return entityCollectionService.count(new QueryWrapper<EntityCollection>()
                .eq("collection_id", collectionsId)
                .eq("library_id", libraryId)
                .eq("entity_id", entityId)
        );
    }

    @Override
    public long countByCollectionId(Integer collectionId) {
        return entityCollectionService.count(new QueryWrapper<EntityCollection>().eq("collection_id", collectionId));
    }

    @Override
    public List<EntityCollection> selectByCollectionId(Integer collectionId) {
        return entityCollectionService.list(new QueryWrapper<EntityCollection>().eq("collection_id", collectionId));

    }

    @Override
    @Transactional
    public void bind(Integer libraryId, Integer entityId, List<Collections> collectionsList, Boolean needClear, CollectionTypeEnum typeEnum) {
        entityCollectionService.bind(libraryId, entityId, collectionsList, needClear, typeEnum, true);
    }

    @Override
    @Transactional
    public EntityCollectionBindReturnVO bind(Integer libraryId, Integer entityId, List<Collections> collectionsList, Boolean needClear, CollectionTypeEnum typeEnum, Boolean needSave) {

        List<EntityCollection> entityCollections = entityCollectionService.selectByLibraryIdAndEntityId(libraryId, entityId);
        List<Integer> oldIds = entityCollections.stream().map(EntityCollection::getCollectionId).toList();

        if (needClear) {
            entityCollectionService.removeByLibraryIdEntityIdAndType(libraryId, entityId, typeEnum);
        }

        List<EntityCollection> saveList = new ArrayList<>();

        for (Collections collections : collectionsList) {
            EntityCollection entityCollection = new EntityCollection();
            entityCollection.setCollectionId(collections.getId());
            entityCollection.setLibraryId(collections.getLibraryId());
            entityCollection.setEntityId(entityId);
            entityCollection.setType(typeEnum.getType());
            if (entityCollectionService.countByCollectionIdAndLibraryIdAndMovieId(collections.getId(), collections.getLibraryId(), entityId) <= 0) {
                saveList.add(entityCollection);
                if (needSave) {
                    entityCollectionService.save(entityCollection);
                }
            }

        }

        List<Integer> newIds = collectionsList.stream().map(Collections::getId).toList();
        Collection<Integer> retainList = CollectionUtils.retainAll(oldIds, newIds);
        ArrayList<Integer> list = new ArrayList<>();
        list.addAll(oldIds);
        list.addAll(newIds);
        list.removeAll(retainList);


        if (needSave) {
            list.forEach(collectionService::refreshEntityAmount);
        }

        EntityCollectionBindReturnVO entityCollectionBindReturnVO = new EntityCollectionBindReturnVO();
        entityCollectionBindReturnVO.setSaveList(saveList);
        entityCollectionBindReturnVO.setCollectionId(list);
        return entityCollectionBindReturnVO;
    }

    @Override
    public void bind(Integer libraryId, Integer entityId, List<Collections> collectionsList, CollectionTypeEnum typeEnum) {
        entityCollectionService.bind(libraryId, entityId, collectionsList, true, typeEnum);
    }
}




