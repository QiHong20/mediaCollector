package com.qihong.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qihong.annotations.ModifyData;
import com.qihong.model.entity.*;
import com.qihong.model.enums.CollectionTypeEnum;
import com.qihong.model.enums.ResourceSourceTypeEnum;
import com.qihong.model.enums.orderType.CollectionOrderTypeEnum;
import com.qihong.model.vo.*;
import com.qihong.service.*;
import com.qihong.utils.BeanUtils;
import com.qihong.utils.DateUtils;
import com.qihong.utils.UuidUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/collection")
@Slf4j
public class CollectionController extends BaseController {


    @Autowired
    private ICollectionsService collectionsService;

    @Autowired
    private ICollectionsRulesService collectionsRulesService;

    @Autowired
    private IEntityCollectionService entityCollectionService;

    @Autowired
    private IMovieService movieService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private ICartoonService cartoonService;

    @Autowired
    private ITvService tvService;

    @Autowired
    private IResourceService resourceService;

    @PostMapping("list")
    public Result<PageResultVO<CollectionListResponseVO>> page(@RequestBody @Validated CollectionListRequestVO collectionListRequestVO) {
        Page<Collections> page = new Page<>(collectionListRequestVO.getPage(), collectionListRequestVO.getPageSize());
        CollectionsVO collectionVO = BeanUtils.copy(collectionListRequestVO, CollectionsVO.class);
        collectionVO.setNotType(3);
        collectionVO.setUserId(this.getUserId());
        page = collectionsService.selectPage(page, collectionVO);
        return success(new PageResultVO<>(page.getRecords().stream()
                .peek(v -> this.setExtendProperty(v, collectionListRequestVO))
                .map(CollectionListResponseVO::from).collect(Collectors.toList()), page.getTotal()));
    }

    private void setExtendProperty(Collections collections, CollectionListRequestVO collectionListRequestVO) {
        CollectionOrderTypeEnum parse = CollectionOrderTypeEnum.parse(collectionListRequestVO.getOrderType());
        if (parse == null) {
            return;
        }
        collections.setExtendPropertyType(parse.type);
        switch (parse) {
            case CreateTime -> collections.setExtendProperty(DateUtils.formatSince(collections.getCreateTime()));
            case UpdateTime -> collections.setExtendProperty(DateUtils.formatSince(collections.getUpdateTime()));
            case Amount -> {
                collections.setExtendProperty((collections.getMovieAmount() != null ? collections.getMovieAmount() : 0) + "部");
            }
        }
    }

    @GetMapping("info/{id}")
    public Result<CollectionListResponseVO> list(@PathVariable Integer id) {

        CollectionsVO collectionVO = new CollectionsVO();
        collectionVO.setId(id);
        collectionVO.setUserId(this.getUserId());
        List<Collections> collectionsList = collectionsService.selectList(collectionVO);


        Collections collections = collectionsList.get(0);
        Library library = libraryService.getById(collections.getLibraryId());



        if (StringUtils.isEmpty(collections.getBackgroundResourceUuid())) {
            collections.setBackgroundResourceUuid(UuidUtils.getStringUuid());
            collectionsService.updateById(collections);
            resourceService.newResource(ResourceSourceTypeEnum.COLLECTION, collections.getBackgroundResourceUuid());
        }
        CollectionRuleDataVO collectionsRules = collectionsRulesService.getTreeRule(id);

        return success(CollectionListResponseVO.from(collections, library,collectionsRules));
    }


    @PostMapping("rule/edit")
    @ModifyData
    public Result<Void> ruleEdit(@RequestBody @Validated CollectionRuleEditRequestVO collectionRuleEditRequestVO) {
        collectionsService.ruleEdit(collectionRuleEditRequestVO);
        return success();
    }

    /**
     * 自动规则实体刷新（重新收录
     */
    @PostMapping("/{id}/rule/entity/refresh")
    @ModifyData
    public Result<Void> ruleEntityRefresh(@PathVariable Integer id) {
        collectionsService.ruleEntityRefresh(id);
        return success();
    }


//    @GetMapping("rule/{id}")
//    public Result<CollectionRuleDataVO> ruleEdit(@PathVariable Integer id) {
//        CollectionRuleDataVO collectionsRules = collectionsRulesService.getTreeRule(id);
//        return success(collectionsRules);
//    }

