package com.qihong.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.qihong.annotations.ModifyData;
import com.qihong.model.entity.Cartoon;
import com.qihong.model.entity.CartoonAuthor;
import com.qihong.model.entity.CartoonPage;
import com.qihong.model.entity.EntityCollection;
import com.qihong.model.enums.CartoonTypeEnum;
import com.qihong.model.enums.EntitySimilarityTypeEnum;
import com.qihong.model.enums.orderType.CartoonOrderTypeEnum;
import com.qihong.model.vo.*;
import com.qihong.service.*;
import com.qihong.utils.BeanUtils;
import com.qihong.utils.DateUtils;
import com.qihong.utils.FileUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@RestController
@RequestMapping("/cartoon")
@Slf4j
public class CartoonController extends BaseController {

    @Autowired
    private ICartoonService cartoonService;

    @Autowired
    private ICollectionsService collectionsService;

    @Autowired
    private IEntitySimilarityService entitySimilarityService;
    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private ICartoonPageService cartoonPageService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private ICartoonTagService cartoonTagService;

    @Autowired
    private ICartoonAuthorService cartoonAuthorService;

    @Autowired
    private IEntityCollectionService entityCollectionService;


    @Autowired
    private NHentaiCartoonScraperService nHentaiCartoonScraperService;

    @Autowired
    private JmttCartoonScraperService jmttCartoonScraperService;

    /**
     * 漫画推荐页面数据
     */
    @PostMapping("recommend/{libraryId}")
    public Result<CartoonRecommendResponseVO> recommend(@PathVariable Integer libraryId) {
        CartoonRecommendResponseVO cartoonRecommendResponseVO = new CartoonRecommendResponseVO();

        List<Runnable> tasks = new ArrayList<>();
        Page<Cartoon> objectPage = new Page<>();
        objectPage.setCurrent(1);
        objectPage.setSize(20);
        tasks.addAll(Lists.newArrayList(
                () -> {
                    CartoonVO cartoonVO = new CartoonVO();
                    cartoonVO.setContinueMode(true);
                    cartoonVO.setIsSimpleData(true);
                    cartoonVO.setUserId(this.getUserId());
                    cartoonVO.setLibraryId(libraryId);
                    cartoonVO.setTypeList(Arrays.stream(new Integer[]{1, 2}).toList());
                    cartoonRecommendResponseVO.setContinueCartoonList(cartoonService.selectCartoonPage(objectPage, cartoonVO).getRecords().stream().map(CartoonListResponseVO::from).toList());
                },
                () -> {
                    CartoonVO cartoonVO = new CartoonVO();
                    cartoonVO.setUnViewedMode(true);
                    cartoonVO.setIsSimpleData(true);
                    cartoonVO.setUserId(this.getUserId());
                    cartoonVO.setLibraryId(libraryId);
                    cartoonVO.setTypeList(Arrays.stream(new Integer[]{1, 2}).toList());
                    cartoonRecommendResponseVO.setUnViewedCartoonList(cartoonService.selectCartoonPage(objectPage, cartoonVO).getRecords().stream().map(CartoonListResponseVO::from).toList());
                },
                () -> {
                    CartoonVO cartoonVO = new CartoonVO();
                    cartoonVO.setOrderType(CartoonOrderTypeEnum.CreateTime.type);
                    cartoonVO.setAsc(false);
                    cartoonVO.setIsSimpleData(true);
                    cartoonVO.setUserId(this.getUserId());
                    cartoonVO.setLibraryId(libraryId);
                    cartoonVO.setTypeList(Arrays.stream(new Integer[]{1, 2}).toList());
                    cartoonRecommendResponseVO.setLastAddCartoonList(cartoonService.selectCartoonPage(objectPage, cartoonVO).getRecords().stream().map(CartoonListResponseVO::from).toList());
                },
                () -> {
                    CartoonVO cartoonVO = new CartoonVO();
                    cartoonVO.setOrderType(CartoonOrderTypeEnum.LastViewTime.type);
                    cartoonVO.setAsc(false);
                    cartoonVO.setIsSimpleData(true);
                    cartoonVO.setUserId(this.getUserId());
                    cartoonVO.setLibraryId(libraryId);
                    cartoonVO.setTypeList(Arrays.stream(new Integer[]{1, 2}).toList());
                    cartoonRecommendResponseVO.setLastViewCartoonList(cartoonService.selectCartoonPage(objectPage, cartoonVO).getRecords().stream().map(CartoonListResponseVO::from).toList());
                }

        ));
        asyncHandleService.runSameWebTaskSync(tasks);
        return success(cartoonRecommendResponseVO);
    }

