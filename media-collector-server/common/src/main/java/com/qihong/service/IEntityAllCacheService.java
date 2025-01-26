package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.EntityAllCache;
import com.qihong.model.enums.LibraryTypeEnum;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IEntityAllCacheService extends IService<EntityAllCache> {

    EntityAllCache getByTypeAndEntityId(LibraryTypeEnum libraryTypeEnum, Integer movieId);


    @Transactional
    void remove(LibraryTypeEnum libraryTypeEnum, Integer entityId);


    @Transactional
    void remove(LibraryTypeEnum libraryTypeEnum, List<Integer> entityIdList);

    void add(Integer libraryId, LibraryTypeEnum libraryTypeEnum, Integer entityId, Object entity);

    List<EntityAllCache> selectByLibraryId(Integer libraryId);
}