    @PostMapping("refreshThumb/{id}")
    @ModifyData
    public Result<Void> refreshThumb(@PathVariable Integer id) {
        collectionsService.refreshThumb(id);
        return success();
    }

    @PostMapping("delete/{id}")
    @ModifyData
    public Result<Void> delete(@PathVariable Integer id) {
        collectionsService.deleteOne(id);
        asyncHandleService.waitTimeAsyncHandle((o) -> messageService.notifyDeleteEntity("actorImages", id));
        return success();
    }

    /**
     * 合集添加
     */
    @PostMapping("add")
    @ModifyData
    public Result<Integer> add(@RequestBody @Validated CollectionAddRequestVO collectionAddRequestVO) {
        Collections add = collectionsService.add(collectionAddRequestVO);
        return success(add.getId());

    }

    /**
     * 合集修改
     */
    @PostMapping("update")
    @ModifyData
    public Result<Void> update(@RequestBody @Validated CollectionUpdateRequestVO collectionUpdateRequestVO) {
        collectionsService.edit(collectionUpdateRequestVO);
        return success();

    }


    /**
     * 合集实体列表
     */
    @PostMapping("{id}/entity/list")
    public Result<List<? extends EntityListResponseVO>> movieList(@PathVariable Integer id) {
        Collections collections = collectionsService.getById(id);
        Library library = libraryService.getById(collections.getLibraryId());
        List<EntityCollection> entityCollectionList = entityCollectionService.selectByCollectionId(id);

        switch (library.getTypeEnum()) {
            case MOVIE -> {
                MovieVO movieVO = new MovieVO();
                movieVO.setMovieIdList(entityCollectionList.stream().map(EntityCollection::getEntityId).collect(Collectors.toList()));
                if (CollectionUtils.isEmpty(movieVO.getMovieIdList())) {
                    return success(new ArrayList<>());
                }
                List<Movie> movieList = movieService.selectMovieList(movieVO);

                return Result.success(movieList.stream().map(MovieListResponseVO::from).collect(Collectors.toList()));
            }
            case CARTOON -> {
                CartoonVO cartoonVO = new CartoonVO();
                cartoonVO.setCartoonIdList(entityCollectionList.stream().map(EntityCollection::getEntityId).collect(Collectors.toList()));
                if (CollectionUtils.isEmpty(cartoonVO.getCartoonIdList())) {
                    return success(new ArrayList<>());
                }
                List<Cartoon> cartoonList = cartoonService.selectCartoonList(cartoonVO);
                return Result.success(cartoonList.stream().map(CartoonListResponseVO::from).collect(Collectors.toList()));
            }
            case TV -> {
                TvVO tvVO = new TvVO();
                tvVO.setTvIdList(entityCollectionList.stream().map(EntityCollection::getEntityId).collect(Collectors.toList()));
                if (CollectionUtils.isEmpty(tvVO.getTvIdList())) {
                    return success(new ArrayList<>());
                }
                List<Tv> tvList = tvService.selectTvList(tvVO);
                return Result.success(tvList.stream().map(TvListResponseVO::from).collect(Collectors.toList()));
            }

            default -> throw new RuntimeException("未知的类型");
        }


    }

    /**
     * 绑定合集
     */
    @ModifyData
    @PostMapping("bindCollection")
    public Result<Void> bindCollection(@RequestBody @Validated EntityBindCollectionRequestVO entityBindCollectionRequestVO) {
        Collections byId = collectionsService.getById(entityBindCollectionRequestVO.getCollectionId());
        Library library = libraryService.getById(byId.getLibraryId());
        for (Integer movieId : entityBindCollectionRequestVO.getEntityIdList()) {
            entityCollectionService.bind(byId.getLibraryId(), movieId, List.of(byId), false, CollectionTypeEnum.CUSTOMER);
        }
        switch (library.getTypeEnum()) {
            case MOVIE -> {
                asyncHandleService.waitTimeAsyncHandle((o) -> messageService.notifyRefreshInfo("movie", entityBindCollectionRequestVO.getEntityIdList()), 500);

            }
            case CARTOON -> {
                asyncHandleService.waitTimeAsyncHandle((o) -> messageService.notifyRefreshInfo("cartoon", entityBindCollectionRequestVO.getEntityIdList()), 500);

            }
        }
        return success();
    }
}