    private Boolean showCollection(CartoonListRequestVO cartoonListRequestVO) {
        return StringUtils.isEmpty(cartoonListRequestVO.getTitle()) && CollectionUtils.isEmpty(cartoonListRequestVO.getAuthorIdList());
    }

    /**
     * 漫画列表
     */
    @PostMapping("list")
    public Result<PageResultVO<CartoonListResponseVO>> list(@RequestBody @Validated CartoonListRequestVO cartoonListRequestVO) {
        Page<Cartoon> page = new Page<>(cartoonListRequestVO.getPage(), cartoonListRequestVO.getPageSize());
        CartoonVO cartoonVO = BeanUtils.copy(cartoonListRequestVO, CartoonVO.class);
        cartoonVO.setTypeList(Arrays.stream(new Integer[]{1, 2}).toList());
        cartoonVO.setUserId(this.getUserId());
        cartoonVO.setIsSimpleData(true);

//
        if (cartoonListRequestVO.getCollectionId() != null) {
            List<EntityCollection> entityCollectionList = entityCollectionService.selectByCollectionId(cartoonListRequestVO.getCollectionId());
            cartoonVO.setCartoonIdList(entityCollectionList.stream().map(EntityCollection::getEntityId).collect(Collectors.toList()));
            if (CollectionUtils.isEmpty(cartoonVO.getCartoonIdList())) {
                return Result.success(new PageResultVO<>(new ArrayList<>()));
            }
        }
        page = cartoonService.selectCartoonPage(page, cartoonVO);
        List<CartoonListResponseVO> collect = page.getRecords().stream()
                .peek(v -> this.setExtendProperty(v, cartoonListRequestVO))
                .map(CartoonListResponseVO::from).collect(Collectors.toList());
//        if (cartoonListRequestVO.getCollectionId() == null
//                && StringUtils.equalsIgnoreCase(cartoonListRequestVO.getOrderType(), "title")
//                && StringUtils.equalsIgnoreCase(cartoonListRequestVO.getQueryProperty1(), "all")
//                && this.showCollection(cartoonListRequestVO)) {
//            Library library = libraryService.getById(cartoonListRequestVO.getLibraryId());
//            if (Objects.equals(library.getCollectionMode(), 2) || Objects.equals(library.getCollectionMode(), 3)) {
//                //查出所有的集合
//                List<com.qihong.model.entity.Collections> collectionsList = collectionsService.selectByLibraryId(cartoonListRequestVO.getLibraryId());
//                collect.addAll(collectionsList.stream().filter(v -> {
//                    if (StringUtils.isNotEmpty(cartoonListRequestVO.getTitle())) {
//                        return v.getName().contains(cartoonListRequestVO.getTitle());
//                    }
//                    return true;
//                }).map(CartoonListResponseVO::from).toList());
//
//                if (cartoonListRequestVO.getAsc()) {
//                    collect.sort((a, b) -> StringUtils.compare(a.getTitle(), b.getTitle()));
//                } else {
//                    collect.sort((a, b) -> StringUtils.compare(b.getTitle(), a.getTitle()));
//                }
//
//            }
//        }
        return Result.success(new PageResultVO<>(collect, page.getTotal()));
    }

