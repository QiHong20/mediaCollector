package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.Collections;
import com.qihong.model.entity.EntityCollection;
import com.qihong.model.enums.CollectionTypeEnum;
import com.qihong.model.enums.EntityCollectionTypeEnum;
import com.qihong.model.vo.EntityCollectionBindReturnVO;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 *
 */
public interface IEntityCollectionService extends IService<EntityCollection> {


    @Transactional
    void removeByLibraryIdEntityIdAndType(Integer libraryId, Integer entityId, CollectionTypeEnum collectionTypeEnum);

    void removeByLibraryIdAndMovieIdAndTypeAndInCollectionIdList(Integer libraryId, Integer entityId, CollectionTypeEnum collectionTypeEnum, List<Integer> collectionIdList);

    void removeByLibraryIdAndEntityIdsAndTypeAndInCollectionIdList(Integer libraryId, List<Integer> entityIds, EntityCollectionTypeEnum entityCollectionTypeEnum, List<Integer> collectionIdList);

    long countByCollectionIdAndLibraryIdAndMovieId(Integer collectionsId, Integer libraryId, Integer entityId);

    long countByCollectionId(Integer collectionId);

    List<EntityCollection> selectByCollectionId(Integer collectionId);

    List<EntityCollection> selectAllByLibraryIdAndEntityId(Integer libraryId, Integer entityId);


    @Transactional
    void bind(Integer libraryId, Integer entityId, List<Collections> collectionsList, Boolean needClear, CollectionTypeEnum typeEnum);

    EntityCollectionBindReturnVO bind(Integer libraryId, Integer entityId, List<Collections> collectionsList, Boolean needClear, CollectionTypeEnum typeEnum, Boolean needSave);

    void bind(Integer libraryId, Integer entityId, List<Collections> collectionsList, CollectionTypeEnum typeEnum);

    List<EntityCollection> selectByLibraryIdAndEntityId(Integer libraryId, Integer entityId);

    List<EntityCollection> selectByLibraryId(Integer libraryId);

    long countByCollectionIdAndLibraryIdAndMovieIdAndType(Integer collectionsId, Integer libraryId, Integer entityId, EntityCollectionTypeEnum entityCollectionTypeEnum);

    List<EntityCollection> selectByLibraryIdAndEntityIds(Integer libraryId, List<Integer> entityIds);

    void removeByLibraryIdAndCollectionIdAndType(Integer libraryId, Integer collectionsId, EntityCollectionTypeEnum entityCollectionTypeEnum);

    void removeByEntityIdsAndTypeAndInCollectionIdList(List<Integer> needDeleteIdList, EntityCollectionTypeEnum entityCollectionTypeEnum, List<Integer> collectionId);

    List<EntityCollection> selectByLibraryIdAndCollectionIdAndNeType(Integer libraryId, Integer collectionsId, EntityCollectionTypeEnum entityCollectionTypeEnum);

    List<EntityCollection> selectByCollectionIdAndNeType(Integer collectionsId, EntityCollectionTypeEnum entityCollectionTypeEnum);


    List<EntityCollection> selectByLibraryIdAndCollectionIdAndType(Integer libraryId, Integer collectionsId, EntityCollectionTypeEnum entityCollectionTypeEnum);

    List<EntityCollection> selectByCollectionIdAndType(Integer collectionId, EntityCollectionTypeEnum entityCollectionTypeEnum);

}
