package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.beust.jcommander.internal.Lists;
import com.qihong.model.entity.*;
import com.qihong.model.enums.CollectionTypeEnum;
import com.qihong.model.enums.EntityCollectionTypeEnum;
import com.qihong.model.enums.ResourceSourceTypeEnum;
import com.qihong.model.enums.orderType.CollectionOrderTypeEnum;
import com.qihong.model.mapper.CollectionsMapper;
import com.qihong.model.vo.*;
import com.qihong.service.*;
import com.qihong.utils.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.stream.Collectors;

/**
 *
 */
@Service
@Slf4j
public class CollectionsServiceImpl extends ServiceImpl<CollectionsMapper, Collections>
        implements ICollectionsService {

    @Autowired
    private ICollectionsService collectionService;

    @Autowired
    private IEntityAllCacheService entityAllCacheService;

    @Autowired
    private IEntityCollectionService entityCollectionService;
    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private ILibraryService libraryService;

    @Autowired
    private IMovieService movieService;


    @Autowired
    private ICartoonService cartoonService;

    @Autowired
    private ITvService tvService;


    @Autowired
    private ICollectionsRulesService collectionsRulesService;


    @Override
    public void checkDb(Collections collections) {
        if (collections == null) {
            return;
        }
        if (collections.getId() != null) {
            return;
        }

        Collections collectionsDb = collectionService.getByNameAndLibraryId(collections.getName(), collections.getLibraryId());

        if (collectionsDb == null) {
            collections.setThumbResourceUuid(UuidUtils.getStringUuid());
            collectionService.save(collections);
            resourceService.newResource(ResourceSourceTypeEnum.COLLECTION, collections.getThumbResourceUuid());

        } else {
            collections.setId(collectionsDb.getId());
        }
    }

    @Override
    public Collections getByNameAndLibraryId(String name, Integer libraryId) {
        return collectionService.getOne(new QueryWrapper<Collections>().eq("name", name).eq("library_id", libraryId));
    }

    @Override
    @Transactional
    public void refreshEntityAmount(Integer collectionId) {
        Collections collections = collectionService.getById(collectionId);
        long count = entityCollectionService.countByCollectionId(collectionId);
        collections.setMovieAmount(count);
        collections.setPosterVersion(collections.getPosterVersion() + 1);
        collections.setBackgroundVersion(collections.getBackgroundVersion() + 1);
        collectionService.updateById(collections);
        resourceService.newResource(ResourceSourceTypeEnum.COLLECTION, collections.getThumbResourceUuid());
    }

    @Override
    public Page<Collections> selectPage(Page<Collections> page, CollectionsVO collectionVO) {
        QueryWrapper<Collections> wrapper = this.getWrapper(collectionVO);
//        wrapper.gt("movie_amount", 1);
        return getBaseMapper().selectCollectionList(page, wrapper);
    }

    @Override
    public List<Collections> selectList(CollectionsVO collectionVO) {
        QueryWrapper<Collections> wrapper = this.getWrapper(collectionVO);
        return getBaseMapper().selectCollectionList(wrapper);
    }

    private QueryWrapper<Collections> getWrapper(CollectionsVO collectionVO) {
        QueryWrapper<Collections> wrapper = new QueryWrapper<>();
        if (collectionVO.getLibraryId() != null) {
            wrapper.eq("`collections`.library_id", collectionVO.getLibraryId());
        }
        if (collectionVO.getId() != null) {
            wrapper.eq("`collections`.id", collectionVO.getId());
        }
        if (StringUtils.isNotEmpty(collectionVO.getKeyword())) {
            wrapper.like("`collections`.name", collectionVO.getKeyword());
        }
        if (collectionVO.getUserId() != null) {
            wrapper.and(v -> v.or(vv -> vv.eq("`user_entity`.user_id", collectionVO.getUserId()))
                    .or(vv -> vv.isNull("`user_entity`.user_id"))
            );
        }
        wrapper.ne(collectionVO.getNotType() != null, "`collections`.type", collectionVO.getNotType());
        wrapper.like(StringUtils.isNotEmpty(collectionVO.getName()), "`collections`.name", collectionVO.getName());

        if (StringUtils.isNotEmpty(collectionVO.getQueryProperty1())) {
            switch (collectionVO.getQueryProperty1()) {
                case "all" -> {
                    //donothing
                }
                //刮削
                case "scraper" -> wrapper.eq("`collections`.type", 1);
                //用户
                case "user" -> wrapper.eq("`collections`.type", 2);
            }

        }
        if (!StringUtils.isEmpty(collectionVO.getOrderType())) {
            CollectionOrderTypeEnum orderTypeEnum = collectionVO.getOrderTypeEnum();
            if (collectionVO.getAsc()) {

//                wrapper.orderByAsc(orderTypeEnum.sql);
                wrapper.last(" order by " + orderTypeEnum.sql + " asc");
            } else {
//                wrapper.orderByDesc(orderTypeEnum.sql);
                wrapper.last(" order by " + orderTypeEnum.sql + " desc");
            }
        } else {
            wrapper.orderByDesc("`collections`.create_time");
        }

        return wrapper;
    }

    @Override
    public Collections getByUuid(String uuid) {
        return collectionService.getOne(new QueryWrapper<Collections>().eq("thumb_resource_uuid", uuid));
    }

    @Override
    public List<Collections> selectByLibraryIdAndTypeAndInName(Integer libraryId, CollectionTypeEnum typeEnum, List<String> filePathList) {
        if (CollectionUtils.isEmpty(filePathList)) {
            return new ArrayList<>();
        }

        return collectionService.list(new QueryWrapper<Collections>()
                .eq("library_id", libraryId)
                .eq("type", typeEnum.getType())
                .in("name", filePathList)
        );
    }

    @Override
    @Transactional
    public Collections newDirectoryCollection(Integer libraryId, String filePath) {
        Collections collections = new Collections();
        collections.setName(filePath);
        collections.setType(CollectionTypeEnum.DIRECTORY.getType());
        collections.setLibraryId(libraryId);
        collections.setThumbResourceUuid(UuidUtils.getStringUuid());
        collectionService.save(collections);

        resourceService.newResource(ResourceSourceTypeEnum.COLLECTION, collections.getThumbResourceUuid());
        return collections;
    }

    @Override
    public List<Collections> selectByLibraryId(Integer libraryId) {
        return collectionService.list(new QueryWrapper<Collections>()
                .eq("library_id", libraryId)
                .ne("type", 3)
        );
    }

    @Override
    public ResponseEntity<byte[]> getPosterResponse(Integer id, Integer width, Double quality) {
        Collections collections = collectionService.getById(id);
        if (collections != null) {
            return resourceService.getImageByteData(collections.getThumbResourceUuid(), width, quality);
        }
        return null;
    }

    @Override
    @Transactional
    public void deleteOne(Integer id) {
        collectionService.removeById(id);
        collectionsRulesService.remove(new QueryWrapper<CollectionsRules>().eq("collection_id", id));
        entityCollectionService.remove(new QueryWrapper<EntityCollection>().eq("collection_id", id));
    }

    @Override
    @Transactional
    public void refreshThumb(Integer id) {
        Collections collection = collectionService.getById(id);

        collection.setPosterVersion(collection.getPosterVersion() + 1);
        collection.setBackgroundVersion(collection.getBackgroundVersion() + 1);

        collection.setThumbResourceUuid(StringUtils.isEmpty(collection.getThumbResourceUuid()) ? UuidUtils.getStringUuid() : collection.getThumbResourceUuid());
        collection.setBackgroundResourceUuid(StringUtils.isEmpty(collection.getBackgroundResourceUuid()) ? UuidUtils.getStringUuid() : collection.getBackgroundResourceUuid());

        collectionService.updateById(collection);


        if (resourceService.countByUuid(collection.getThumbResourceUuid()) <= 0) {
            resourceService.newResource(ResourceSourceTypeEnum.COLLECTION, collection.getThumbResourceUuid());
        }
        if (resourceService.countByUuid(collection.getBackgroundResourceUuid()) <= 0) {
            resourceService.newResource(ResourceSourceTypeEnum.COLLECTION, collection.getBackgroundResourceUuid());
        }

        asyncHandleService.waitTimeAsyncHandle(oo -> messageService.notifyRefreshInfo("collection", id));

    }

    @Override
    public void ruleEdit(CollectionRuleEditRequestVO collectionRuleEditRequestVO) {

        Collections collections = collectionService.getById(collectionRuleEditRequestVO.getCollectionId());
        ValidateUtils.notNull(collections, "合集错误");
        //清空
        collectionsRulesService.remove(new QueryWrapper<CollectionsRules>().eq("collection_id", collectionRuleEditRequestVO.getCollectionId()));
        collectionsRulesService.saveRule(collectionRuleEditRequestVO.getData(), collectionRuleEditRequestVO.getCollectionId(), null);
    }

    @Override
    @Transactional
    public void edit(CollectionUpdateRequestVO collectionUpdateRequestVO) {
        Collections collections = BeanUtils.copy(collectionUpdateRequestVO, Collections.class);
        if (collectionUpdateRequestVO.getRule() != null) {
            collections.setIsAutoCollect(1);
        }
        collectionService.updateById(collections);
        //清空
        collectionsRulesService.remove(new QueryWrapper<CollectionsRules>().eq("collection_id", collectionUpdateRequestVO.getId()));
        collectionsRulesService.saveRule(collectionUpdateRequestVO.getRule(), collectionUpdateRequestVO.getId(), null);

        asyncHandleService.waitTimeAsyncHandle(oo -> messageService.notifyRefreshInfo("collection", collectionUpdateRequestVO.getId()), 500);

    }

    @Override
    public void autoRuleRunAll() {
        List<Collections> list = collectionService.list(new QueryWrapper<Collections>().eq("is_auto_collect", 1));
        for (Collections collections : list) {
            collectionService.ruleEntityRefresh(collections.getId());
        }
    }

    @Override
    public List<Collections> search(String keyword, Integer libraryId, Integer limit) {
        QueryWrapper<Collections> genreQueryWrapper = new QueryWrapper<>();
        genreQueryWrapper.like("collections.name", keyword);
        genreQueryWrapper.ne("type", 3);
        if (libraryId != null) {
            genreQueryWrapper.eq("collections.library_id", libraryId);
        }
        genreQueryWrapper.last("limit " + limit);

        return this.getBaseMapper().search(genreQueryWrapper);
    }

    @Override
    @Transactional
    public Collections add(CollectionAddRequestVO collectionAddRequestVO) {
        Collections byNameAndLibraryId = collectionService.getByNameAndLibraryId(collectionAddRequestVO.getName(), collectionAddRequestVO.getLibraryId());
        if (byNameAndLibraryId != null) {
            throw new RuntimeException("已有该合集");
        }
        Collections collections = BeanUtils.copy(collectionAddRequestVO, Collections.class);
        if (collectionAddRequestVO.getRule() != null) {
            collections.setIsAutoCollect(1);
        }

        collectionService.save(collections);
        //清空
        collectionsRulesService.remove(new QueryWrapper<CollectionsRules>().eq("collection_id", collections.getId()));
        collectionsRulesService.saveRule(collectionAddRequestVO.getRule(), collections.getId(), null);
        collectionService.refreshThumb(collections.getId());
        asyncHandleService.waitTimeAsyncHandle(oo -> messageService.notifyRefreshInfo("collection", collections.getId()), 500);

        return collections;
    }

    @Override
    @Transactional
    public void ruleEntityRefresh(Integer collectionId) {
        Collections collections = collectionService.getById(collectionId);
        CollectionRuleDataVO treeRule = collectionsRulesService.getTreeRule(collections.getId());
        if (treeRule == null) {
            return;
        }
        if (CollectionUtils.isEmpty(treeRule.getChild())) {
            return;
        }
        log.info("正在刷新合集：{}", collections.getName());
        Library library = libraryService.getById(collections.getLibraryId());
        List<EntityAllCache> entityCollectionList = entityAllCacheService.selectByLibraryId(collections.getLibraryId());
        switch (library.getTypeEnum()) {
            case MOVIE -> {

                List<Movie> list = new ArrayList<>(entityCollectionList.stream()
                        .map(v -> JsonUtils.parse(v.getData(), Movie.class))
                        .peek(v -> {
                            v.setOriginalLanguageName(BaseDataService.getChinese(v.getOriginalLanguage()));
                        })
                        .toList());
                //满足的项
                List<Movie> ruleEntity = list.stream().filter(v -> CollectionsRulesServiceImpl.check(Lists.newArrayList(treeRule), "and", v)).toList();
                log.info("满足的项:{}", ruleEntity.size());
                List<Integer> otherEntityIdList = entityCollectionService.selectByCollectionIdAndNeType(collections.getId(), EntityCollectionTypeEnum.SMART).stream().map(EntityCollection::getEntityId).toList();

                //当前已存在的
                List<EntityCollection> dbExistList = entityCollectionService.selectByCollectionIdAndType(collections.getId(), EntityCollectionTypeEnum.SMART);

                List<Integer> dbExistIdList = dbExistList.stream().map(EntityCollection::getEntityId).toList();
                //需要添加的
                List<Movie> needAddList = ruleEntity.stream()
                        .filter(v -> !dbExistIdList.contains(v.getId()))
                        .filter(v -> !otherEntityIdList.contains(v.getId()))
                        .toList();
                List<EntityCollection> needAdd = needAddList.stream()
                        .map(v -> {
                            EntityCollection entityCollection = new EntityCollection();
                            entityCollection.setType(EntityCollectionTypeEnum.SMART.getType());
                            entityCollection.setCollectionId(collectionId);
                            entityCollection.setLibraryId(collections.getLibraryId());
                            entityCollection.setEntityId(v.getId());
                            return entityCollection;
                        })
                        .toList();
                if (CollectionUtils.isNotEmpty(needAdd)) {
                    entityCollectionService.saveBatch(needAdd);
                }

                List<Integer> ruleIdList = ruleEntity.stream().map(Movie::getId).toList();
                //需要删除的
                List<Integer> needDeleteIdList = dbExistIdList.stream().filter(v -> !ruleIdList.contains(v)).collect(Collectors.toList());
                entityCollectionService.removeByEntityIdsAndTypeAndInCollectionIdList(needDeleteIdList, EntityCollectionTypeEnum.SMART, List.of(collectionId));


                //清除缓存
                needAddList.forEach(v -> movieService.clearCache(v.getId()));
                needDeleteIdList.forEach(v -> movieService.clearCache(v));


            }
            case CARTOON -> {
                List<Cartoon> list = new ArrayList<>(entityCollectionList.stream().map(v -> JsonUtils.parse(v.getData(), Cartoon.class)).toList());
                List<Cartoon> ruleEntity = list.stream().filter(v -> CollectionsRulesServiceImpl.check(Lists.newArrayList(treeRule), "and", v)).toList();
                log.info("满足的项:{}", ruleEntity.size());
                List<Integer> otherEntityIdList = entityCollectionService.selectByLibraryIdAndCollectionIdAndNeType(collections.getLibraryId(), collections.getId(), EntityCollectionTypeEnum.SMART).stream().map(EntityCollection::getEntityId).toList();
                //当前已存在的
                List<EntityCollection> dbExistList = entityCollectionService.selectByLibraryIdAndCollectionIdAndType(collections.getLibraryId(), collections.getId(), EntityCollectionTypeEnum.SMART);


                List<Integer> dbExistIdList = dbExistList.stream().map(EntityCollection::getEntityId).toList();
                //需要添加的
                List<Cartoon> needAddList = ruleEntity.stream()
                        .filter(v -> !dbExistIdList.contains(v.getId()))
                        .filter(v -> !otherEntityIdList.contains(v.getId()))
                        .toList();
                List<EntityCollection> needAdd = needAddList.stream()
                        .map(v -> {
                            EntityCollection entityCollection = new EntityCollection();
                            entityCollection.setType(EntityCollectionTypeEnum.SMART.getType());
                            entityCollection.setCollectionId(collectionId);
                            entityCollection.setLibraryId(collections.getLibraryId());
                            entityCollection.setEntityId(v.getId());
                            return entityCollection;
                        })

                        .toList();
                if (CollectionUtils.isNotEmpty(needAdd)) {
                    entityCollectionService.saveBatch(needAdd);
                }

                List<Integer> ruleIdList = ruleEntity.stream().map(Cartoon::getId).toList();
                //需要删除的
                List<Integer> needDeleteIdList = dbExistIdList.stream().filter(v -> !ruleIdList.contains(v)).collect(Collectors.toList());
                entityCollectionService.removeByLibraryIdAndEntityIdsAndTypeAndInCollectionIdList(collections.getLibraryId(), needDeleteIdList, EntityCollectionTypeEnum.SMART, List.of(collectionId));

                //清除缓存
                needAddList.forEach(v -> cartoonService.clearCache(v.getId()));
                needDeleteIdList.forEach(v -> cartoonService.clearCache(v));

            }
            case TV -> {
                List<Tv> list = new ArrayList<>(entityCollectionList.stream()
                        .map(v -> JsonUtils.parse(v.getData(), Tv.class))
                        .peek(v -> {
                            v.setOriginalLanguageName(BaseDataService.getChinese(v.getOriginalLanguage()));
                        })
                        .toList());
                //满足的项
                List<Tv> ruleEntity = list.stream().filter(v -> CollectionsRulesServiceImpl.check(Lists.newArrayList(treeRule), "and", v)).toList();
                log.info("满足的项:{}", ruleEntity.size());
                List<Integer> otherEntityIdList = entityCollectionService.selectByCollectionIdAndNeType(collections.getId(), EntityCollectionTypeEnum.SMART).stream().map(EntityCollection::getEntityId).toList();

                //当前已存在的
                List<EntityCollection> dbExistList = entityCollectionService.selectByCollectionIdAndType(collections.getId(), EntityCollectionTypeEnum.SMART);

                List<Integer> dbExistIdList = dbExistList.stream().map(EntityCollection::getEntityId).toList();
                //需要添加的
                List<Tv> needAddList = ruleEntity.stream()
                        .filter(v -> !dbExistIdList.contains(v.getId()))
                        .filter(v -> !otherEntityIdList.contains(v.getId()))
                        .toList();
                List<EntityCollection> needAdd = needAddList.stream()
                        .map(v -> {
                            EntityCollection entityCollection = new EntityCollection();
                            entityCollection.setType(EntityCollectionTypeEnum.SMART.getType());
                            entityCollection.setCollectionId(collectionId);
                            entityCollection.setLibraryId(collections.getLibraryId());
                            entityCollection.setEntityId(v.getId());
                            return entityCollection;
                        })
                        .toList();
                if (CollectionUtils.isNotEmpty(needAdd)) {
                    entityCollectionService.saveBatch(needAdd);
                }

                List<Integer> ruleIdList = ruleEntity.stream().map(Tv::getId).toList();
                //需要删除的
                List<Integer> needDeleteIdList = dbExistIdList.stream().filter(v -> !ruleIdList.contains(v)).collect(Collectors.toList());
                entityCollectionService.removeByEntityIdsAndTypeAndInCollectionIdList(needDeleteIdList, EntityCollectionTypeEnum.SMART, List.of(collectionId));


                //清除缓存
                needAddList.forEach(v -> tvService.clearCache(v.getId()));
                needDeleteIdList.forEach(v -> tvService.clearCache(v));

            }
        }

        collectionService.refreshEntityAmount(collectionId);
        collectionService.refreshThumb(collectionId);
        log.info("{}", collections);
    }

    /**
     * 生成略缩图
     */
    @Override
    public byte[] generateThumb(String uuid) {
        Collections collections = collectionService.getByUuid(uuid);

        switch (collections.getTypeEnum()) {
            case SYSTEM, CUSTOMER -> {
                return this.generateThumbByRelation(collections);
            }
            case DIRECTORY -> {
                return this.generateThumbByChildFile(collections);
            }
            default -> throw new RuntimeException("未知的类型");
        }


    }

    @Nullable
    private byte[] generateThumbByChildFile(Collections collections) {
        return null;
//
//        Library library = libraryService.getById(collections.getLibraryId());
//        byte[] data = null;
//        switch (library.getTypeEnum()) {
//            case CARTOON -> {
////TODO
//            }
//            case MOVIE -> {
//                MovieVO movieVO = new MovieVO();
//                movieVO.setChildOfPath(collections.getName());
//                movieVO.setOrder("LENGTH(`movie`.original_file_path)");
//                movieVO.setAsc(true);
//                movieVO.setLibraryId(collections.getLibraryId());
//                Page<Movie> objectPage = new Page<>();
//                objectPage.setSize(4);
//                objectPage.setCurrent(1);
//                List<Movie> movies = movieService.selectMoviePage(objectPage, movieVO).getRecords();
//                List<byte[]> imageData = movies.stream().map(v -> {
//                    if (!StringUtils.isEmpty(v.getPosterUuid())) {
//                        return null;
////   TODO                     return movieFileService.getBytesByUuid(v.getPosterUuid());
//                    } else {
//                        //TODO
//                        return null;
//                    }
//
//
//                }).filter(Objects::nonNull).toList();
//
//                if (!CollectionUtils.isEmpty(imageData)) {
//                    data = ImageUtils.generateFourImageToOne(imageData.get(0),
//                            imageData.get(Math.min(1, imageData.size() - 1)),
//                            imageData.get(Math.min(2, imageData.size() - 1)),
//                            imageData.get(Math.min(3, imageData.size() - 1)),
//                            250, 250 * library.getPosterRate() / 100
//
//                    );
//                }
//
//            }
//
//        }
//        return data;

    }

    @Nullable
    private byte[] generateThumbByRelation(Collections collections) {
        byte[] collectionImage;
        Library library = libraryService.getById(collections.getLibraryId());
        List<EntityCollection> entityCollectionList = entityCollectionService.selectByCollectionId(collections.getId());
        java.util.Collections.shuffle(entityCollectionList, new Random(collections.getPosterVersion()));
        entityCollectionList = entityCollectionList.subList(0, Math.min(entityCollectionList.size(), 4));
        List<byte[]> imageData = entityCollectionList.stream()
                .map(v -> {

                    ResponseEntity<byte[]> posterResponse = null;
                    switch (library.getTypeEnum()) {
                        case MOVIE -> posterResponse = movieService.getPosterResponse(v.getEntityId(), -1, 1.0);
                        case TV -> posterResponse = tvService.getPosterResponse(v.getEntityId(), -1, 1.0);
                        case CARTOON -> posterResponse = cartoonService.getCoverResponse(v.getEntityId(), -1, 1.0);
                    }


                    if (posterResponse != null && posterResponse.hasBody()) {
                        return posterResponse.getBody();
                    } else {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(imageData)) {
            //TODO 获取预览图
            throw new RuntimeException("无法生成");
        } else {
            int width = 1000;
            if (Objects.equals(CollectionUtils.size(imageData), 1)) {
                collectionImage = ImageUtils.resizeImage(imageData.get(0), width, width * library.getPosterRate() / 100);
            } else {
                if (Objects.equals(imageData.size(), 2)) {
                    collectionImage = ImageUtils.generateFourImageToOne(
                            imageData.get(0),
                            imageData.get(Math.min(1, imageData.size() - 1)),
                            imageData.get(Math.min(2, imageData.size() - 1)),
                            imageData.get(0),
                            width, width * library.getPosterRate() / 100
                    );
                } else if (Objects.equals(imageData.size(), 3)) {
                    collectionImage = ImageUtils.generateFourImageToOne(
                            imageData.get(0),
                            imageData.get(Math.min(1, imageData.size() - 1)),
                            imageData.get(Math.min(2, imageData.size() - 1)),
                            imageData.get(0),
                            width, width * library.getPosterRate() / 100
                    );
                } else {
                    collectionImage = ImageUtils.generateFourImageToOne(
                            imageData.get(0),
                            imageData.get(Math.min(1, imageData.size() - 1)),
                            imageData.get(Math.min(2, imageData.size() - 1)),
                            imageData.get(Math.min(3, imageData.size() - 1)),
                            width, width * library.getPosterRate() / 100
                    );
                }


            }
        }

        try {
            File tempFile = File.createTempFile(UuidUtils.getStringUuid(), ".temp");
            FileUtils.write(collectionImage, tempFile);
            resourceService.newResource(ResourceSourceTypeEnum.COLLECTION, collections.getThumbResourceUuid(), tempFile);
        } catch (Exception e) {
            log.error("error is ", e);
            return null;
        }
        return collectionImage;
    }
}