    private void setExtendProperty(Cartoon cartoon, CartoonListRequestVO pageRequestVO) {
        CartoonOrderTypeEnum parse = CartoonOrderTypeEnum.parse(pageRequestVO.getOrderType());
        if (parse == null) {
            return;
        }
        cartoon.setExtendPropertyType(parse.type);
        switch (parse) {
            case CreateTime -> cartoon.setExtendProperty(DateUtils.formatSince(cartoon.getCreateTime()));
            case UpdateTime -> cartoon.setExtendProperty(DateUtils.formatSince(cartoon.getUpdateTime()));
            case Quality -> {
                if (cartoon.getQuality() != null) {
                    cartoon.setExtendProperty("%s万像素".formatted(cartoon.getQuality().intValue() / 10000));
                }
            }
            case LastViewTime -> {
                Date lastViewTime = cartoon.getLastViewTime();
                if (lastViewTime == null) {
                    cartoon.setExtendProperty("未观看");
                } else {
                    cartoon.setExtendProperty(DateUtils.formatSince(lastViewTime));
                }
            }
            case UserAvgRate -> cartoon.setExtendProperty(cartoon.getUserAvgRate());
            case Author -> cartoon.setExtendProperty(cartoon.getAuthorName());
            case CartoonSize ->
                    cartoon.setExtendProperty(cartoon.getCartoonSize() != null ? FileUtils.toPrettyFileSize(cartoon.getCartoonSize()) : null);
            case AuthorAmount ->
                    cartoon.setExtendProperty(cartoon.getAuthorAmount() != null ? (cartoon.getAuthorName() + ":" + cartoon.getAuthorAmount() + "个") : null);

        }
    }

    @PostMapping("orderList")
    public Result<List<QueryOrderSelectVO>> list() {
        return success(Arrays.stream(CartoonOrderTypeEnum.values()).map(QueryOrderSelectVO::from).toList());
    }

    /**
     * 漫画列表
     */
    @RequestMapping("info/{id}")
    public Result<CartoonInfoResponseVO> info(@PathVariable Integer id, @RequestBody CartoonInfoRequestVO cartoonInfoRequestVO) {
        CartoonVO cartoonVO = new CartoonVO();
        cartoonVO.setId(id);
        cartoonVO.setUserId(this.getUserId());
        List<Cartoon> list = cartoonService.selectCartoonList(cartoonVO);
        if (CollectionUtils.isEmpty(list)) {
            return success(null);
        }
        Cartoon cartoon = list.get(0);

        List<Runnable> tasks = new ArrayList<>();


        if (cartoonInfoRequestVO.getNeedPreview()) {
            tasks.addAll(Lists.newArrayList(() -> {
                if (Objects.equals(cartoon.getType(), CartoonTypeEnum.NORMAL.getType()) || Objects.equals(cartoon.getType(), CartoonTypeEnum.EPISODE.getType())) {
                    CartoonPageVO cartoonPageVO = new CartoonPageVO();
                    cartoonPageVO.setCartoonId(cartoon.getId());
                    cartoonPageVO.setUserId(this.getUserId());
                    cartoon.setCartoonPageList(cartoonPageService.selectList(cartoonPageVO));
                } else {
                    CartoonVO cartoonSearchEpisodeVO = new CartoonVO();
                    cartoonSearchEpisodeVO.setType(CartoonTypeEnum.EPISODE.getType());
                    cartoonSearchEpisodeVO.setParentId(cartoon.getId());
                    cartoonSearchEpisodeVO.setIsSimpleData(true);
                    cartoon.setEpisodeList(cartoonService.selectCartoonList(cartoonSearchEpisodeVO));
                }
            }));
        }

        if (cartoonInfoRequestVO.getNeedInfo()) {
            tasks.addAll(Lists.newArrayList(
                    () -> cartoon.setAuthorList(cartoonAuthorService.selectAllByCartoonId(cartoon.getId())),
                    () -> cartoon.setCollections(entityCollectionService.selectAllByLibraryIdAndEntityId(cartoon.getLibraryId(), cartoon.getId())),
                    () -> cartoon.setTagList(cartoonTagService.selectAllByCartoonId(cartoon.getId()))
            ));
        }
        if (cartoonInfoRequestVO.getNeedRelation()) {
            tasks.addAll(Lists.newArrayList(
                    () -> cartoon.setRelationList(relationList(cartoon.getId()).getData()),
                    () -> cartoon.setSameAuthorList(moreActorCartoon(cartoon.getId()).getData()),
                    () -> cartoon.setSameNameList(sameNameList(cartoon.getId()).getData())
            ));
        }

        asyncHandleService.runSameWebTaskSync(tasks);

        return success(CartoonInfoResponseVO.from(cartoon));

    }


