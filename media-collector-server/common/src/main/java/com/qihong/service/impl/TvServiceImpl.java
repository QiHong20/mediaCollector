package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.dataformat.xml.ser.ToXmlGenerator;
import com.google.common.collect.Lists;
import com.qihong.exception.ServiceException;
import com.qihong.model.entity.Collections;
import com.qihong.model.entity.*;
import com.qihong.model.enums.*;
import com.qihong.model.enums.orderType.TvOrderTypeEnum;
import com.qihong.model.mapper.TvMapper;
import com.qihong.model.vo.*;
import com.qihong.model.vo.nfoxml.*;
import com.qihong.model.vo.search.douban.DoubanMovieSearchVo;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.model.vo.search.tmdb.TmdbTvDetailVo;
import com.qihong.model.vo.search.tmdb.TmdbTvExternalIdsVO;
import com.qihong.service.*;
import com.qihong.utils.*;
import com.qihong.websocket.WebsocketService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

import static com.qihong.service.impl.MovieServiceImpl.getHead;

/**
 *
 */
@Service
@Slf4j
public class TvServiceImpl extends ServiceImpl<TvMapper, Tv>
        implements ITvService {
    @Autowired
    private ITvService tvService;


    @Autowired
    private IEntityAllCacheService entityAllCacheService;

    @Autowired
    private ITvActorService tvActorService;

    @Autowired
    private ITagService tagService;

    @Autowired
    private IActorService actorService;

    @Autowired
    private IEntitySimilarityService entitySimilarityService;

    @Autowired
    private IGenreService genreService;


    @Autowired
    private IStudioService studioService;


    @Autowired
    private IEntityCollectionService entityCollectionService;

    @Autowired
    private ITvGenreService tvGenreService;

    @Autowired
    private ICollectionsService collectionsService;

    @Autowired
    private ILibraryService libraryService;

    @Autowired
    private ITvTagService tvTagService;

    @Autowired
    private ITvProducerService tvProducerService;

    @Autowired
    private ITvStudioService tvStudioService;

    @Autowired
    private IBaiduDeleteFileTaskService baiduDeleteFileTaskService;

    @Autowired
    private ITvSeasonService tvSeasonService;

    @Autowired
    private ITvEpisodeService tvEpisodeService;

    @Autowired
    private EntitySimilarityFeatureService entitySimilarityFeatureService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private IResourceBackupService resourceBackupService;

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private TmdbBaseApi tmdbBaseApi;

    @Autowired
    private DoubanApi doubanApi;

    @Autowired
    private ImdbApi imdbApi;

    @Autowired
    private WebsocketService websocketService;

    private Tv addTv(Integer libraryId, File tvDirectory) {
        log.info("发现一部电视剧：{},正在录入", tvDirectory.getAbsolutePath());
        //保存tv对象
        Tv tv = new Tv();
        //文件名
        tv.setOriginalFileName(tvDirectory.getName());
        tv.setOriginalFilePath(tvDirectory.getAbsolutePath());
        tv.setFilePath(tvDirectory.getAbsolutePath());
        tv.setFileName(tvDirectory.getName());
        tv.setParentFilePath(tvDirectory.getParentFile().getAbsolutePath());
        tv.setNewParentFilePath(tv.getParentFilePath());
        //获取影片名
        tv.setTitle(tvDirectory.getName());
        tv.setLibraryId(libraryId);
        tvService.save(tv);
        return tv;
    }

    @Override
    @Transactional
    public void markNeedAnalysisSimilarity(Integer tvId) {
        Tv tvDb = tvService.getById(tvId);
        LambdaUpdateWrapper<Tv> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(Tv::getNeedAnalysisSimilarity, 1);
        updateWrapper.eq(Tv::getId, tvId);
        tvService.update(updateWrapper);
        entitySimilarityFeatureService.removeByLibraryIdAndEntityId(tvDb.getLibraryId(), tvId);
    }

    /**
     * 新增一个电视剧，单个文件夹
     * 单独事务
     *
     * @param libraryId 库id
     * @param directory 文件夹
     */
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRES_NEW)
    public Tv newTv(Integer libraryId, File directory) {
        Tv tv = tvService.getByFilePath(directory.getAbsolutePath());

        if (tv == null) {
            log.info("文件系统发现新电视剧：{}", directory.getName());
            //生成tv对象
            tv = this.addTv(libraryId, directory);
            tv.setIsNew(true);
        }
        //收集电视剧文件
        tvService.collectTvFile(tv.getId());
        return tv;

    }

    @Override
    public void edit(TvUpdateRequestVO tvUpdateRequestVO) {
        if (CollectionUtils.size(tvUpdateRequestVO.getIdList()) == 1) {
            Tv tv = BeanUtils.copy(tvUpdateRequestVO, Tv.class);
            Integer tvId = tvUpdateRequestVO.getIdList().get(0);
            tv.setId(tvId);
            tv.setTitle(tvUpdateRequestVO.getTitle());
            tv.setOriginalTitle(tvUpdateRequestVO.getOriginalTitle());
            tv.setPlot(tvUpdateRequestVO.getPlot());
            tv.setNewParentFilePath(tvUpdateRequestVO.getNewParentFilePath());
            tvService.updateOneAndClearCache(tv);

            Tv tvDb = tvService.getById(tvId);


            List<Integer> oldTagIdList = tvTagService.selectAllByTvId(tvId).stream().map(TvTag::getTagId).toList();
            List<Integer> newTagIdList = tvUpdateRequestVO.getTagList().stream().map(Tag::from).peek(tagService::checkDb).map(Tag::getId).toList();
            RetainAllUtils.CompareOldNewList<Integer> tagCompareOldNewList = RetainAllUtils.compareForDeleteAndAdd(oldTagIdList, newTagIdList);
            tvTagService.removeByTvIdAndInTagIdList(tvId, tagCompareOldNewList.getNeedDeleteList());
            tvTagService.bindWithTagId(tvId, tagCompareOldNewList.getNeedAddList(), null, false, true);

            List<Integer> oldGenreIdList = tvGenreService.selectAllByTvId(tvId).stream().map(TvGenre::getGenreId).toList();
            List<Integer> newGenreIdList = tvUpdateRequestVO.getGenreList().stream().map(Genre::from).peek(genreService::checkDb).map(Genre::getId).toList();
            RetainAllUtils.CompareOldNewList<Integer> genreCompareOldNewList = RetainAllUtils.compareForDeleteAndAdd(oldGenreIdList, newGenreIdList);
            tvGenreService.removeByTvIdAndInGenreIdList(tvId, genreCompareOldNewList.getNeedDeleteList());
            tvGenreService.bindWithGenreId(tvId, genreCompareOldNewList.getNeedAddList(), null, false, true);


            List<Integer> oldStudioIdList = tvStudioService.selectAllByTvId(tvId).stream().map(TvStudio::getStudioId).toList();
            List<Integer> newStudioIdList = tvUpdateRequestVO.getStudioList().stream().map(Studio::from).peek(studioService::checkDb).map(Studio::getId).toList();
            RetainAllUtils.CompareOldNewList<Integer> studioCompareOldNewList = RetainAllUtils.compareForDeleteAndAdd(oldStudioIdList, newStudioIdList);
            tvStudioService.removeByTvIdAndInStudioIdList(tvId, studioCompareOldNewList.getNeedDeleteList());
            tvStudioService.bindWithStudioId(tvId, studioCompareOldNewList.getNeedAddList(), null, false, true);

//            List<Integer> oldProducerIdList = tvProducerService.selectAllByTvId(tvId).stream().map(TvProducer::getProducerId).toList();
//            List<Integer> newProducerIdList = tvUpdateRequestVO.getProducerList().stream().map(Actor::from).peek(actorService::checkDb).map(Actor::getId).toList();
//            RetainAllUtils.CompareOldNewList<Integer> producerCompareOldNewList = RetainAllUtils.compareForDeleteAndAdd(oldProducerIdList, newProducerIdList);
//            tvProducerService.removeByTvIdAndInProducerIdList(tvId, producerCompareOldNewList.getNeedDeleteList());
//            tvProducerService.bindWithProducerId(tvId, producerCompareOldNewList.getNeedAddList(), null, false);


            entityCollectionService.removeByLibraryIdEntityIdAndType(tvDb.getLibraryId(), tvId, CollectionTypeEnum.CUSTOMER);
            List<Collections> collectList = tvUpdateRequestVO.getCollectionList().stream().map(v -> Collections.from(v, tvDb.getLibraryId())).peek(collectionsService::checkDb).collect(Collectors.toList());

            entityCollectionService.bind(tvDb.getLibraryId(), tvId, collectList, CollectionTypeEnum.CUSTOMER);
        } else {
            //多个影片时，先获取公共的，然后把公共的清除，然后再根据传回来的修改

            List<Tv> tvList = tvUpdateRequestVO.getIdList().stream().map(tvService::getAllById).toList();

            Collection<TvTag> tvRetainTagList = RetainItem.getRetainCollection(tvList.stream().map(Tv::getTags).collect(Collectors.toList()));
            List<Integer> tvRetainTagIdList = tvRetainTagList.stream().map(TvTag::getTagId).collect(Collectors.toList());
            List<Integer> newTagList = tvUpdateRequestVO.getTagList().stream().map(Tag::from).peek(tagService::checkDb).map(Tag::getId).collect(Collectors.toList());
            RetainAllUtils.CompareOldNewList<Integer> tagRetainResult = RetainAllUtils.compareForDeleteAndAdd(tvRetainTagIdList, newTagList);


            Collection<TvGenre> tvRetainGenreList = RetainItem.getRetainCollection(tvList.stream().map(Tv::getGenres).collect(Collectors.toList()));
            List<Integer> tvRetainGenreIdList = tvRetainGenreList.stream().map(TvGenre::getGenreId).collect(Collectors.toList());
            List<Integer> newGenreList = tvUpdateRequestVO.getGenreList().stream().map(Genre::from).peek(genreService::checkDb).map(Genre::getId).collect(Collectors.toList());
            RetainAllUtils.CompareOldNewList<Integer> genreRetainResult = RetainAllUtils.compareForDeleteAndAdd(tvRetainGenreIdList, newGenreList);

            Collection<TvStudio> tvRetainStudioList = RetainItem.getRetainCollection(tvList.stream().map(Tv::getStudio).collect(Collectors.toList()));
            List<Integer> tvRetainStudioIdList = tvRetainStudioList.stream().map(TvStudio::getStudioId).collect(Collectors.toList());
            List<Integer> newStudioList = tvUpdateRequestVO.getStudioList().stream().map(Studio::from).peek(studioService::checkDb).map(Studio::getId).collect(Collectors.toList());
            RetainAllUtils.CompareOldNewList<Integer> studioRetainResult = RetainAllUtils.compareForDeleteAndAdd(tvRetainStudioIdList, newStudioList);

//            Collection<TvProducer> tvRetainProducerList = RetainItem.getRetainCollection(tvList.stream().map(Tv::getProducer).collect(Collectors.toList()));
//            List<Integer> tvRetainProducerIdList = tvRetainProducerList.stream().map(TvProducer::getProducerId).collect(Collectors.toList());
//            List<Integer> newProducerList = tvUpdateRequestVO.getProducerList().stream().map(Actor::from).peek(actorService::checkDb).map(Actor::getId).collect(Collectors.toList());
//            RetainAllUtils.CompareOldNewList<Integer> producerRetainResult = RetainAllUtils.compareForDeleteAndAdd(tvRetainProducerIdList, newProducerList);

            Collection<EntityCollection> entityCollections = RetainItem.getRetainCollection(tvList.stream().map(Tv::getCollections).collect(Collectors.toList()));

            List<TvTag> needSaveTagList = new ArrayList<>();
            List<TvGenre> needSaveGenreList = new ArrayList<>();
            List<TvStudio> needSaveStudioList = new ArrayList<>();
            List<EntityCollection> needSaveCollectionList = new ArrayList<>();
            int count = 1;
            List<Integer> tvIds = tvList.stream().map(Tv::getId).collect(Collectors.toList());
            tvTagService.removeByTvIdsAndInTagIdList(tvIds, tagRetainResult.getNeedDeleteList());
            tvGenreService.removeByTvIdsAndInGenreIdList(tvIds, genreRetainResult.getNeedDeleteList());
            tvStudioService.removeByTvIdsAndInStudioIdList(tvIds, studioRetainResult.getNeedDeleteList());
            List<EntityCollection> entityCollectionList = entityCollectionService.selectByLibraryIdAndEntityIds(tvList.get(0).getLibraryId(), tvIds);
            Set<Integer> needRefreshAmountCollectionId = new HashSet<>(entityCollectionList.stream().map(EntityCollection::getCollectionId).toList());
            entityCollectionService.removeByLibraryIdAndEntityIdsAndTypeAndInCollectionIdList(tvList.get(0).getLibraryId(), tvIds, EntityCollectionTypeEnum.CUSTOMER, entityCollections.stream().map(EntityCollection::getCollectionId).collect(Collectors.toList()));

            for (Tv tv : tvList) {
                //                log.info("保存标签");
//                movieTagService.removeByTvIdAndInTagIdList(movie.getId(), tagRetainResult.getNeedDeleteList());
                needSaveTagList.addAll(tvTagService.bindWithTagId(tv.getId(), tagRetainResult.getNeedAddList(), null, false, false));
//                log.info("保存类别");
//                movieGenreService.removeByTvIdAndInGenreIdList(movie.getId(), genreRetainResult.getNeedDeleteList());
                needSaveGenreList.addAll(tvGenreService.bindWithGenreId(tv.getId(), genreRetainResult.getNeedAddList(), null, false, false));
//                log.info("保存制作商");
//                movieStudioService.removeByTvIdAndInStudioIdList(movie.getId(), studioRetainResult.getNeedDeleteList());
                needSaveStudioList.addAll(tvStudioService.bindWithStudioId(tv.getId(), studioRetainResult.getNeedAddList(), null, false, false));
// TODO 角色               //保存producer
//                movieProducerService.removeByTvIdAndInProducerIdList(movie.getId(), producerRetainResult.getNeedDeleteList());
//                movieProducerService.bindWithProducerId(movie.getId(), producerRetainResult.getNeedAddList(), null, false);
//                log.info("保存收藏集");


//                movieCollectionService.removeByLibraryIdAndEntityIdsAndTypeAndInCollectionIdList(movie.getLibraryId(),movie.getId(), CollectionTypeEnum.CUSTOMER, movieCollections.stream().map(TvCollection::getCollectionId).collect(Collectors.toList()));
                EntityCollectionBindReturnVO bind = entityCollectionService.bind(tv.getLibraryId(), tv.getId(), tvUpdateRequestVO.getCollectionList().stream().map(v -> Collections.from(v, tv.getLibraryId())).peek(collectionsService::checkDb).collect(Collectors.toList()), false, CollectionTypeEnum.CUSTOMER, false);
                needSaveCollectionList.addAll(bind.getSaveList());
                needRefreshAmountCollectionId.addAll(bind.getCollectionId());
                log.info("处理第{}个,共{}个", count++, tvIds.size());

            }

            if (CollectionUtils.isNotEmpty(needSaveTagList)) {
                tvTagService.saveBatch(needSaveTagList);
            }
            if (CollectionUtils.isNotEmpty(needSaveGenreList)) {
                tvGenreService.saveBatch(needSaveGenreList);
            }
            if (CollectionUtils.isNotEmpty(needSaveStudioList)) {
                tvStudioService.saveBatch(needSaveStudioList);
            }
            if (CollectionUtils.isNotEmpty(needSaveCollectionList)) {
                entityCollectionService.saveBatch(needSaveCollectionList);
            }


            needRefreshAmountCollectionId.forEach(collectionsService::refreshEntityAmount);

            if (!StringUtils.isEmpty(tvUpdateRequestVO.getNewParentFilePath())) {
                LambdaUpdateWrapper<Tv> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.set(Tv::getNewParentFilePath, StringUtils.trim(tvUpdateRequestVO.getNewParentFilePath()));
                updateWrapper.in(Tv::getId, tvUpdateRequestVO.getIdList());
                tvService.update(updateWrapper);
            }

            entityAllCacheService.remove(LibraryTypeEnum.TV, tvUpdateRequestVO.getIdList());
        }
    }

    @Override
    public List<Tv> selectTvList(TvVO tvVO) {
        QueryWrapper<Tv> wrapper = this.getWrapper(tvVO);
        return this.baseMapper.selectTvList(wrapper, tvVO);
    }

    @Override
    public Page<Tv> selectTvPage(Page<Tv> page, TvVO tvVO) {
        QueryWrapper<Tv> wrapper = this.getWrapper(tvVO);
        return this.baseMapper.selectTvList(page, wrapper, tvVO);
    }

    private String toSqlInList(List<String> list) {

        String join = StringUtils.join(list.stream().map(v -> "'" + v + "'").toList(), ",");


        join = "(" + join + ")";

        join = join.replaceAll("\\\\", "\\\\\\\\");
        return join;
    }


    @NotNull
    private QueryWrapper<Tv> getWrapper(TvVO tvVO) {
        QueryWrapper<Tv> wrapper = new QueryWrapper<>();
        if (tvVO.getUserId() != null) {
            wrapper.and(v -> v.or(vv -> vv.eq("`user_entity`.user_id", tvVO.getUserId()))
                    .or(vv -> vv.isNull("`user_entity`.user_id"))
            );
        }
        wrapper.eq(!StringUtils.isEmpty(tvVO.getNewParentFilePath()), "`tv`.new_parent_file_path", tvVO.getNewParentFilePath());
        wrapper.eq(tvVO.getId() != null, "`tv`.id", tvVO.getId());
//            wrapper.eq("`tv_actor`.`name`", tvVO.getActorName());
        wrapper.exists(!StringUtils.isEmpty(tvVO.getActorName()), "select * from tv_actor left join actor on tv_actor.actor_id=actor.id where actor.name={0} and tv_actor.tv_id=tv.id", tvVO.getActorName());
//            wrapper.eq("`tv_actor`.`name`", tvVO.getActorName());
//        wrapper.exists(tvVO.getActorId() != null, "select * from tv_actor left join actor on tv_actor.actor_id=actor.id where actor.id={0} and tv_actor.tv_id=tv.id", tvVO.getActorId());
        if (tvVO.getActorId() != null) {
            wrapper.and(v -> v
                    .or(vv -> vv.exists("select * from tv_actor left join actor on tv_actor.actor_id=actor.id  where actor.id = {0} and tv_actor.tv_id=tv.id ", tvVO.getActorId()))
                    .or(vv -> vv.exists("select * from tv_producer  left join actor on tv_producer.producer_id=actor.id  where actor.id = {0} and tv_producer.tv_id=tv.id ", tvVO.getActorId()))
            );
        }


        wrapper.exists(!StringUtils.isEmpty(tvVO.getGenreName()), "select * from tv_genre left join genre on tv_genre.genre_id=genre.id where genre.genre={0} and tv_genre.tv_id=tv.id", tvVO.getGenreName());
//            wrapper.eq("`tv_genre`.`genre`", tvVO.getGenreName());
        wrapper.exists(tvVO.getGenreId() != null, "select * from tv_genre left join genre on tv_genre.genre_id=genre.id where genre.id={0} and tv_genre.tv_id=tv.id", tvVO.getGenreId());
//            wrapper.eq("`tv_genre`.`genre`", tvVO.getGenreName());
        if (!CollectionUtils.isEmpty(tvVO.getParentFilePathList())) {
            wrapper.exists("select * from tv_file where tv_file.parent_file_path  in " + toSqlInList(tvVO.getParentFilePathList()) + " and tv_file.tv_id=tv.id");
        }

        if (!StringUtils.isEmpty(tvVO.getChildOfPath())) {
            String parentPath = tvVO.getChildOfPath().replaceAll("\\\\", "\\\\\\\\\\\\\\\\");
            wrapper.exists("select * from tv_file where tv_file.parent_file_path  like  '" + parentPath + "%' and tv_file.tv_id=tv.id");
        }

        for (Integer actorId : tvVO.getActorIdList()) {
            wrapper.and(v -> v.or(vv -> vv.exists(String.format("select * from tv_actor  where tv_actor.actor_id = %s and tv_actor.tv_id=tv.id ", actorId)))
                    .or(vv -> vv.exists(String.format("select * from tv_producer  where tv_producer.producer_id = %s and tv_producer.tv_id=tv.id ", actorId))));
        }


        for (String actor : tvVO.getActorList()) {
            wrapper.and(v -> v.or(
                            vv -> vv.exists("select * from tv_actor left join actor on tv_actor.actor_id=actor.id  where actor.name = {0} and tv_actor.tv_id=tv.id ", actor)
                    ).or(vv -> vv.exists("select * from tv_producer  left join actor on tv_producer.producer_id=actor.id  where actor.name = {0} and tv_producer.tv_id=tv.id ", actor))
            );
        }

        wrapper.notExists(!CollectionUtils.isEmpty(tvVO.getNotActorIdList()), String.format("select * from tv_actor left join actor  on tv_actor.actor_id=actor.id where actor.id  in (%s) and tv_actor.tv_id=tv.id ",
                StringUtils.join(tvVO.getNotActorIdList(), ","))
        );


        wrapper.exists(!CollectionUtils.isEmpty(tvVO.getTagIdList()), String.format("select * from tv_tag left join tag  on tv_tag.tag_id=tag.id where tag.id in (%s) and tv_tag.tv_id=tv.id group by tv_tag.tv_id having count(1)=%s",
                StringUtils.join(tvVO.getTagIdList(), ","),
                CollectionUtils.size(tvVO.getTagIdList()))
        );


        wrapper.notExists(!CollectionUtils.isEmpty(tvVO.getNotTagIdList()), String.format("select * from tv_tag left join tag  on tv_tag.tag_id=tag.id where tag.id  in (%s) and tv_tag.tv_id=tv.id ",
                StringUtils.join(tvVO.getNotTagIdList(), ","))
        );


        wrapper.exists(!CollectionUtils.isEmpty(tvVO.getGenreIdList()), String.format("select * from tv_genre left join genre on tv_genre.genre_id=genre.id where genre.id in (%s) and tv_genre.tv_id=tv.id group by tv_genre.tv_id having count(1)=%s",
                StringUtils.join(tvVO.getGenreIdList(), ","),
                CollectionUtils.size(tvVO.getGenreIdList()))
        );


        wrapper.notExists(!CollectionUtils.isEmpty(tvVO.getNotGenreIdList()), String.format("select * from tv_genre left join genre on tv_genre.genre_id=genre.id where genre.id  in (%s) and tv_genre.tv_id=tv.id",
                StringUtils.join(tvVO.getNotGenreIdList(), ","))
        );

        wrapper.eq(tvVO.getLibraryId() != null, "`tv`.`library_id`", tvVO.getLibraryId());

        wrapper.in(!CollectionUtils.isEmpty(tvVO.getTvIdList()), "`tv`.`id`", tvVO.getTvIdList());

        wrapper.ne(tvVO.getExclude() != null, "`tv`.`id`", tvVO.getExclude());
        wrapper.last(tvVO.getLimit() != null, "limit " + tvVO.getLimit());
        wrapper.like(!StringUtils.isEmpty(tvVO.getTitle()), "`tv`.title", tvVO.getTitle());

        wrapper.ne(tvVO.getNotId() != null, "`tv`.`id`", tvVO.getNotId());
        wrapper.and(!StringUtils.isEmpty(tvVO.getKeyword()), v ->
                v.or(vv -> vv.like("lower(`tv`.title)", tvVO.getKeyword().toLowerCase()))
                        .or(vv -> vv.like("lower(`tv`.original_title)", tvVO.getKeyword().toLowerCase()))

        );
        if (!StringUtils.isEmpty(tvVO.getOrderType())) {
            TvOrderTypeEnum orderTypeEnum = tvVO.getOrderTypeEnum();
            if (tvVO.getAsc()) {

//                wrapper.orderByAsc(orderTypeEnum.sql);
                wrapper.last(" order by " + orderTypeEnum.sql + " asc");
            } else {
//                wrapper.orderByDesc(orderTypeEnum.sql);
                wrapper.last(" order by " + orderTypeEnum.sql + " desc");
            }
        } else {
            wrapper.orderByDesc("`tv`.year", "`tv`.premiered");
        }

        if (tvVO.getContinueMode() != null && tvVO.getContinueMode()) {
            wrapper.eq("`user_entity`.viewed", -1);
            wrapper.orderByDesc("`user_entity`.last_view_time");
        }
        if (tvVO.getUnViewedMode() != null && tvVO.getUnViewedMode()) {
            wrapper.isNull("`user_entity`.last_view_time").isNull("`user_entity`.viewed");
        }


        if (StringUtils.isNotEmpty(tvVO.getQueryProperty1())) {
            switch (tvVO.getQueryProperty1()) {
                case "all" -> {
                    //donothing
                }
                //未播放
                case "unViewed" -> wrapper.and(v -> v
                        .or(vv -> vv.exists("select * from user_entity  where  user_entity.entity_id=tv.id and user_entity.library_id=tv.library_id and user_entity.viewed=0"))
                        .or(vv -> vv.notExists("select * from user_entity  where  user_entity.entity_id=tv.id and user_entity.library_id=tv.library_id"))
                );
                //播放中
                case "viewing" ->
                        wrapper.exists("select * from user_entity  where  user_entity.entity_id=tv.id and user_entity.library_id=tv.library_id and user_entity.viewed=-1");
                //未匹配
                case "notMatched" -> wrapper.ne("matched", 1);
            }

        }

        String queryProperty2Property = tvVO.getQueryProperty2();
        String queryProperty2PropertyValue = tvVO.getQueryProperty2Value();
        if (StringUtils.isNotEmpty(queryProperty2Property) && StringUtils.isNotEmpty(queryProperty2PropertyValue)) {
            this.queryByProperty2(wrapper, queryProperty2Property, queryProperty2PropertyValue);

        }
        if (CollectionUtils.isNotEmpty(tvVO.getQueryProperty2List())) {
            for (PropertyValueVO propertyValueVO : tvVO.getQueryProperty2List()) {
                this.queryByProperty2(wrapper, propertyValueVO.getProperty(), propertyValueVO.getValue());
            }
        }
        return wrapper;
    }

    private void queryByProperty2(QueryWrapper<Tv> wrapper, String queryProperty2Property, String queryProperty2PropertyValue) {
        switch (queryProperty2Property) {
            case "genre" ->
                    wrapper.exists("select * from tv_genre  where tv_genre.genre_id={0} and tv_genre.tv_id=tv.id", queryProperty2PropertyValue);
            case "tag" ->
                    wrapper.exists("select * from tv_tag  where tv_tag.tag_id={0} and tv_tag.tv_id=tv.id", queryProperty2PropertyValue);
            case "studio" ->
                    wrapper.exists("select * from tv_studio  where tv_studio.studio_id={0} and tv_studio.tv_id=tv.id", queryProperty2PropertyValue);
            case "country" -> wrapper.eq("original_language", queryProperty2PropertyValue);
            case "year" -> wrapper.eq("year", queryProperty2PropertyValue);
            case "years" -> wrapper.like("year", StringUtils.remove(queryProperty2PropertyValue, "0s"));
            case "mpaa" -> wrapper.eq("mpaa", queryProperty2PropertyValue);
            case "collection" ->
                    wrapper.exists("select * from movie_collection where movie_collection.collection_id={0} and movie_collection.entity_id=tv.id ", queryProperty2PropertyValue);
            case "director" ->
                    wrapper.exists("select * from tv_producer where tv_producer.producer_id={0} and tv_producer.tv_id=tv.id and tv_producer.role='director'", queryProperty2PropertyValue);
            case "writer" ->
                    wrapper.exists("select * from tv_producer where tv_producer.producer_id={0} and tv_producer.tv_id=tv.id and tv_producer.role='writer'", queryProperty2PropertyValue);
            case "actor" ->
                    wrapper.exists("select * from tv_actor where tv_actor.actor_id={0} and tv_actor.tv_id=tv.id ", queryProperty2PropertyValue);
            case "producer" ->
                    wrapper.exists("select * from tv_producer where tv_producer.producer_id={0} and tv_producer.tv_id=tv.id and tv_producer.role='producer'", queryProperty2PropertyValue);
        }
    }

    @Override
    public String generateNfoText(Integer tvId) {
        try {

            HttpServletRequest request = SpringContextUtils.getRequest();
            boolean isWebdav;
            if (request != null) {
                if (StringUtils.contains(request.getRequestURI(), "webdav")) {
                    isWebdav = true;
                } else {
                    isWebdav = false;
                }
            } else {
                isWebdav = false;
            }


            Tv tv = tvService.getAllById(tvId);
            TvNfoXmlVO tvNfoXmlVO = TvNfoXmlVO.from(tv);
            //TODO 获取国家名字
            String chinese = BaseDataService.getChinese(tv.getOriginalLanguage());
            if (StringUtils.isNotEmpty(chinese)) {
                tvNfoXmlVO.setCountry(List.of(chinese));
            }
            tvNfoXmlVO.setShowtitle(tv.getTitle());
            tvNfoXmlVO.setOriginalTitle(tv.getOriginalTitle());
            tvNfoXmlVO.setTags(tv.getTags().stream().map(v -> BeanUtils.copy(v, MovieTagXmlVO.class)).collect(Collectors.toList()));
            tvNfoXmlVO.setGenre(tv.getGenres().stream().map(v -> BeanUtils.copy(v, MovieGenreXmlVO.class)).collect(Collectors.toList()));
            tvNfoXmlVO.setStudio(tv.getStudio().stream().map(v -> BeanUtils.copy(v, MovieStudioXmlVO.class)).collect(Collectors.toList()));

            tvNfoXmlVO.setDirector(tv.getProducer().stream().filter(v -> RoleUtils.isDirector(v.getRole())).map(TvProducer::getName).toList());
            tvNfoXmlVO.setCredits(tv.getProducer().stream().filter(v -> RoleUtils.isWriter(v.getRole())).map(TvProducer::getName).toList());


            List<TvSeason> tvSeasons = tvSeasonService.selectByTvId(tvId);
            List<TvSeasonNamedXmlVO> tvSeasonNamedXmlVOList = tvSeasons.stream().map(v -> {
                TvSeasonNamedXmlVO tvSeasonNamedXmlVO = new TvSeasonNamedXmlVO();
                tvSeasonNamedXmlVO.setNumber(v.getNumber() != null ? v.getNumber().toString() : "");
                tvSeasonNamedXmlVO.setValue("第 %s 季".formatted(v.getNumber()));
                return tvSeasonNamedXmlVO;
            }).toList();
            tvNfoXmlVO.setNamedSeasons(tvSeasonNamedXmlVOList);

            tvNfoXmlVO.setActor(tv.getActor().stream().map(v -> {
                MovieActorXmlVO copy = BeanUtils.copy(v, MovieActorXmlVO.class);
                ThumbXmlVO thumb = new ThumbXmlVO();
                if (isWebdav) {
                    String preview = getHead(request) + "/.actors/" + URLUtils.encode(v.getName()) + ".webp";
                    thumb.setValue(preview);
                    copy.setThumb(thumb);
                }

                return copy;
            }).collect(Collectors.toList()));
            tvNfoXmlVO.setProducer(tv.getProducer().stream().map(v -> {
                MovieProducerXmlVO copy = BeanUtils.copy(v, MovieProducerXmlVO.class);
                try {
                    //TODO 判断入口
                    ThumbXmlVO thumb = new ThumbXmlVO();
                    if (isWebdav) {
                        String preview = getHead(request) + "/.actors/" + URLUtils.encode(v.getName()) + ".webp";
                        thumb.setValue(preview);
                        copy.setThumb(thumb);
                    }

                } catch (Exception e) {
                    return copy;
                }
                return copy;
            }).collect(Collectors.toList()));
            tvNfoXmlVO.setPlot(StringUtils.isNotEmpty(tv.getPlot()) ? tv.getPlot() : tv.getOutline());
            tvNfoXmlVO.setDateAdded(DateUtils.format(tv.getCreateTime()));

            List<UniqueidXmlVO> uniqueidXmlVOList = new ArrayList<>();
            if (tv.getTmdbId() != null) {
                UniqueidXmlVO tmdb = new UniqueidXmlVO();
                tmdb.setType("tmdb");
                tmdb.setIsDefault(true);
                tmdb.setValue(tv.getTmdbId().toString());
                uniqueidXmlVOList.add(tmdb);
            }

            if (StringUtils.isNotEmpty(tv.getImdbId())) {
                UniqueidXmlVO imdb = new UniqueidXmlVO();
                imdb.setType("imdb");
                imdb.setValue(tv.getImdbId());
                uniqueidXmlVOList.add(imdb);
            }
            if (CollectionUtils.isEmpty(uniqueidXmlVOList)) {
                UniqueidXmlVO imdb = new UniqueidXmlVO();
                imdb.setType("unknown");
                imdb.setValue(tv.getId().toString());
                uniqueidXmlVOList.add(imdb);
            }
            tvNfoXmlVO.setUniqueidXmlVO(uniqueidXmlVOList);
            List<ThumbXmlVO> thumbXmlVOList = new ArrayList<>();

            int posterIndex = 0;
            if (isWebdav) {
                for (int i = 0; i < tv.getMovieFiles().size(); i++) {
                    MovieFile file = tv.getMovieFiles().get(i);
                    if (file.getMovieFileType() == MovieFileTypeEnum.POSTER) {

                        ThumbXmlVO thumbXmlPoster = new ThumbXmlVO();
                        thumbXmlPoster.setAspect("poster");
                        String thirdFileName = file.getThirdFileName(posterIndex++);
                        String preview = getHead(request) + "/" + thirdFileName;
                        thumbXmlPoster.setValue(preview);
                        thumbXmlVOList.add(thumbXmlPoster);
                    }
                }
            }


// TODO logo           ThumbXmlVO thumbXmlClearLog = new ThumbXmlVO();
//            thumbXmlClearLog.setAspect("poster");
//            thumbXmlClearLog.setValue("poster.webp");
//            thumbXmlClearLog.setPreview("poster.webp");
//            thumbXmlVOList.add(thumbXmlClearLog);
            tvNfoXmlVO.setThumbXmlVO(thumbXmlVOList);


            List<TvSeasonThumbXmlVO> tvSeasonThumbXmlVOList = new ArrayList<>();


            if (isWebdav) {
                for (TvSeason tvSeason : tvSeasons) {

                    List<MovieFile> seasonMovieFileList = movieFileService.selectByOnlyTvIdAndSeasonId(tvId, tvSeason.getId());
                    int tvSeasonPosterIndex = 0;
                    for (int i = 0; i < seasonMovieFileList.size(); i++) {
                        MovieFile file = seasonMovieFileList.get(i);
                        if (file.getMovieFileType() == MovieFileTypeEnum.POSTER) {

                            TvSeasonThumbXmlVO thumbXmlPoster = new TvSeasonThumbXmlVO();
                            thumbXmlPoster.setAspect("poster");
                            thumbXmlPoster.setSeason(tvSeason.getNumber() != null ? tvSeason.getNumber().toString() : "");
                            thumbXmlPoster.setType("season");
                            String thirdFileName = file.getThirdFileName(tvSeasonPosterIndex++);
                            String preview = getHead(request) + "/" + thirdFileName;
                            thumbXmlPoster.setValue(preview);
                            tvSeasonThumbXmlVOList.add(thumbXmlPoster);
                        }
                    }
                }
            }


// TODO logo           ThumbXmlVO thumbXmlClearLog = new ThumbXmlVO();
//            thumbXmlClearLog.setAspect("poster");
//            thumbXmlClearLog.setValue("poster.webp");
//            thumbXmlClearLog.setPreview("poster.webp");
//            thumbXmlVOList.add(thumbXmlClearLog);
            tvNfoXmlVO.setTvSeasonthumb(tvSeasonThumbXmlVOList);

            FanartThumbXmlVO fanartThumbXmlVO = new FanartThumbXmlVO();
            ArrayList<String> fanartList = new ArrayList<>();
            int backgroundIndex = 0;
            int jacketImageIndex = 0;
            if (isWebdav) {
                for (int i = 0; i < tv.getMovieFiles().size(); i++) {
                    MovieFile file = tv.getMovieFiles().get(i);
                    if (file.getMovieFileType() == MovieFileTypeEnum.BACKGROUND) {
                        String thirdFileName = file.getThirdFileName(backgroundIndex++);
                        String preview = getHead(request) + "/" + thirdFileName;
                        fanartList.add(preview);
                    } else if (file.getMovieFileType() == MovieFileTypeEnum.JACKET_IMG) {
                        String thirdFileName = file.getThirdFileName(jacketImageIndex++);
                        String preview = getHead(request) + "/" + thirdFileName;
                        fanartList.add(preview);
                    }
                }
            }
            fanartThumbXmlVO.setThumb(fanartList);
            tvNfoXmlVO.setFanartThumbXmlVOS(fanartThumbXmlVO);


            XmlMapper xmlMapper = new XmlMapper();
            xmlMapper.configure(ToXmlGenerator.Feature.WRITE_XML_DECLARATION, true);
            return xmlMapper.writerWithDefaultPrettyPrinter().writeValueAsString(tvNfoXmlVO);
        } catch (Exception e) {
            log.error("error is ", e);
            throw new RuntimeException(e);
        }
    }


    @Override
    @Transactional
    public void removeOne(Integer tvId, Boolean clearMovieFile) {
        tvService.removeById(tvId);
        tvSeasonService.removeByTvId(tvId);
        tvEpisodeService.removeByTvId(tvId);

        if (clearMovieFile) {
            List<MovieFile> tvFileList = movieFileService.selectByTvId(tvId);
            tvFileList.forEach(v -> resourceBackupService.setNeedDelete(v.getUuid(), BackupFileTypeEnum.MOVIE_FILE.getType()));
            movieFileService.remove(new QueryWrapper<MovieFile>().eq("tv_id", tvId));

//            movieFileService.remove(new QueryWrapper<MovieFile>().eq("tv_id", tvId).eq("type", MovieFileTypeEnum.VIDEO.getType()));
//            movieFileService.update(new LambdaUpdateWrapper<MovieFile>().eq(MovieFile::getTvId, tvId)
//                    .set(MovieFile::getTvId, null)
//                    .set(MovieFile::getTvSeasonId, null)
//                    .set(MovieFile::getTvEpisodeId, null)
//            );

//TODO             subtitleInfoService.remove(new QueryWrapper<SubtitleInfo>().eq("tv_id", tvId));
//            audioInfoService.remove(new QueryWrapper<AudioInfo>().eq("tv_id", tvId));
//            videoInfoService.remove(new QueryWrapper<VideoInfo>().eq("tv_id", tvId));
//            moviePreviewService.remove(new QueryWrapper<MoviePreview>().eq("tv_id", tvId));
        }

        tvActorService.remove(new QueryWrapper<TvActor>().eq("tv_id", tvId));
//        tvCollectionService.remove(new QueryWrapper<TvCollection>().eq("tv_id", tvId));
//        tvProducerService.remove(new QueryWrapper<TvProducer>().eq("tv_id", tvId));
        tvGenreService.remove(new QueryWrapper<TvGenre>().eq("tv_id", tvId));
//        tvStudioService.remove(new QueryWrapper<TvStudio>().eq("tv_id", tvId));
        tvTagService.remove(new QueryWrapper<TvTag>().eq("tv_id", tvId));
//        entitySimilarityService.removeByLibraryIdAndSimilarityTypeAndCompareAOrB(tv.getLibraryId(), EntitySimilarityTypeEnum.NAME, tvId);
//        entitySimilarityService.removeByLibraryIdAndSimilarityTypeAndCompareAOrB(tv.getLibraryId(), EntitySimilarityTypeEnum.PROPERTY, tvId);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public MovieFile newTvFile(Integer libraryId, File file) {
        if (file.isDirectory()) {
            return null;
        }
        MovieFile movieFile = movieFileService.newLocalTvFile(libraryId, file);
        log.info("保存成功 {}", file.getName());
        return movieFile;
    }

    @Override
    public void analysisMovieFile(Integer movieFileId) {
        MovieFile movieFile = movieFileService.getById(movieFileId);
        if (movieFile == null) {
            log.error("未找到该文件:{}", movieFileId);

            return;
        }
        if (Objects.equals(movieFile.getSource(), MovieFileSourceEnum.NETWORK.getType())) {
            movieFile.setIsNew(0);
            movieFileService.updateById(movieFile);
            return;
        }

        switch (movieFile.getMovieFileType()) {
            case NFO -> { //TODO 分析该nfo
//                tvService.loadFromNfo(tv.getId(), movieFile.getId());
            }
            case SUBTITLE -> {
//                subtitleInfoService.newExternalSubtitle(movie, movieFile);
            }
            case VIDEO -> {
                log.info("初始化：{}", movieFile.getFileName());
                // 检查并更新影片文件
                movieFileService.updateFileInfo(movieFile.getId());
                log.debug("新影片完成保存");
            }
        }
        movieFile.setIsNew(0);
        movieFileService.updateById(movieFile);
    }

    @Override
    public Tv getByFilePath(String filePath) {
        return tvService.getOne(new QueryWrapper<Tv>().eq("file_path", filePath));
    }

    @Override
    @Transactional
    public void fileOrganize(Integer tvId) {
        Tv tv = tvService.getById(tvId);
        String fileName = tv.getTitle();
        log.info("正在整理电视剧：{}", fileName);

        //父文件
        File parentFile = new File(tv.getNewParentFilePath());

        //预整理
        List<MovieFile> movieFiles = movieFileService.selectByTvId(tvId);

        //预整理
        this.checkPath(parentFile, movieFiles);
        //整理
        this.moveFile(movieFiles);

        for (MovieFile movieFile : movieFiles) {
            if (Objects.equals(movieFile.getSource(), MovieFileSourceEnum.NETWORK.getType()) && Objects.equals(movieFile.getDownloaded(), 1)) {
                movieFile.setSource(MovieFileSourceEnum.LOCAL.getType());
                movieFileService.updateById(movieFile);
            }
        }

        tv.setParentFilePath(tv.getNewParentFilePath());
        String canSaveFileName = FileUtils.getCanSaveFileName(tv.getTitle());
        tv.setFileName(canSaveFileName);
        tv.setFilePath(new File(tv.getNewParentFilePath(), canSaveFileName).getAbsolutePath());
        tvService.updateOneAndClearCache(tv);


        List<TvSeason> tvSeasonList = tvSeasonService.selectByTvId(tv.getId());


        for (TvSeason tvSeason : tvSeasonList) {

            String s = StringUtils.leftPad(tvSeason.getNumber().toString(), 2, "0");
            String newFileName = "Season " + s;
            tvSeason.setFilePath(new File(tv.getFilePath(), newFileName).getAbsolutePath());

            tvSeasonService.updateById(tvSeason);
        }


        List<MovieFile> nfoList = movieFileService.selectByTvIdAndType(tvId, MovieFileTypeEnum.NFO);
        nfoList.forEach(v -> resourceBackupService.setNeedDelete(v.getUuid(), BackupFileTypeEnum.MOVIE_FILE.getType()));
        nfoList.stream().map(MovieFile::getFilePath).map(File::new).forEach(File::delete);
        nfoList.forEach(movieFileService::removeById);
        tvService.reGenerateNfoFile(tvId);

    }

    private void handleMoveTempFile(MovieFile movieFile) {
        File newFile = new File(movieFile.getTempFilePath());
        FileUtils.mkdirParentFile(newFile);
        File oldFile = new File(movieFile.getOldFilePath());
        boolean flag = oldFile.renameTo(newFile);
        if (!flag) {
            log.error("移动文件发生异常{} to{}", oldFile.getAbsolutePath(), newFile.getAbsolutePath());
        }
    }

    private String getMovieFileIndex(MovieFile movieFile) {
        long index = 0;


        if (movieFile.getTvId() != null) {
            index += movieFile.getTvId() * 1000000;
        }

        if (movieFile.getTvSeasonId() != null) {
            index += movieFile.getTvSeasonId() * 1000;
        }
        if (movieFile.getTvEpisodeId() != null) {
            index += movieFile.getTvEpisodeId();
        }
        return index + "." + movieFile.getMovieFileType().getType();
    }

    private void checkPath(File parentFile, List<MovieFile> movieFiles) {
        Map<String, Integer> movieFileTypeToAmount = new HashMap<>();
        movieFiles.sort(Comparator.comparing(MovieFile::getSort));
        for (MovieFile movieFile : movieFiles) {
            if (Objects.equals(movieFile.getSource(), MovieFileSourceEnum.NETWORK.getType())) {
                if (!Objects.equals(movieFile.getDownloaded(), 1)) {
                    throw new ServiceException("有网络文件未下载完成");
                }

            } else {
                movieFile.setOldFilePath(movieFile.getFilePath());
                movieFile.setTempFilePath(new File(parentFile, UuidUtils.getStringUuid()).getAbsolutePath());
            }


            Integer index = movieFileTypeToAmount.computeIfAbsent(getMovieFileIndex(movieFile), v -> 0);
            int sort = ++index;
            movieFileTypeToAmount.put(getMovieFileIndex(movieFile), sort);
            movieFile.setSort(sort);
            movieFileService.setNewTvFileName(movieFile, parentFile, sort);
            movieFileService.updateById(movieFile);
            resourceBackupService.setNeedMove(movieFile.getUuid(), BackupFileTypeEnum.MOVIE_FILE.getType());

        }
        Set<String> oldFilePathList = movieFiles.stream().map(MovieFile::getOldFilePath).filter(StringUtils::isNotEmpty).collect(Collectors.toSet());
        //检测
        for (MovieFile movieFile : movieFiles) {
            //已上传百度云则跳过检测
            if (resourceBackupService.isBackup(movieFile.getUuid(), BackupFileTypeEnum.MOVIE_FILE.getType())) {
                continue;
            }
            if (Objects.equals(movieFile.getSource(), MovieFileSourceEnum.NETWORK.getType())) {
                if (!Objects.equals(movieFile.getDownloaded(), 1)) {
                    throw new ServiceException("有网络文件未下载完成");
                }
            }
            if (!Objects.equals(movieFile.getSource(), MovieFileSourceEnum.NETWORK.getType())) {
                if (!new File(movieFile.getOldFilePath()).exists()) {
                    log.error("移动失败，源文件缺失：{}", movieFile.getOldFilePath());
                    throw new RuntimeException("移动失败，源文件缺失");
                }
            }

            //检测
            if (new File(movieFile.getFilePath()).exists() && !oldFilePathList.contains(movieFile.getFilePath())) {
                log.error("移动失败，目标地址已存在文件：{}", movieFile.getFilePath());
                throw new RuntimeException("移动失败，目标地址已存在文件");
            }
        }


    }

    private void moveFile(List<MovieFile> movieFiles) {
        //先重命名临时名
        for (MovieFile movieFile : movieFiles) {
            if (movieFile.getSourceTypeEnum() == MovieFileSourceEnum.NETWORK) {
                continue;
            }
            this.handleMoveTempFile(movieFile);

        }
        for (MovieFile movieFile : movieFiles) {
            if (movieFile.getSourceTypeEnum() == MovieFileSourceEnum.NETWORK) {
                movieFileService.handleMoveNetworkFile(movieFile);
            } else {
                movieFileService.handleMoveLocalFile(movieFile);
            }
        }
        movieFiles.stream()
                .map(MovieFile::getOldFilePath)
                .filter(Objects::nonNull)
                .map(File::new)
                .map(File::getParentFile)
                .forEach(FileUtils::tryDeleteEmptyDirectory);
    }

    @Override
    public void reGenerateNfoFile(Integer tvId) {
        //TODO
    }

    @Override
    public Tv getAllById(Integer tvId) {
        return tvService.getAllById(tvId, true);
    }

    @Override
    public Tv getAllById(Integer tvId, Boolean useCache) {
        if (useCache) {
            EntityAllCache entityAllCache = entityAllCacheService.getByTypeAndEntityId(LibraryTypeEnum.TV, tvId);
            if (entityAllCache != null) {
                return JsonUtils.parse(entityAllCache.getData(), Tv.class);
            }
        }

        Tv tv = tvService.getById(tvId);
        if (tv == null) {
            return null;
        }
        List<Runnable> tasks = new ArrayList<>(Lists.newArrayList(
                () -> tv.setMovieFiles(movieFileService.selectByOnlyTvId(tvId)),
                () -> tv.setActor(tvActorService.selectAllByTvId(tvId)),
                () -> tv.setTags(tvTagService.selectAllByTvId(tvId)),
                () -> tv.setStudio(tvStudioService.selectAllByTvId(tvId)),
                () -> tv.setGenres(tvGenreService.selectAllByTvId(tvId)),
                () -> tv.setCollections(entityCollectionService.selectAllByLibraryIdAndEntityId(tv.getLibraryId(), tvId)),
                () -> tv.setProducer(tvProducerService.selectAllByTvId(tvId))
        ));
        asyncHandleService.runSameWebTaskSync(tasks);

        asyncHandleService.runMovieSingleQueueTask((o) -> entityAllCacheService.add(tv.getLibraryId(), LibraryTypeEnum.TV, tv.getId(), tv));


        return tv;


    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void computeSimilarity(Integer libraryId) {
        Library library = libraryService.getById(libraryId);
        List<Tv> tvList = tvService.list(new QueryWrapper<Tv>()
                .eq("need_analysis_similarity", 1)
                .eq("library_id", libraryId));


        for (Tv compareA : tvList) {
            log.info("正在分析：library_id：{}，id:{}", libraryId, compareA.getId());
            entitySimilarityService.removeByLibraryIdAndSimilarityTypeAndCompareAOrB(library.getId(), EntitySimilarityTypeEnum.NAME, compareA.getId());
            entitySimilarityService.removeByLibraryIdAndSimilarityTypeAndCompareAOrB(library.getId(), EntitySimilarityTypeEnum.PROPERTY, compareA.getId());
            tvService.computeSimilarity(library, compareA);
            compareA.setNeedAnalysisSimilarity(0);
            tvService.updateById(compareA);
            log.info("分析结束：library_id：{}，id:{}", libraryId, compareA);

        }
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void computeSimilarity(Library library, Tv compareATv) {
        Integer compareA = compareATv.getId();
        List<Integer> compareBList = tvService.list(new QueryWrapper<Tv>()
                .eq("library_id", compareATv.getLibraryId())).stream().map(Tv::getId).toList();
        entitySimilarityService.computeSimilarity(library, compareA, compareBList, tvService::getFeature);
    }

    @Override
    public List<Tv> selectByLibraryId(Integer id) {
        return tvService.list(new QueryWrapper<Tv>().eq("library_id", id).orderByDesc("create_time"));
    }

    /**
     * 获取特征值
     */
    @Override
    @Transactional
    public FeatureVO getFeature(Integer tvA) {
        Tv tv = tvService.getOne(new LambdaQueryWrapper<Tv>().eq(Tv::getId, tvA).select(Tv::getId, Tv::getTitle, Tv::getLibraryId));
        FeatureVO featureVO = new FeatureVO();
        featureVO.setTitle(tv.getTitle());
        EntitySimilarityFeature entitySimilarityFeature = entitySimilarityFeatureService.getByLibraryIdAndEntityId(tv.getLibraryId(), tv.getId());
        if (entitySimilarityFeature != null) {
            featureVO.setFeatureList(JsonUtils.parse(entitySimilarityFeature.getFeatureData(), new TypeReference<List<String>>() {
            }));
            return featureVO;
        }
        tv = tvService.getAllById(tvA);
        // 添加指标
        List<String> genreAList = tv.getGenres().stream().map(TvGenre::getGenre).toList();
        Set<String> featureA = new HashSet<>(genreAList);

        List<String> tagList = tv.getTags().stream().map(TvTag::getTag).toList();
        featureA.addAll(tagList);

        List<String> actorList = tv.getActor().stream().map(TvActor::getName).limit(3).toList();
        featureA.addAll(actorList);

        List<String> studioList = tv.getStudio().stream().map(TvStudio::getStudio).limit(3).toList();
        featureA.addAll(studioList);

        List<String> featureList = featureA.stream().toList();
        entitySimilarityFeature = new EntitySimilarityFeature();
        entitySimilarityFeature.setEntityId(tvA);
        entitySimilarityFeature.setLibraryId(tv.getLibraryId());
        entitySimilarityFeature.setFeatureData(JsonUtils.toJson(featureList));
        entitySimilarityFeatureService.save(entitySimilarityFeature);
        featureVO.setFeatureList(featureList);
        return featureVO;
    }

    /**
     * 收集电视剧文件
     *
     * @param tvId 电视剧id
     */
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void collectTvFile(Integer tvId) {
        Tv tv = tvService.getById(tvId);
        log.info("正在收集电视剧文件：{}", tv.getFilePath());
        File file = new File(tv.getFilePath());
        if (!file.exists()) {
            log.error("文件夹不存在{}", tv.getFilePath());
            return;
        }
        //收集季文件
        log.info("正在收集{}的季文件", tv.getTitle());
        List<File> seasonDirectoryList = Arrays.stream(Objects.requireNonNull(file.listFiles(File::isDirectory))).toList();
        for (File seasonDirectory : seasonDirectoryList) {
            try {
                TvSeason tvSeason = tvSeasonService.newSeason(tv, seasonDirectory);
                log.info("正在收集{}的第{}季的剧集文件", tv.getTitle(), tvSeason.getNumber());
                tvEpisodeService.collectTvEpisodeFile(tvSeason.getId(), seasonDirectory);
                log.info("正在收集{}的第{}季的季文件", tv.getTitle(), tvSeason.getNumber());
                tvSeasonService.collectTvSeasonFile(tvSeason.getId(), seasonDirectory);
            } catch (Exception e) {
                log.error("error is ", e);
            }
        }
        //收集电视剧文件
        log.info("正在收集{}的电视剧文件", tv.getTitle());
        List<File> tvFileList = Arrays.stream(Objects.requireNonNull(file.listFiles(v -> !v.isDirectory()))).toList();
        for (File tvFile : tvFileList) {
            MovieFile tvMovieFile = movieFileService.getByFilePath(tvFile.getAbsolutePath());

            if (tvMovieFile == null) {
                tvMovieFile = tvService.newTvFile(tv.getLibraryId(), tvFile);
            }
            if (tvMovieFile.getTvId() == null) {
                tvMovieFile.setTvId(tv.getId());
                movieFileService.updateById(tvMovieFile);
            }
        }


    }

    @Override
    public ResponseEntity<byte[]> getPosterResponse(Integer tvId, Integer width, Double quality) {
        MovieFile movieFile = movieFileService.getByTvIdAndType(tvId, MovieFileTypeEnum.POSTER);
        if (movieFile != null) {
            return resourceService.getImageByteData(movieFile.getUuid(), width, quality);
        }
        return null;
    }

    @Override
    public ResponseEntity<byte[]> getBackgroundResponse(Integer tvId, Integer width, Double quality) {
        MovieFile movieFile = movieFileService.getByTvIdAndType(tvId, MovieFileTypeEnum.BACKGROUND);
        if (movieFile != null) {
            return resourceService.getImageByteData(movieFile.getUuid(), width, quality);
        }
        movieFile = movieFileService.getByTvIdAndType(tvId, MovieFileTypeEnum.JACKET_IMG);
        if (movieFile != null) {
            return resourceService.getImageByteData(movieFile.getUuid(), width, quality);
        }
        return null;
    }

    @Override
    public List<String> getMpaaList(Integer libraryId) {
        //TODO
        return List.of();
    }

    @Override
    public List<String> getYearList(Integer libraryId) {
        return this.getBaseMapper().getYearList(libraryId);
    }

    @Override
    public List<String> getYearsList(Integer libraryId) {
        return this.getBaseMapper().getYearsList(libraryId);

    }

    @Override
    public void updateOneAndClearCache(Tv tv) {
        tvService.updateById(tv);
        tvService.clearCache(tv.getId());
    }

    @Override
    public Tv getByLibraryIdAndTitle(Integer libraryId, String title) {
        return tvService.getOne(new QueryWrapper<Tv>().eq("library_id", libraryId).eq("title", title));
    }

    @Transactional
    @Override
    public void clearCache(Integer tvId) {
        entityAllCacheService.remove(LibraryTypeEnum.TV, tvId);
    }

    @Override
    public void refreshRate(Integer tvId) {
        Tv tv = tvService.getById(tvId);
        log.info("正在更新电视剧{}的评分", tv.getTitle());
        updateTmdbRate(tv);
        updateImdbRate(tv);
        updateDoubanRate(tv);
        tv.setRateRefreshLastTime(new Date());

        tvService.updateOneAndClearCache(tv);
    }

    private void updateTmdbRate(Tv tv) {
        try {
            if (tv.getTmdbId() == null) {
                return;
            }

            TmdbTvDetailVo tvDetail = tmdbBaseApi.getTvDetail(tv.getTmdbId());
            tv.setTmdbRate(tvDetail.getVoteAverage());
            tv.setTmdbRateCount(tvDetail.getVoteCount());
        } catch (Exception e) {
            log.error("error is", e);
        }
    }

    private void updateImdbRate(Tv tv) {
        try {
            if (tv.getImdbId() == null && tv.getTmdbId() == null) {
                return;
            }
            if (tv.getImdbId() == null && tv.getTmdbId() != null) {
                //获取imdbId
                TmdbTvExternalIdsVO tvExternalIds = tmdbBaseApi.getTvExternalIds(tv.getTmdbId());
                tv.setImdbId(tvExternalIds.getImdbId());
            }

            if (tv.getImdbId() == null) {
                return;
            }

            ImdbApi.ImdbDetailVO tvDetail = imdbApi.getTvDetail(tv.getImdbId());
            tv.setImdbRate(tvDetail.getRate());
            tv.setImdbRateCount(tvDetail.getRateCount());
        } catch (Exception e) {
            log.error("error is", e);
        }
    }


    private void updateDoubanRate(Tv tv) {
        try {
            if (tv.getDoubanId() == null && tv.getImdbId() == null) {
                return;
            }
            if (tv.getDoubanId() == null && tv.getImdbId() != null) {
                //获取豆瓣id
                SearchPage<DoubanMovieSearchVo> doubanMovieSearchVoSearchPage = doubanApi.searchMovie(tv.getImdbId(), 1);
                if (CollectionUtils.isEmpty(doubanMovieSearchVoSearchPage.getResults()) || CollectionUtils.size(doubanMovieSearchVoSearchPage.getResults()) != 1) {
                    return;
                }

                tv.setDoubanId(Integer.parseInt(doubanMovieSearchVoSearchPage.getResults().get(0).getId()));

            }
            if (tv.getDoubanId() == null) {
                return;
            }
            DoubanDetailVO doubanDetailVO = doubanApi.getMovieDetail(tv.getDoubanId());
            tv.setDoubanRate(doubanDetailVO.getAggregateRating().getRatingValue());
            tv.setDoubanRateCount(doubanDetailVO.getAggregateRating().getRatingCount());
        } catch (Exception e) {
            log.error("error is", e);
        }

    }


}




