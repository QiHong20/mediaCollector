package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.*;
import com.qihong.model.enums.LibraryTypeEnum;
import com.qihong.model.mapper.EntityAllCacheMapper;
import com.qihong.service.*;
import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author qihong
 */
@Service
@Slf4j
public class EntityAllCacheServiceImpl extends ServiceImpl<EntityAllCacheMapper, EntityAllCache> implements IEntityAllCacheService {

    @Autowired
    private IEntityAllCacheService entityAllCacheService;

    @Autowired
    private ILibraryService libraryService;

    @Autowired
    private IMovieService movieService;
    @Autowired
    private ITvService tvService;


    @Autowired
    private ICartoonService cartoonService;


    Map<Integer, List<EntityAllCache>> cache = new ConcurrentHashMap<>();


    @Override
    public EntityAllCache getByTypeAndEntityId(LibraryTypeEnum libraryTypeEnum, Integer movieId) {
        return entityAllCacheService.getOne(new QueryWrapper<EntityAllCache>().eq("type", libraryTypeEnum.getType()).eq("entity_id", movieId));
    }

    @Override
    public List<EntityAllCache> selectByLibraryId(Integer libraryId) {
        List<EntityAllCache> entityAllCaches = cache.getOrDefault(libraryId, new ArrayList<>());
        List<Integer> dbIdsData = entityAllCacheService.list(new QueryWrapper<EntityAllCache>()
//                        .select("id", "entity_id", "library_id", "create_time", "update_time")
                        .select("id")
                        .eq("library_id", libraryId))
                .stream()
                .map(EntityAllCache::getId)
                .toList();

        //有效的缓存
        List<EntityAllCache> validCache = new ArrayList<>(entityAllCaches.stream().filter(v -> dbIdsData.contains(v.getId())).toList());


        List<Integer> validCacheId = validCache.stream().map(EntityAllCache::getId).toList();
        List<Integer> needQueryCacheIds = dbIdsData.stream().filter(v -> !validCacheId.contains(v)).toList();
        if (CollectionUtils.isNotEmpty(needQueryCacheIds)) {
            List<EntityAllCache> queryCache = entityAllCacheService.list(new QueryWrapper<EntityAllCache>()
                    .eq("library_id", libraryId)
                    .in("id", needQueryCacheIds));
            validCache.addAll(queryCache);
        }

        Library library = libraryService.getById(libraryId);
        List<EntityAllCache> tempAdd;
        switch (library.getTypeEnum()) {
            case MOVIE -> {
                List<Integer> movieIdAllList = movieService.list(new QueryWrapper<Movie>()
                                .select("id")
                                .eq("library_id", libraryId))
                        .stream()
                        .map(Movie::getId)
                        .toList();
                List<Integer> cachedEntityIdList = validCache.stream().map(EntityAllCache::getEntityId).toList();
                List<Movie> needAddList = movieIdAllList.stream().filter(v -> !cachedEntityIdList.contains(v)).map(movieService::getAllById).toList();

                tempAdd = needAddList.stream().map(v -> {
                    EntityAllCache entityAllCache = new EntityAllCache();
                    entityAllCache.setLibraryId(libraryId);
                    entityAllCache.setType(LibraryTypeEnum.MOVIE.getType());
                    entityAllCache.setEntityId(v.getId());
                    entityAllCache.setData(JsonUtils.toJson(v));
                    return entityAllCache;
                }).toList();
            }
            case TV -> {
                List<Integer> tvIdAllList = tvService.list(new QueryWrapper<Tv>()
                                .select("id")
                                .eq("library_id", libraryId))
                        .stream()
                        .map(Tv::getId)
                        .toList();
                List<Integer> cachedEntityIdList = validCache.stream().map(EntityAllCache::getEntityId).toList();
                List<Tv> needAddList = tvIdAllList.stream().filter(v -> !cachedEntityIdList.contains(v)).map(tvService::getAllById).toList();

                tempAdd = needAddList.stream().map(v -> {
                    EntityAllCache entityAllCache = new EntityAllCache();
                    entityAllCache.setLibraryId(libraryId);
                    entityAllCache.setType(LibraryTypeEnum.TV.getType());
                    entityAllCache.setEntityId(v.getId());
                    entityAllCache.setData(JsonUtils.toJson(v));
                    return entityAllCache;
                }).toList();
            }
            case CARTOON -> {
                List<Integer> cartoonIdList = cartoonService.list(new QueryWrapper<Cartoon>()
                                .select("id")
                                .ne("type", 3)
                                .eq("library_id", libraryId))
                        .stream()
                        .map(Cartoon::getId)
                        .toList();
                List<Integer> cachedEntityIdList = validCache.stream().map(EntityAllCache::getEntityId).toList();
                List<Cartoon> needAddList = cartoonIdList.stream().filter(v -> !cachedEntityIdList.contains(v)).map(cartoonService::getAllById).toList();

                tempAdd = needAddList.stream().map(v -> {
                    EntityAllCache entityAllCache = new EntityAllCache();
                    entityAllCache.setLibraryId(libraryId);
                    entityAllCache.setType(LibraryTypeEnum.CARTOON.getType());
                    entityAllCache.setEntityId(v.getId());
                    entityAllCache.setData(JsonUtils.toJson(v));
                    return entityAllCache;
                }).toList();
            }
            default -> throw new RuntimeException("暂未实现");
        }

        cache.put(libraryId, validCache);

        List<EntityAllCache> temp = new ArrayList<>(validCache);
        temp.addAll(tempAdd);
        return temp;

    }

    @Override
    @Transactional
    public void remove(LibraryTypeEnum libraryTypeEnum, Integer entityId) {
        entityAllCacheService.remove(new QueryWrapper<EntityAllCache>().eq("type", libraryTypeEnum.getType()).eq("entity_id", entityId));
    }

    @Override
    public void remove(LibraryTypeEnum libraryTypeEnum, List<Integer> entityIdList) {
        entityAllCacheService.remove(new QueryWrapper<EntityAllCache>().eq("type", libraryTypeEnum.getType()).in("entity_id", entityIdList));

    }

    @Override
    public void add(Integer libraryId, LibraryTypeEnum libraryTypeEnum, Integer entityId, Object entity) {
        entityAllCacheService.remove(libraryTypeEnum, entityId);
        EntityAllCache entityAllCache = new EntityAllCache();
        entityAllCache.setLibraryId(libraryId);
        entityAllCache.setType(libraryTypeEnum.getType());
        entityAllCache.setEntityId(entityId);
        entityAllCache.setData(JsonUtils.toJson(entity));
        entityAllCacheService.save(entityAllCache);
    }
}