    /**
     * 获取漫画page文件
     *
     * @param cartoonId 漫画id
     */
    @PostMapping("file/info/{cartoonId}")
    public Result<CartoonFileInfoResponseVO> movieFileInfo(@PathVariable Integer cartoonId) {
        List<CartoonPage> cartoonPages = cartoonPageService.selectByCartoonId(cartoonId);
        Cartoon cartoon = cartoonService.getById(cartoonId);
        CartoonFileInfoResponseVO cartoonFileInfoResponseVO = new CartoonFileInfoResponseVO();
        cartoonFileInfoResponseVO.setTitle(cartoon.getTitle());
        cartoonFileInfoResponseVO.setPageList(cartoonPages.stream().map(CartoonFileInfoResponseVO.CartoonPageFileInfoResponseVO::from).toList());
        cartoonFileInfoResponseVO.setFileSize(cartoonPages.stream().mapToLong(CartoonPage::getFileSize).sum());
        return Result.success(cartoonFileInfoResponseVO);
    }


    /**
     * 更多相关漫画
     */
    @PostMapping("list/relation/{id}")
    public Result<List<CartoonListResponseVO>> relationList(@PathVariable Integer id) {
        Cartoon cartoon = cartoonService.getById(id);
        List<Integer> similarityIdList = entitySimilarityService.selectByLibraryIdAndSimilarityTypeAndCompareACompareB(cartoon.getLibraryId(), EntitySimilarityTypeEnum.PROPERTY, cartoon.getId());
        if (CollectionUtils.isEmpty(similarityIdList)) {
            return success(new ArrayList<>());
        }

        CartoonVO cartoonVO = new CartoonVO();
        cartoonVO.setCartoonIdList(similarityIdList.stream().limit(30).toList());
        cartoonVO.setLibraryId(cartoon.getLibraryId());
        cartoonVO.setUserId(this.getUserId());
        cartoonVO.setTypeList(Arrays.stream(new Integer[]{1, 2}).toList());
        List<Cartoon> cartoonList = cartoonService.selectCartoonList(cartoonVO);

        cartoonList.sort(Comparator.comparingInt(a -> similarityIdList.indexOf(a.getId())));
        return success(cartoonList.stream().map(CartoonListResponseVO::from).collect(Collectors.toList()));
    }


    /**
     * 更多相关名称漫画
     */
    @PostMapping("list/sameName/{id}")
    public Result<List<CartoonListResponseVO>> sameNameList(@PathVariable Integer id) {
        Cartoon cartoon = cartoonService.getById(id);
        List<Integer> similarityIdList = entitySimilarityService.selectByLibraryIdAndSimilarityTypeAndCompareACompareB(cartoon.getLibraryId(), EntitySimilarityTypeEnum.NAME, cartoon.getId());
        if (CollectionUtils.isEmpty(similarityIdList)) {
            return success(new ArrayList<>());
        }

        CartoonVO cartoonVO = new CartoonVO();
        cartoonVO.setCartoonIdList(similarityIdList.stream().limit(30).toList());
        cartoonVO.setLibraryId(cartoon.getLibraryId());
        cartoonVO.setUserId(this.getUserId());
        cartoonVO.setTypeList(Arrays.stream(new Integer[]{1, 2}).toList());
        List<Cartoon> cartoonList = cartoonService.selectCartoonList(cartoonVO);

        cartoonList.sort(Comparator.comparingInt(a -> similarityIdList.indexOf(a.getId())));
        return success(cartoonList.stream().map(CartoonListResponseVO::from).collect(Collectors.toList()));
    }

    /**
     * 获取混合影片信息
     */
    @PostMapping("mixInfo")
    public Result<CartoonMixInfoResponseVO> mixInfo(@RequestBody CartoonMixInfoRequestVO cartoonMixInfoRequestVO) {
        List<Integer> cartoonIdList = cartoonMixInfoRequestVO.getCartoonIdList();
        int batchSize = cartoonIdList.size() / 5 + 1;

        List<Cartoon> collect = IntStream.range(0, cartoonIdList.size())
                .boxed()
                .collect(Collectors.groupingBy(index -> index / batchSize))
                .values()
                .parallelStream()
                .map(batch -> batch.stream().map(cartoonIdList::get).map(v -> cartoonService.getAllById(v, false)).collect(Collectors.toList()))
                .flatMap(List::stream)
                .collect(Collectors.toList());

        return Result.success(CartoonMixInfoResponseVO.from(collect));
    }


    /**
     * 获取出现次数多的文件夹
     */
    @GetMapping("getMoreFilePath/{libraryId}")
    public Result<List<String>> getMoreFilePath(@PathVariable Integer libraryId) {

        List<Cartoon> list = cartoonService.list(new QueryWrapper<Cartoon>()
                .select("new_parent_file_path")
                .eq("library_id", libraryId)
                .groupBy("new_parent_file_path")
                .orderByDesc("count(1)"));

        return success(list.stream().filter(Objects::nonNull).map(Cartoon::getNewParentFilePath).toList());
    }

    /**
     * 漫画修改
     */
    @PostMapping("update")
    @ModifyData
    public Result<Void> update(@RequestBody @Validated CartoonUpdateRequestVO cartoonUpdateRequestVO) {
        cartoonService.edit(cartoonUpdateRequestVO);
        for (Integer id : cartoonUpdateRequestVO.getIdList()) {
            asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("cartoon", id), 1000);
        }
        return success();

    }


    @PostMapping("updateEpisodeName")
    @ModifyData
    public Result<Void> updateFileName(@RequestBody @Validated UpdateCartoonEpisodeNameRequestVO updateCartoonEpisodeNameRequestVO) {
        LambdaUpdateWrapper<Cartoon> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(Cartoon::getEpisodeName, updateCartoonEpisodeNameRequestVO.getEpisodeName());
        updateWrapper.eq(Cartoon::getId, updateCartoonEpisodeNameRequestVO.getId());
        cartoonService.update(updateWrapper);
        return success();
    }

    /**
     * 漫画排序
     */
    @PostMapping("episode/sort")
    @ModifyData
    public Result<Void> episodeSort(@RequestBody @Validated List<EpisodeSortRequestVO> episodeSortRequest) {
        cartoonService.sortEpisode(episodeSortRequest);
        return success();

    }

    /**
     * 漫画删除
     */
    @PostMapping("delete/{id}")
    @ModifyData
    public Result<Void> delete(@PathVariable Integer id) {
        cartoonService.removeOne(id);
        asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyDeleteEntity("cartoon", id), 2000);
        return success();

    }

    /**
     * 更多主角相关影片
     */
    @PostMapping("list/sameAuthor/{cartoonId}")
    public Result<MoreAuthorCartoonList> moreActorCartoon(@PathVariable Integer cartoonId) {
        MoreAuthorCartoonList moreAuthorCartoonList = new MoreAuthorCartoonList();
        Cartoon cartoon = cartoonService.getById(cartoonId);
        CartoonAuthor cartoonAuthor = cartoonAuthorService.getPrimaryAuthorByCartoonId(cartoonId);

        if (cartoonAuthor == null) {
            return success(moreAuthorCartoonList);
        }
        Page<Cartoon> page = new Page<>(1, 99999);
        CartoonVO cartoonVO = new CartoonVO();
        cartoonVO.setLibraryId(cartoon.getLibraryId());
        cartoonVO.setUserId(this.getUserId());
        cartoonVO.setTypeList(Arrays.stream(new Integer[]{1, 2}).toList());
        cartoonVO.setNotId(cartoon.getId());
        cartoonVO.setAuthorIdList(Collections.singletonList(cartoonAuthor.getAuthorId()));
        page = cartoonService.selectCartoonPage(page, cartoonVO);


        moreAuthorCartoonList.setAuthorId(cartoonAuthor.getAuthorId());
        moreAuthorCartoonList.setAuthorName(cartoonAuthor.getName());
        moreAuthorCartoonList.setCartoonList(page.getRecords().stream().map(CartoonListResponseVO::from).collect(Collectors.toList()));
        return Result.success(moreAuthorCartoonList);
    }

}
