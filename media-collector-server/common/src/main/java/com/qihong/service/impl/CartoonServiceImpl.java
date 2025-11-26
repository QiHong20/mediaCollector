package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.collect.Lists;
import com.qihong.common.task.executor.BaseTask;
import com.qihong.interceptor.LogInterceptor;
import com.qihong.model.entity.*;
import com.qihong.model.entity.Collections;
import com.qihong.model.enums.*;
import com.qihong.model.enums.orderType.CartoonOrderTypeEnum;
import com.qihong.model.mapper.CartoonMapper;
import com.qihong.model.vo.*;
import com.qihong.model.vo.cartoonnfo.CartoonNfoVO;
import com.qihong.service.*;
import com.qihong.utils.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author qihong
 */
@Service
@Slf4j
public class CartoonServiceImpl extends ServiceImpl<CartoonMapper, Cartoon> implements ICartoonService {

    @Autowired
    private ICartoonPageService cartoonPageService;

    @Autowired
    private JmttCartoonScraperService jmttCartoonScraperService;


    @Autowired
    private MessageService messageService;

    @Autowired
    private AsyncHandleService asyncHandleService;
    @Autowired
    private ICartoonPreviewTempService cartoonPreviewTempService;


    @Autowired
    private ICartoonService cartoonService;

    @Autowired
    private IEntityAllCacheService entityAllCacheService;


    @Autowired
    private CommonFileCacheService commonFileCacheService;

    @Autowired
    private CartoonPageFileCacheService cartoonPageFileCacheService;

    @Autowired
    private IBaiduDeleteFileTaskService baiduDeleteFileTaskService;


    @Autowired
    private BaiDuYunService baiDuYunService;

    @Autowired
    private IResourceBackupService resourceBackupService;

    @Autowired
    private EntitySimilarityFeatureService entitySimilarityFeatureService;


    @Autowired
    private ICartoonPageHashService cartoonPageHashService;


    @Autowired
    private IEntitySimilarityService entitySimilarityService;


    @Autowired
    private IAuthorService authorService;

    @Autowired
    private ITagService tagService;

    @Autowired
    private ICartoonTagService cartoonTagService;

    @Autowired
    private ILibraryService libraryService;

    @Autowired
    private ICartoonAuthorService cartoonAuthorService;

    @Autowired
    private ICollectionsService collectionsService;

    @Autowired
    private IEntityCollectionService entityCollectionService;

    @Override
    @Transactional
    public void removeByFilePath(String filePath) {
        filePath = filePath.replace("\\", "\\\\");
        List<Cartoon> cartoonList = cartoonService.list(new QueryWrapper<Cartoon>().likeRight("file_path", filePath));
        for (Cartoon cartoon : cartoonList) {
            cartoonService.removeOne(cartoon.getId());
        }
    }


    @Override
    @Transactional
    public void removeOne(Integer cartoonId) {
        Cartoon cartoon = cartoonService.getById(cartoonId);
        if (Objects.equals(cartoon.getType(), CartoonTypeEnum.MAIN.getType())) {
            this._removeOne(cartoon);
            List<Cartoon> cartoonList = cartoonService.selectByParentId(cartoonId);
            cartoonList.forEach(this::_removeOne);
        } else {
            this._removeOne(cartoon);
        }


    }

    @Override
    public ResponseEntity<byte[]> getPosterResponse(Integer cartoonId, Integer width, Double quality) {
        CartoonPage cartoonPageCover = cartoonPageService.getCover(cartoonId);
        if (cartoonPageCover != null) {
            return this.getPageByte(cartoonPageCover.getUuid(), width, quality, false, true);
        }
        Cartoon cartoon = cartoonService.getById(cartoonId);
        if (Objects.equals(cartoon.getType(), CartoonTypeEnum.NORMAL.getType())) {
            CartoonPage cartoonPage = cartoonPageService.getCover(cartoon.getId());
            if (cartoonPage == null || Objects.equals(cartoonPage.getIsCover(), 0)) {
                // 系统猜测封面
                asyncHandleService.guessAndSetCartoonCover(cartoon.getId());
            }
            return this.getPageByte(cartoonPage.getUuid(), width, quality, false, true);

        } else {
            //合并主漫画则使用
            List<Cartoon> cartoonList = cartoonService.selectByParentId(cartoon.getId());
            if (CollectionUtils.isEmpty(cartoonList)) {
                log.error("子漫画为空{}", cartoon.getId());
                return null;
            }
            CartoonPage cartoonPage = cartoonPageService.getOne(new QueryWrapper<CartoonPage>()
                    .eq("cartoon_id", cartoonList.get(0).getId())
                    .orderByDesc("is_cover", "sort")
                    .last("limit 1")
            );
            if (cartoonPage == null) {
                return null;
            }
            if (Objects.equals(cartoonPage.getIsCover(), 0)) {
                // 系统猜测封面
                asyncHandleService.guessAndSetCartoonCover(cartoon.getId());
            }
            return this.getPageByte(cartoonPage.getUuid(), width, quality, false, true);
        }
    }


    @Override
    public ResponseEntity<byte[]> getPageByte(String uuid, Integer width, Double quality, Boolean original, Boolean isCover) {
        if (StringUtils.isEmpty(uuid)) {
            return ResponseEntity.notFound().build();
        }

        FileCacheService fileCacheService = isCover ? commonFileCacheService : cartoonPageFileCacheService;


        byte[] data = fileCacheService.getBytes(DigestUtils.md5Hex(uuid + "?" + LogInterceptor.getQuery()), v -> {
            CartoonPage cartoonPage = cartoonPageService.getByUuid(uuid);
            if (cartoonPage == null
                    || (Objects.equals(cartoonPage.getSource(), CartoonPageSourceEnum.NETWORK.getType()) && !Objects.equals(cartoonPage.getDownloaded(), DownloadedEnum.DONE.getType()))) {
                return null;
            }
            byte[] binaryData = cartoonPageService.getByteByUuid(uuid);

            if (original) {
                return binaryData;
            }

            if (cartoonPage.getSourceType() != null
                    && cartoonPage.getSourceTypeEnum() == CartoonScraperTypeEnum.JMTT
                    && cartoonPage.getIsCover() != 1
                    && width > 0) {
                //TODO 是否要后台转换jmtt
                Cartoon cartoon = cartoonService.getById(cartoonPage.getCartoonId());
                binaryData = jmttCartoonScraperService.reComposeImage(cartoon, cartoonPage, binaryData);
            }
            TaskHandleRef<byte[]> taskHandleRef = new TaskHandleRef<>(1, binaryData);
            asyncHandleService.runFastFfmpegTask(new BaseTask<byte[]>() {
                @Override
                public byte[] task() {
                    //图片处理
                    return ImageUtils.resizeImageByFfmpeg(taskHandleRef.getData(), width, quality);
                }

                @Override
                public String getTaskName() {
                    return "图片转换";
                }
            }.successHandle(o -> {
                taskHandleRef.setData(o);
                taskHandleRef.countDown();
            }).errorHandle(o -> taskHandleRef.countDown()));
            taskHandleRef.await(60, TimeUnit.SECONDS);
            if (taskHandleRef.getData().length < binaryData.length) {
                binaryData = taskHandleRef.getData();
            }
            return binaryData;
        });
        if (data == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.maxAge(60, TimeUnit.DAYS))
                .body(data);
    }

    @Override
    public File getPageFile(String uuid, Integer width, Double quality, Boolean isCover) {
        if (StringUtils.isEmpty(uuid)) {
            return null;
        }
        FileCacheService fileCacheService = isCover ? commonFileCacheService : cartoonPageFileCacheService;


        //TODO 是否要后台转换jmtt
        //图片处理
        return fileCacheService.getFileWithTempFile(
                DigestUtils.md5Hex(uuid + "?" + LogInterceptor.getQuery()),
                v -> {
                    CartoonPage cartoonPage = cartoonPageService.getByUuid(uuid);
                    if (cartoonPage == null
                            || (Objects.equals(cartoonPage.getSource(), CartoonPageSourceEnum.NETWORK.getType()) && !Objects.equals(cartoonPage.getDownloaded(), DownloadedEnum.DONE.getType()))) {
                        return null;
                    }
                    File cartoonPageFile = cartoonPageService.getFileByUuid(uuid);
                    if (cartoonPage.getSourceType() != null
                            && cartoonPage.getSourceTypeEnum() == CartoonScraperTypeEnum.JMTT
                            && cartoonPage.getIsCover() != 1
                            && width > 0) {
                        //TODO 是否要后台转换jmtt
                        Cartoon cartoon = cartoonService.getById(cartoonPage.getCartoonId());
                        byte[] binaryData = jmttCartoonScraperService.reComposeImage(cartoon, cartoonPage, cartoonPageFile);

                        File tempFile = FileUtils.createTempFile();
                        FileUtils.write(binaryData, tempFile);

                        cartoonPageFile = tempFile;

                    }
                    TaskHandleRef<File> taskHandleRef = new TaskHandleRef<>(1, cartoonPageFile);
                    asyncHandleService.runFastFfmpegTask(new BaseTask<File>() {
                        @Override
                        public File task() throws InterruptedException {
                            //图片处理
                            return ImageUtils.resizeImageByFfmpeg(taskHandleRef.getData(), width, quality);
                        }

                        @Override
                        public String getTaskName() {
                            return "图片转换";
                        }
                    }.successHandle(o -> {
                        taskHandleRef.setData(o);
                        taskHandleRef.countDown();
                    }).errorHandle(o -> taskHandleRef.countDown()));
                    taskHandleRef.await(60, TimeUnit.SECONDS);
                    if (taskHandleRef.getData() != null) {
                        cartoonPageFile = taskHandleRef.getData();
                    }
                    return cartoonPageFile;
                });
    }

    private void _removeOne(Cartoon cartoon) {
        Integer cartoonId = cartoon.getId();

        if (cartoon.getTypeEnum() != CartoonTypeEnum.MAIN && cartoon.getFileTypeEnum() == CartoonFileTypeEnum.PDF) {
//            baiduDeleteFileTaskService.newPdfCartoonDeleteTask(cartoonId);
            resourceBackupService.setNeedDelete(cartoon.getId().toString(), BackupFileTypeEnum.CARTOON.getType());
        }

        cartoonService.removeById(cartoonId);
        cartoonPageService.removeByCartoonId(cartoonId);
        cartoonPageHashService.removeByCartoonId(cartoonId);
        entitySimilarityService.removeByLibraryIdAndSimilarityTypeAndCompareAOrB(cartoon.getLibraryId(), EntitySimilarityTypeEnum.NAME, cartoonId);
        entitySimilarityService.removeByLibraryIdAndSimilarityTypeAndCompareAOrB(cartoon.getLibraryId(), EntitySimilarityTypeEnum.PROPERTY, cartoonId);
        cartoonPreviewTempService.removeByCartoonId(cartoonId);
    }

    @Override
    public Cartoon getAllById(Integer cartoonId) {
        return cartoonService.getAllById(cartoonId, true);
    }

    @Override
    public Cartoon getAllById(Integer cartoonId, Boolean useCache) {
        if (useCache) {
            EntityAllCache entityAllCache = entityAllCacheService.getByTypeAndEntityId(LibraryTypeEnum.CARTOON, cartoonId);
            if (entityAllCache != null) {
                return JsonUtils.parse(entityAllCache.getData(), Cartoon.class);
            }
        }


        Cartoon cartoon = cartoonService.getById(cartoonId);
        if (cartoon == null) {
            return null;
        }
        List<Runnable> tasks = new ArrayList<>();
        tasks.addAll(Lists.newArrayList(
//                () -> cartoon.setCartoonPageList(cartoonPageService.getByCartoonId(cartoonId)),
                () -> cartoon.setTagList(cartoonTagService.selectAllByCartoonId(cartoonId)),
                () -> cartoon.setAuthorList(cartoonAuthorService.selectAllByCartoonId(cartoonId)),
                () -> cartoon.setCollections(entityCollectionService.selectAllByLibraryIdAndEntityId(cartoon.getLibraryId(), cartoonId))
        ));
        asyncHandleService.runSameWebTaskSync(tasks);

        asyncHandleService.runCartoonSingleQueueTask((o) -> entityAllCacheService.add(cartoon.getLibraryId(), LibraryTypeEnum.CARTOON, cartoon.getId(), cartoon));

        return cartoon;
    }

    @Override
    public Cartoon getByFilePath(String filePath) {
        return cartoonService.getOne(new QueryWrapper<Cartoon>().ne("type", CartoonTypeEnum.MAIN.getType()).eq("file_path", filePath));
    }


    @Override
    public void downloadCartoon(Integer cartoonId) {
    /*    Cartoon cartoon = cartoonService.getAllById(cartoonId);
        File cartoonDirectory = new File(cartoon.getFilePath());
        if (!cartoonDirectory.exists()) {
            boolean mkdirs = cartoonDirectory.mkdirs();
            if (!mkdirs) {
                log.error("创建漫画文件夹失败:{}", cartoonDirectory.getAbsolutePath());
                return;
            }
        }
        //未刮削imageUrls时。获取图片信息，并且重新调用该方法
        if (CollectionUtils.isEmpty(cartoon.getCartoonPageList())) {
            cartoonSpiderService.getCartoonPages(cartoonId);
            cartoon = cartoonService.getAllById(cartoonId);
        }
        boolean hasNotDownloadFile = false;
        for (CartoonPage cartoonPage : cartoon.getCartoonPageList()) {
            File cartoonPageFile = new File(cartoonPage.getFilePath());
            if (!cartoonPageFile.exists()) {
                hasNotDownloadFile = true;
                //检测是否已经下载了临时文件
                CartoonPreviewTemp cartoonPreviewTemp = cartoonPreviewTempService.getByCartoonPageId(cartoonPage.getId());
                //检测临时文件是否已经下载完成File cartoonPreviewTempFile=null;
                File cartoonPreviewTempFile;
                if (cartoonPreviewTemp != null
                        && Objects.equals(cartoonPreviewTemp.getDownloaded(), DownloadedEnum.DONE.getType())
                        && (cartoonPreviewTempFile = new File(cartoonPreviewTemp.getFilePath())).exists()) {
                    // 移动至目标文件夹
                    boolean b = cartoonPreviewTempFile.renameTo(cartoonPageFile);
                    if (!b) {
                        log.error("修改文件名失败,{} to {}", cartoonPreviewTempFile.getAbsolutePath(), cartoonPageFile.getAbsolutePath());
                        continue;
                    }
                    cartoonPageService.setCartoonPageDownloaded(cartoonPage.getId());
                    getDataUpdateTaskManager().addTask(new CartoonPageUpdateMetaInfoTask(cartoonPage.getId()));
                    cartoonPreviewTempService.removeById(cartoonPreviewTemp.getId());
                } else {
                    getDownloadTaskManager().addTask(new DownloadTask(cartoonPage.getUrl(), cartoonPageFile,
                            o -> {
                                //更新图片元信息任务
                                cartoonPageService.setCartoonPageDownloaded(cartoonPage.getId());
                                CartoonPageUpdateMetaInfoTask cartoonPageUpdateMetaInfoTask = new CartoonPageUpdateMetaInfoTask(cartoonPage.getId());
                                getDataUpdateTaskManager().addTask(cartoonPageUpdateMetaInfoTask);
                            }
                    ));
                }

            }
        }
        if (!hasNotDownloadFile) {
            cartoonService.setCartoonDownloaded(cartoon.getId());
        }*/
    }

    @Override
    @Transactional
    public void setCartoonDownloaded(Integer cartoonId, DownloadedEnum downloadedEnum) {
        Cartoon cartoon = new Cartoon();
        cartoon.setId(cartoonId);
        cartoon.setDownloaded(downloadedEnum.getType());
        cartoonService.updateById(cartoon);
    }

    @Override
    public void setCartoonDownloaded(Integer cartoonId) {
        cartoonService.setCartoonDownloaded(cartoonId, DownloadedEnum.DONE);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void newCartoon(Integer libraryId, File cartoonDirectory) {

        if (FileUtils.isDirectory(cartoonDirectory)) {
            //图片漫画
            newDirectoryCartoon(libraryId, cartoonDirectory);
        } else if (FileUtils.isPdf(cartoonDirectory)) {
            //pdf漫画
            newPdfCartoon(libraryId, cartoonDirectory);
        }


    }

    private void newPdfCartoon(Integer libraryId, File cartoonDirectory) {
        Cartoon cartoonDb = cartoonService.getByFilePath(cartoonDirectory.getAbsolutePath());
        if (cartoonDb != null) {
            return;
        }
        //漫画名称通过文件夹获取
        Cartoon cartoon = new Cartoon();
        cartoon.setSource(CartoonSourceEnum.LOCAL.getType());
        cartoon.wrap(cartoonDirectory);
        cartoon.setLibraryId(libraryId);

        File[] files = cartoonDirectory.getParentFile().listFiles(FileUtils::isCartoonInfoFile);
        //检测统计目录是否存在info文件
        if (Objects.equals(ArrayUtils.getLength(files), 1)) {
            assert files != null;
            cartoon.setInfoFilePath(files[0].getAbsolutePath());
        }
        cartoon.setFileType(CartoonFileTypeEnum.PDF.type);
        cartoonService.save(cartoon);

        cartoonService.updateFromNfo(cartoon.getId(), false);


        PdfUtils.PdfDataVO analysis = PdfUtils.analysis(cartoonDirectory);
        List<CartoonPage> cartoonPageList = new ArrayList<>();
        for (int i = 1; i <= analysis.getList().size(); i++) {
            PdfUtils.PdfDataVO.PdfImageInfoVO pdfImageInfoVO = analysis.getList().get(i - 1);
            CartoonPage cartoonPage = new CartoonPage();
            cartoonPage.setCartoonId(cartoon.getId());
            cartoonPage.setFileName(i + "");
            cartoonPage.setLibraryId(libraryId);
            cartoonPage.setWidth(analysis.getWidth().intValue());
            cartoonPage.setHeight(analysis.getHeight().intValue());
            cartoonPage.setIsCover(i == 1 ? 1 : 0);
            cartoonPage.setPdfPos(JsonUtils.toJson(pdfImageInfoVO));
            cartoonPage.setSort(i);
            cartoonPage.setSource(CartoonPageSourceEnum.PDF_PART.getType());
            cartoonPageList.add(cartoonPage);
        }
        cartoonPageService.saveBatch(cartoonPageList);

        log.info("添加一个漫画：{}", cartoon.getTitle());

        asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyAddEntity("cartoon", cartoon.getId()), 3000);

    }

    private void newDirectoryCartoon(Integer libraryId, File cartoonDirectory) {
        Cartoon cartoonDb = cartoonService.getByFilePath(cartoonDirectory.getAbsolutePath());
        if (cartoonDb != null) {
            this.setCartoonPageBelonged(cartoonDirectory, cartoonDb.getId());
            return;
        }
        //漫画名称通过文件夹获取
        Cartoon cartoon = new Cartoon();
        cartoon.setFileType(CartoonFileTypeEnum.IMAGE.type);

        cartoon.setSource(CartoonSourceEnum.LOCAL.getType());
        cartoon.wrap(cartoonDirectory);
        cartoon.setLibraryId(libraryId);

        File[] files = cartoonDirectory.listFiles(FileUtils::isCartoonInfoFile);
        //检测统计目录是否存在info文件
        if (Objects.equals(ArrayUtils.getLength(files), 1)) {
            assert files != null;
            cartoon.setInfoFilePath(files[0].getAbsolutePath());
        }
        cartoonService.save(cartoon);

        cartoonService.updateFromNfo(cartoon.getId(), false);


        this.setCartoonPageBelonged(cartoonDirectory, cartoon.getId());
        log.info("添加一个漫画：{}", cartoon.getTitle());
        asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyAddEntity("cartoon", cartoon.getId()), 3000);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void newCartoonPage(Integer libraryId, File cartoonPageFile) {
        CartoonPage cartoonPageDb = cartoonPageService.getByFilePath(cartoonPageFile.getAbsolutePath());
        if (cartoonPageDb != null && cartoonPageDb.getCartoonId() != null) {
            //已存在
            return;
        }
        Integer cartoonId = getCartoonId(cartoonPageFile);
        if (cartoonPageDb == null) {
            //保存漫画页
            cartoonPageService.saveLocalPage(cartoonId, cartoonPageFile, libraryId);
            log.info("保存成功 {}", cartoonPageFile.getName());
        }
        if (cartoonId != null) {
            //设置漫画页归属
            setCartoonPageBelonged(cartoonPageFile.getParentFile(), cartoonId);
        } else {
            asyncHandleService.newCartoon(libraryId, cartoonPageFile.getParentFile());
        }


    }

    private Integer getCartoonId(File cartoonPageFile) {
        Cartoon cartoon = cartoonService.getByFilePath(cartoonPageFile.getParentFile().getAbsolutePath());

        if (cartoon == null) {
            return null;
        }
        return cartoon.getId();


    }

    private void setCartoonPageBelonged(File cartoonDirectory, Integer cartoonId) {
        List<Integer> collect = cartoonPageService.list(new QueryWrapper<CartoonPage>()
                        .isNull("cartoon_id")
                        .eq("parent_file_path", cartoonDirectory.getAbsolutePath()))
                .stream().map(CartoonPage::getId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(collect)) {
            return;
        }
        cartoonPageService.update(new LambdaUpdateWrapper<CartoonPage>().in(CartoonPage::getId, collect).set(CartoonPage::getCartoonId, cartoonId));
    }


    @Override
    public void guessAndSetCartoonCover(Integer cartoonId) {
        // 找出封面
        List<CartoonPage> cartoonPages = cartoonPageService.selectByCartoonId(cartoonId);
        cartoonPages = cartoonPages.stream().filter(v -> {
            String name = new File(v.getFilePath()).getName();
            boolean flag = name.contains("招募");
            return !flag;
        }).collect(Collectors.toList());

        cartoonPageService.sort(cartoonPages);
        cartoonService.setCoverId(cartoonId, cartoonPages.get(0).getId());
        asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("cartoon", cartoonId), 1000);
    }


    @Override
    @Transactional
    public void setCoverId(Integer cartoonId, Integer cartoonPageId) {
        cartoonPageService.update(new LambdaUpdateWrapper<CartoonPage>()
                .eq(CartoonPage::getCartoonId, cartoonId)
                .set(CartoonPage::getIsCover, 0));
        cartoonPageService.update(new LambdaUpdateWrapper<CartoonPage>()
                .eq(CartoonPage::getCartoonId, cartoonId)
                .eq(CartoonPage::getId, cartoonPageId)
                .set(CartoonPage::getIsCover, 1));

        Cartoon cartoon = cartoonService.getById(cartoonId);
        cartoon.setCoverVersion(cartoon.getCoverVersion() + 1);
        cartoonService.updateOneAndClearCache(cartoon);
    }

    @Override
    public Page<Cartoon> selectCartoonPage(Page<Cartoon> page, CartoonVO cartoonVO) {
        QueryWrapper<Cartoon> wrapper = this.getWrapper(cartoonVO);
        return this.getBaseMapper().selectCartoonList(page, wrapper, cartoonVO);

    }

    @Override
    public List<Cartoon> selectCartoonList(CartoonVO cartoonVO) {
        QueryWrapper<Cartoon> wrapper = this.getWrapper(cartoonVO);
        return this.getBaseMapper().selectCartoonList(wrapper, cartoonVO);
    }

    @NotNull
    private QueryWrapper<Cartoon> getWrapper(CartoonVO cartoonVO) {
        QueryWrapper<Cartoon> wrapper = new QueryWrapper<>();
        wrapper.apply("1=1");
        //        合集显示模式 1 资料库中隐藏合集 2 资料库中显示合集,但不显示合集中的项 3 资料库中合集和项都显示
        if (Objects.equals(cartoonVO.getCollectionMode(), 2)) {
            List<EntityCollection> entityCollectionList = entityCollectionService.selectByLibraryId(cartoonVO.getLibraryId());
            List<Integer> list = entityCollectionList.stream().map(EntityCollection::getEntityId).toList();
            cartoonVO.setNotIdList(list);
        }
        wrapper.notIn(!CollectionUtils.isEmpty(cartoonVO.getNotIdList()), "`cartoon`.id", cartoonVO.getNotIdList());

        wrapper.eq(cartoonVO.getLibraryId() != null, "`cartoon`.library_id", cartoonVO.getLibraryId());
        wrapper.eq(cartoonVO.getId() != null, "`cartoon`.id", cartoonVO.getId());
        if (cartoonVO.getUserId() != null) {
            wrapper.and(v -> v.or(vv -> vv.eq("`user_entity`.user_id", cartoonVO.getUserId())).or(vv -> vv.isNull("`user_entity`.user_id")));
        }
        wrapper.and(!StringUtils.isEmpty(cartoonVO.getKeyword()), v ->
                v.or(vv -> vv.like("lower(`cartoon`.title)", cartoonVO.getKeyword().toLowerCase()))

        );
        wrapper.last(cartoonVO.getLimit() != null, "limit " + cartoonVO.getLimit());
        wrapper.like(!StringUtils.isEmpty(cartoonVO.getTitle()), "`cartoon`.title", cartoonVO.getTitle());
        wrapper.in(!CollectionUtils.isEmpty(cartoonVO.getTypeList()), "`cartoon`.type", cartoonVO.getTypeList());
        wrapper.in(!CollectionUtils.isEmpty(cartoonVO.getCartoonIdList()), "`cartoon`.id", cartoonVO.getCartoonIdList());
        wrapper.eq(cartoonVO.getType() != null, "`cartoon`.type", cartoonVO.getType());
        wrapper.eq(cartoonVO.getParentId() != null, "`cartoon`.parent_id", cartoonVO.getParentId());
        wrapper.ne(cartoonVO.getNotId() != null, "`cartoon`.id", cartoonVO.getNotId());
        wrapper.eq(!StringUtils.isEmpty(cartoonVO.getNewParentFilePath()), "`cartoon`.new_parent_file_path", cartoonVO.getNewParentFilePath());
        if (!StringUtils.isEmpty(cartoonVO.getOrderType())) {
            CartoonOrderTypeEnum orderTypeEnum = cartoonVO.getOrderTypeEnum();

            if (cartoonVO.getAsc()) {

                wrapper.last(" order by " + orderTypeEnum.sql + " asc");
            } else {
                wrapper.last(" order by" + orderTypeEnum.sql + " desc");
            }
        } else {
            wrapper.orderByAsc("episode");
        }

        if (!CollectionUtils.isEmpty(cartoonVO.getParentFilePathList())) {
            wrapper.in("parent_file_path", cartoonVO.getParentFilePathList());
//            wrapper.exists("select * from movie_file where movie_file.parent_file_path  in "+toSqlInList(movieVo.getParentFilePathList())+" and movie_file.movie_id=movie.id" );
        }
        wrapper.exists(!CollectionUtils.isEmpty(cartoonVO.getTagIdList()), String.format("select * from cartoon_tag left join tag  on cartoon_tag.tag_id=tag.id where tag.id in (%s) and cartoon_tag.cartoon_id=cartoon.id group by cartoon_tag.cartoon_id having count(1)=%s", StringUtils.join(cartoonVO.getTagIdList(), ","), CollectionUtils.size(cartoonVO.getTagIdList())));
        wrapper.exists(!CollectionUtils.isEmpty(cartoonVO.getAuthorIdList()), String.format("select * from cartoon_author left join author  on cartoon_author.author_id=author.id where author.id in (%s) and cartoon_author.cartoon_id=cartoon.id group by cartoon_author.cartoon_id having count(1)=%s", StringUtils.join(cartoonVO.getAuthorIdList(), ","), CollectionUtils.size(cartoonVO.getAuthorIdList())));

        wrapper.notExists(!CollectionUtils.isEmpty(cartoonVO.getNotTagIdList()), String.format("select * from cartoon_tag left join tag  on cartoon_tag.tag_id=tag.id where tag.id  in (%s) and cartoon_tag.cartoon_id=cartoon.id ", StringUtils.join(cartoonVO.getNotTagIdList(), ",")));

        wrapper.notExists(!CollectionUtils.isEmpty(cartoonVO.getNotAuthorIdList()), String.format("select * from cartoon_author left join author  on cartoon_author.author_id=author.id where author.id  in (%s) and cartoon_author.cartoon_id=cartoon.id ", StringUtils.join(cartoonVO.getNotAuthorIdList(), ",")));

        if (cartoonVO.getContinueMode() != null && cartoonVO.getContinueMode()) {
            wrapper.eq("`user_entity`.viewed", -1);
            wrapper.orderByDesc("`user_entity`.last_view_time");
        }
        if (cartoonVO.getUnViewedMode() != null && cartoonVO.getUnViewedMode()) {
            wrapper.isNull("`user_entity`.last_view_time")
                    .isNull("`user_entity`.viewed");
        }
        if (StringUtils.isNotEmpty(cartoonVO.getQueryProperty1())) {
            switch (cartoonVO.getQueryProperty1()) {
                case "all" -> {
                    //donothing
                }
                //未播放
                case "unViewed" -> wrapper.and(v -> v
                        .or(vv -> vv.exists("select * from user_entity  where  user_entity.entity_id=cartoon.id and user_entity.library_id=cartoon.library_id and user_entity.viewed=0"))
                        .or(vv -> vv.notExists("select * from user_entity  where  user_entity.entity_id=cartoon.id and user_entity.library_id=cartoon.library_id"))
                );
                //播放中
                case "viewing" ->
                        wrapper.exists("select * from user_entity  where  user_entity.entity_id=cartoon.id and user_entity.library_id=cartoon.library_id and user_entity.viewed=-1");
                //未匹配
                case "notMatched" -> wrapper.ne("matched", 1);
            }

        }

        String queryProperty2Property = cartoonVO.getQueryProperty2();
        String queryProperty2PropertyValue = cartoonVO.getQueryProperty2Value();
        if (StringUtils.isNotEmpty(queryProperty2Property) && StringUtils.isNotEmpty(queryProperty2PropertyValue)) {
            queryByProperty2(wrapper, queryProperty2Property, queryProperty2PropertyValue);
        }
        if (CollectionUtils.isNotEmpty(cartoonVO.getQueryProperty2List())) {
            for (PropertyValueVO propertyValueVO : cartoonVO.getQueryProperty2List()) {
                this.queryByProperty2(wrapper, propertyValueVO.getProperty(), propertyValueVO.getValue());
            }
        }

        return wrapper;
    }

    private void queryByProperty2(QueryWrapper<Cartoon> wrapper, String queryProperty2Property, String queryProperty2PropertyValue) {
        switch (queryProperty2Property) {
            case "tag" ->
                    wrapper.exists("select * from cartoon_tag  where cartoon_tag.tag_id={0} and cartoon_tag.cartoon_id=cartoon.id", queryProperty2PropertyValue);
            case "collection" ->
                    wrapper.exists("select * from movie_collection where movie_collection.collection_id={0} and movie_collection.entity_id=cartoon.id ", queryProperty2PropertyValue);
            case "author" ->
                    wrapper.exists("select * from cartoon_author where cartoon_author.author_id={0} and cartoon_author.cartoon_id=cartoon.id ", queryProperty2PropertyValue);
            case "filePath" -> {
                String filePath = queryProperty2PropertyValue;
                String parentPath = filePath.replaceAll("\\\\", "\\\\\\\\\\\\\\\\");
                wrapper.like("parent_file_path", parentPath);
            }
        }
    }

    @Override
    @Transactional
    public void merge(List<Integer> cartoonIdList, String parentTitle) {
        //所有子漫画
        List<Cartoon> allCartoonList = cartoonService.list(new QueryWrapper<Cartoon>().ne("type", CartoonTypeEnum.MAIN.getType()).in("id", cartoonIdList));

        List<Cartoon> parentCartoonList = cartoonService.list(new QueryWrapper<Cartoon>().eq("type", CartoonTypeEnum.MAIN.getType()).in("id", cartoonIdList));
        cartoonService.remove(new QueryWrapper<Cartoon>().eq("type", CartoonTypeEnum.MAIN.getType()).in("id", cartoonIdList));

        if (!CollectionUtils.isEmpty(parentCartoonList)) {
            List<Cartoon> childCartoon = cartoonService.list(new QueryWrapper<Cartoon>().in("parent_id", parentCartoonList.stream().map(Cartoon::getId).collect(Collectors.toList())));
            allCartoonList.addAll(childCartoon);
        }


        Cartoon parent = BeanUtils.copy(allCartoonList.get(0), Cartoon.class);
        parent.setId(null);
        parent.setType(CartoonTypeEnum.MAIN.getType());

        File file = new File(parent.getFilePath()).getParentFile();
        parent.setFilePath(file.getAbsolutePath());
        parent.setParentFilePath(file.getParentFile().getAbsolutePath());
        parent.setEpisode(0);
        cartoonService.save(parent);
        for (Cartoon cartoon : allCartoonList) {
            if (Objects.equals(cartoon.getMatched(), 1)) {
                parent.setTitle(cartoon.getTitle());
                parent.setDesc(cartoon.getDesc());
            }
            cartoon.setParentId(parent.getId());
            cartoon.setType(CartoonTypeEnum.EPISODE.getType());
            if (StringUtils.isEmpty(cartoon.getEpisodeName())) {
                cartoon.setEpisodeName(cartoon.getTitle());
            }
            cartoonService.updateOneAndClearCache(cartoon);
        }
        if (!StringUtils.isEmpty(parentTitle)) {
            parent.setTitle(parentTitle);
        }
        cartoonService.updateOneAndClearCache(parent);
        copyCartoonProperty(allCartoonList, parent);

    }

    @Override
    @Transactional
    public void copyCartoonProperty(List<Cartoon> source, Cartoon dest) {
        List<CartoonTag> tagList = new ArrayList<>();
        List<CartoonAuthor> authorList = new ArrayList<>();

        for (Cartoon cartoon : source) {
            tagList.addAll(cartoonTagService.selectAllByCartoonId(cartoon.getId()));
            authorList.addAll(cartoonAuthorService.selectAllByCartoonId(cartoon.getId()));
        }
        //添加tag 作者等信息
        cartoonTagService.bindWithTagId(dest.getId(), tagList.stream().map(CartoonTag::getTagId).collect(Collectors.toList()), null, true);
        cartoonAuthorService.bindWithAuthorId(dest.getId(), authorList.stream().map(CartoonAuthor::getAuthorId).collect(Collectors.toList()), null, true);
    }

    @Override
    @Transactional
    public void copyCartoonProperty(Cartoon source, Cartoon dest) {
        cartoonService.copyCartoonProperty(Lists.newArrayList(source), dest);

    }

    @Override
    public List<Cartoon> selectByParentId(Integer id) {
        return cartoonService.list(new QueryWrapper<Cartoon>().eq("parent_id", id).orderByAsc("episode"));
    }

    @Override
    public Cartoon getByJmttIdAndLibraryId(Integer jmttId, Integer libraryId) {
        List<Cartoon> cartoonList = cartoonService.list(new QueryWrapper<Cartoon>().eq("jmtt_id", jmttId).eq("library_id", libraryId).orderByDesc("type"));
        if (!CollectionUtils.isEmpty(cartoonList)) {
            return cartoonList.get(0);
        } else {
            return null;
        }

    }

    @Override
    @Transactional
    public void sortEpisode(List<EpisodeSortRequestVO> episodeSortRequest) {
        for (EpisodeSortRequestVO episodeSortRequestVO : episodeSortRequest) {
            LambdaUpdateWrapper<Cartoon> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(Cartoon::getId, episodeSortRequestVO.getId());
            updateWrapper.set(Cartoon::getEpisode, episodeSortRequestVO.getEpisode());
            cartoonService.update(updateWrapper);
        }
    }

    @Override
    public Cartoon getByNHentaiIdAndLibraryId(Integer nHentaiId, Integer libraryId) {
        return null;
    }

    @Override
    @Transactional
    public void markNeedAnalysisSimilarity(Integer cartoonId) {

        Cartoon cartoonDb = cartoonService.getById(cartoonId);
        LambdaUpdateWrapper<Cartoon> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(Cartoon::getNeedAnalysisSimilarity, 1);
        updateWrapper.eq(Cartoon::getId, cartoonId);
        cartoonService.update(updateWrapper);
        entitySimilarityFeatureService.removeByLibraryIdAndEntityId(cartoonDb.getLibraryId(), cartoonId);

    }

    @Override
    public List<LibraryBaiduUploadCondition> getLibraryBaiduUploadCondition() {
        return this.getBaseMapper().getLibraryBaiduUploadCondition();
    }

    @Override
    public long countByParentId(Integer parentId) {
        return cartoonService.count(new QueryWrapper<Cartoon>().eq("parent_id", parentId));
    }

    @Override
    @Transactional
    public void updateOneAndClearCache(Cartoon cartoon) {
        cartoonService.updateById(cartoon);
        cartoonService.clearCache(cartoon.getId());
    }

    @Override
    @Transactional
    public void clearCache(Integer cartoonId) {
        entityAllCacheService.remove(LibraryTypeEnum.CARTOON, cartoonId);
    }

    @Override
    public void batchRename(List<BatchRenameRequestVO.RenameEntityVO> renameData) {
        for (BatchRenameRequestVO.RenameEntityVO item : renameData) {
            Cartoon cartoon = new Cartoon();
            cartoon.setId(item.getId());
            cartoon.setTitle(item.getTitle());
            cartoonService.updateOneAndClearCache(cartoon);

        }
        for (BatchRenameRequestVO.RenameEntityVO item : renameData) {
            asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("cartoon", item.getId()), 1000);
        }
    }

    @Override
    public void batchRenamePage(List<BatchRenameRequestVO.RenameEntityVO> renameData) {
        for (BatchRenameRequestVO.RenameEntityVO item : renameData) {
            CartoonPage cartoon = new CartoonPage();
            cartoon.setId(item.getId());
            cartoon.setFileName(item.getTitle());
            cartoonPageService.updateById(cartoon);
        }
        for (BatchRenameRequestVO.RenameEntityVO item : renameData) {
            asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("cartoonPage", item.getId()), 1000);
        }
    }

    @Override
    public Cartoon getByLibraryIdAndTitle(Integer libraryId, String title) {
        return cartoonService.getOne(new QueryWrapper<Cartoon>().eq("library_id", libraryId).eq("title", title).last("limit 1"));
    }

    @Override
    public Cartoon getByParentIdAndEpisodeName(Integer parentId, String episodeName) {
        return cartoonService.getOne(new QueryWrapper<Cartoon>().eq("parent_id", parentId).eq("episode_name", episodeName).last("limit 1"));

    }

    @Override
    public Cartoon getByParentIdAndTitle(Integer parentId, String title) {
        return cartoonService.getOne(new QueryWrapper<Cartoon>().eq("parent_id", parentId).eq("title", title));
    }

    @Override
    public InputStream getPdfInputStream(Integer cartoonId) {
        Cartoon cartoon = cartoonService.getById(cartoonId);

        if (cartoon.getFileTypeEnum() != CartoonFileTypeEnum.PDF) {
            throw new RuntimeException("不是pdf");
        }


        //文件存储获取或者备份动态获取

        try {


            if (FileUtils.isExist(cartoon.getFilePath())) {
                return new FileInputStream(cartoon.getFilePath());
            } else {
                //通过备份动态获取
                ResourceBackup resourceBackup = resourceBackupService.getByUuidAndFileType(cartoon.getId().toString(), BackupFileTypeEnum.CARTOON.getType());
                if (!Objects.equals(resourceBackup.getUploadStatus(), 2)) {
                    throw new RuntimeException("未备份的文件");
                }
                return this.baiDuYunService.getFileInputStream(cartoonId.toString(), BackupFileTypeEnum.CARTOON.getType());
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public void uploadBd(Integer cartoonId) {
        cartoonService.uploadBd(cartoonId, null);
    }

    @Override
    public void uploadBd(Integer cartoonId, BaseTask.ProgressHandler progressHandler) {
        try {
            Cartoon cartoon = cartoonService.getById(cartoonId);

            if (cartoon.getTypeEnum() == CartoonTypeEnum.MAIN) {
                List<Cartoon> cartoonList = cartoonService.selectByParentId(cartoonId);
                cartoonList.forEach(cartoonSub -> {
                    BaseTask.ProgressHandler defaultProgressHandler = new BaseTask.ProgressHandler();
                    asyncHandleService.runBaiduUploadBigTask(o -> cartoonService.uploadBd(cartoonSub.getId(), progressHandler), cartoonSub.getTitle(), defaultProgressHandler);
                });
                return;
            }
            if (cartoon.getFileTypeEnum() == CartoonFileTypeEnum.IMAGE) {
                List<CartoonPage> cartoonPageList = cartoonPageService.selectByCartoonId(cartoonId);
                cartoonPageList.forEach(cartoonPage -> {
                    BaseTask.ProgressHandler defaultProgressHandler = new BaseTask.ProgressHandler();
                    asyncHandleService.runBaiduUploadSmallFileTask(o -> cartoonPageService.uploadBd(cartoonPage.getId(), progressHandler), cartoonPage.getFileName(), defaultProgressHandler);
                });
                return;
            }

            File file = new File(cartoon.getFilePath());
            if (!file.exists()) {
                if (progressHandler != null) {
                    progressHandler.error("文件不存在");
                }
                return;
            }
            if (resourceBackupService.isBackup(cartoon.getId().toString(), BackupFileTypeEnum.CARTOON.getType())) {

                //移动流程
                baiDuYunService.moveFile(cartoon.getId().toString(), BackupFileTypeEnum.CARTOON.getType(), file);
//                cartoon.setNeedUploadBd(0);
//                cartoon.setLastUploadPath(newPath);
//                cartoonService.updateOneAndClearCache(cartoon);
            } else {
                //上传流程
                if (progressHandler != null) {
                    progressHandler.progress(0.0, "预上传文件");
                }
//                PreUploadResponseVO preUploadResponseVO = baiDuYunService.preCreateFile(file, cartoon.getBdUploadId(), libraryService.getDataEncrypt(cartoon.getLibraryId()));
//                preUploadResponseVO.setCartoon(cartoon);
//                cartoon.setBdUploadId(preUploadResponseVO.getUploadId());
//                cartoonService.updateOneAndClearCache(cartoon);
//                if (Objects.equals(preUploadResponseVO.getReturnType(), 2)) {
//                    cartoon.setLastUploadPath(preUploadResponseVO.getPath());
//                    cartoon.setBdFsId(preUploadResponseVO.getInfo().getFsId());
//                } else if (!Objects.equals(preUploadResponseVO.getErrno(), 0)) {
//                    log.error("{}上传失败", preUploadResponseVO.getSrcFile().getAbsolutePath());
//                    if (progressHandler != null) {
//                        progressHandler.error("上传失败");
//                    }
//                    return;
//                } else {
                baiDuYunService.upload(file, cartoon.getId().toString(), BackupFileTypeEnum.CARTOON.getType(), libraryService.getDataPwd(cartoon.getLibraryId()), progressHandler);
//                    cartoon.setLastUploadPath(upload.getPath());
//                    cartoon.setBdFsId(upload.getFsId());
//                }
//                cartoon.setNeedUploadBd(0);
//                cartoonService.updateOneAndClearCache(cartoon);
            }
        } catch (Exception e) {
            log.error("error  is ", e);
        }
    }

    @Override
    @Transactional
    public void edit(CartoonUpdateRequestVO cartoonUpdateRequestVO) {
        if (CollectionUtils.size(cartoonUpdateRequestVO.getIdList()) == 1) {
            Cartoon cartoon = BeanUtils.copy(cartoonUpdateRequestVO, Cartoon.class);
            if (!StringUtils.isEmpty(cartoon.getNewParentFilePath())) {
                cartoon.setNewParentFilePath(StringUtils.trim(cartoon.getNewParentFilePath()));

            }
            Integer cartoonId = cartoonUpdateRequestVO.getIdList().get(0);
            cartoon.setId(cartoonId);

            cartoonService.updateOneAndClearCache(cartoon);
            Cartoon cartoonDb = cartoonService.getById(cartoonId);


            List<Integer> oldTagIdList = cartoonTagService.selectAllByCartoonId(cartoonId).stream().map(CartoonTag::getTagId).toList();
            List<Integer> newTagIdList = cartoonUpdateRequestVO.getTagList().stream().map(Tag::from).peek(tagService::checkDb).map(Tag::getId).toList();
            RetainAllUtils.CompareOldNewList<Integer> tagCompareOldNewList = RetainAllUtils.compareForDeleteAndAdd(oldTagIdList, newTagIdList);
            cartoonTagService.removeByCartoonIdAndInTagIdList(cartoonId, tagCompareOldNewList.getNeedDeleteList());
            cartoonTagService.bindWithTagId(cartoonId, tagCompareOldNewList.getNeedAddList(), null, false);


            List<Integer> oldAuthorIdList = cartoonAuthorService.selectAllByCartoonId(cartoonId).stream().map(CartoonAuthor::getAuthorId).toList();
            List<Integer> newAuthorIdList = cartoonUpdateRequestVO.getAuthorList().stream().map(Author::from).peek(authorService::checkDb).map(Author::getId).toList();
            RetainAllUtils.CompareOldNewList<Integer> authorCompareOldNewList = RetainAllUtils.compareForDeleteAndAdd(oldAuthorIdList, newAuthorIdList);
            cartoonAuthorService.removeByCartoonIdAndInAuthorIdList(cartoonId, authorCompareOldNewList.getNeedDeleteList());
            cartoonAuthorService.bindWithAuthorId(cartoonId, authorCompareOldNewList.getNeedAddList(), null, false);


            entityCollectionService.removeByLibraryIdEntityIdAndType(cartoon.getLibraryId(), cartoonId, CollectionTypeEnum.CUSTOMER);
            List<Collections> collectList = cartoonUpdateRequestVO.getCollectionList().stream().map(v -> Collections.from(v, cartoonDb.getLibraryId())).peek(collectionsService::checkDb).collect(Collectors.toList());

            entityCollectionService.bind(cartoonDb.getLibraryId(), cartoonId, collectList, CollectionTypeEnum.CUSTOMER);

        } else {
            //多个影片时，先获取公共的，然后把公共的清除，然后再根据传回来的修改
            List<Cartoon> cartoonList = cartoonUpdateRequestVO.getIdList().stream().map(cartoonService::getAllById).toList();

            Collection<CartoonTag> cartoonRetainTagList = RetainItem.getRetainCollection(cartoonList.stream().map(Cartoon::getTagList).collect(Collectors.toList()));
            List<Integer> cartoonRetainTagIdList = cartoonRetainTagList.stream().map(CartoonTag::getTagId).collect(Collectors.toList());
            List<Integer> newTagList = cartoonUpdateRequestVO.getTagList().stream().map(Tag::from).peek(tagService::checkDb).map(Tag::getId).collect(Collectors.toList());
            RetainAllUtils.CompareOldNewList<Integer> tagRetainResult = RetainAllUtils.compareForDeleteAndAdd(cartoonRetainTagIdList, newTagList);


            Collection<CartoonAuthor> cartoonRetainAuthorList = RetainItem.getRetainCollection(cartoonList.stream().map(Cartoon::getAuthorList).collect(Collectors.toList()));
            List<Integer> cartoonRetainAuthorIdList = cartoonRetainAuthorList.stream().map(CartoonAuthor::getAuthorId).collect(Collectors.toList());
            List<Integer> newAuthorList = cartoonUpdateRequestVO.getAuthorList().stream().map(Author::from).peek(authorService::checkDb).map(Author::getId).collect(Collectors.toList());
            RetainAllUtils.CompareOldNewList<Integer> authorRetainResult = RetainAllUtils.compareForDeleteAndAdd(cartoonRetainAuthorIdList, newAuthorList);


            Collection<EntityCollection> entityCollections = RetainItem.getRetainCollection(cartoonList.stream().map(Cartoon::getCollections).collect(Collectors.toList()));


            List<CartoonTag> needSaveTagList = new ArrayList<>();
            List<CartoonAuthor> needSaveAuthorList = new ArrayList<>();
            List<EntityCollection> needSaveCollectionList = new ArrayList<>();
            Set<Integer> needRefreshAmountCollectionId = new HashSet<>();
            int count = 1;
            List<Integer> cartoonIds = cartoonList.stream().map(Cartoon::getId).collect(Collectors.toList());
            cartoonAuthorService.removeByCartoonIdsAndInAuthorIdList(cartoonIds, authorRetainResult.getNeedDeleteList());
            cartoonTagService.removeByCartoonIdsAndInTagIdList(cartoonIds, tagRetainResult.getNeedDeleteList());


            List<EntityCollection> entityCollectionList = entityCollectionService.selectByLibraryIdAndEntityIds(cartoonList.get(0).getLibraryId(), cartoonIds);
            needRefreshAmountCollectionId.addAll(entityCollectionList.stream().map(EntityCollection::getCollectionId).toList());

            entityCollectionService.removeByLibraryIdAndEntityIdsAndTypeAndInCollectionIdList(cartoonList.get(0).getLibraryId(), cartoonIds, EntityCollectionTypeEnum.CUSTOMER, entityCollections.stream().map(EntityCollection::getCollectionId).collect(Collectors.toList()));
            for (Cartoon cartoon : cartoonList) {
                //保存标签
                needSaveTagList.addAll(cartoonTagService.bindWithTagId(cartoon.getId(), tagRetainResult.getNeedAddList(), null, false, false));

                //保存作者
                needSaveAuthorList.addAll(cartoonAuthorService.bindWithAuthorId(cartoon.getId(), authorRetainResult.getNeedAddList(), null, false, false));

                //保存收藏集
//                entityCollectionService.removeByLibraryIdAndEntityIdsAndTypeAndInCollectionIdList(cartoon.getLibraryId(),cartoon.getId(), CollectionTypeEnum.CUSTOMER, movieCollections.stream().map(EntityCollection::getCollectionId).collect(Collectors.toList()));
                EntityCollectionBindReturnVO bind = entityCollectionService.bind(cartoon.getLibraryId(), cartoon.getId(), cartoonUpdateRequestVO.getCollectionList().stream().map(v -> Collections.from(v, cartoon.getLibraryId())).peek(collectionsService::checkDb).collect(Collectors.toList()), false, CollectionTypeEnum.CUSTOMER, false);
                needSaveCollectionList.addAll(bind.getSaveList());
                needRefreshAmountCollectionId.addAll(bind.getCollectionId());
                log.info("处理第{}个,共{}个", count++, cartoonIds.size());
            }
            if (CollectionUtils.isNotEmpty(needSaveTagList)) {

                cartoonTagService.saveBatch(needSaveTagList);

            }
            if (CollectionUtils.isNotEmpty(needSaveAuthorList)) {

                cartoonAuthorService.saveBatch(needSaveAuthorList);

            }
            if (CollectionUtils.isNotEmpty(needSaveCollectionList)) {
                entityCollectionService.saveBatch(needSaveCollectionList);
            }
            needRefreshAmountCollectionId.forEach(collectionsService::refreshEntityAmount);


            if (!StringUtils.isEmpty(cartoonUpdateRequestVO.getNewParentFilePath())) {
                LambdaUpdateWrapper<Cartoon> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.set(Cartoon::getNewParentFilePath, StringUtils.trim(cartoonUpdateRequestVO.getNewParentFilePath()));
                updateWrapper.in(Cartoon::getId, cartoonUpdateRequestVO.getIdList());
                cartoonService.update(updateWrapper);
            }
            cartoonUpdateRequestVO.getIdList().stream().forEach(v -> entityAllCacheService.remove(LibraryTypeEnum.CARTOON, v));

        }
    }

    @Override
    @Transactional
    public void organize(Integer id) {
        Cartoon cartoon = cartoonService.getById(id);
        cartoon.setOldFilePath(cartoon.getFilePath());
        String newParentFilePath = cartoon.getNewParentFilePath();
        if (StringUtils.isEmpty(newParentFilePath)) {
            newParentFilePath = new File(cartoon.getFilePath()).getParentFile().getAbsolutePath();
        }

        if (Objects.equals(cartoon.getType(), CartoonTypeEnum.NORMAL.getType()) || Objects.equals(cartoon.getType(), CartoonTypeEnum.EPISODE.getType())) {
            //先数据库保存，然后确保没有重复的才批量移动
            this.organizeCarton(id, new File(newParentFilePath));
            this.moveCartoonPage(cartoon.getId());

        } else {
            cartoon.setOldFilePath(cartoon.getFilePath());
//            File newParentFile = new File(new File(cartoon.getNewParentFilePath()).getParentFile(), FileUtils.getCanSaveFileName(cartoon.getTitle()));
            File newParentFile = new File(newParentFilePath, FileUtils.getCanSaveFileName(cartoon.getTitle()));
            cartoon.setFilePath(newParentFile.getAbsolutePath());
            cartoon.setParentFilePath(newParentFile.getParentFile().getAbsolutePath());
            cartoonService.updateOneAndClearCache(cartoon);

            List<Cartoon> episodeList = cartoonService.selectByParentId(id);
            episodeList.forEach(v -> this.organizeCarton(v.getId(), newParentFile));
            episodeList.forEach(v -> this.moveCartoonPage(v.getId()));
            FileUtils.tryDeleteEmptyDirectory(cartoon.getOldFilePath());
        }
    }

    private void moveCartoonPage(Integer cartoonId) {
        Cartoon cartoon = cartoonService.getById(cartoonId);

        if (cartoon.getFileTypeEnum() == CartoonFileTypeEnum.IMAGE) {
            List<CartoonPage> cartoonPageList = cartoonPageService.selectByCartoonId(cartoonId);
            String oldFilePath = null;
            for (CartoonPage cartoonPage : cartoonPageList) {
                if (StringUtils.equalsIgnoreCase(cartoonPage.getFilePath(), cartoonPage.getOldFilePath())) {
                    continue;
                }
                FileUtils.move(new File(cartoonPage.getOldFilePath()), new File(cartoonPage.getFilePath()));
                oldFilePath = cartoonPage.getOldFilePath();
            }
            if (oldFilePath != null) {
                FileUtils.tryDeleteEmptyDirectory(new File(oldFilePath).getParentFile());
            }
        } else if (cartoon.getFileTypeEnum() == CartoonFileTypeEnum.PDF) {

            FileUtils.move(new File(cartoon.getOldFilePath()), new File(cartoon.getFilePath()));

        }
        //输出nfo文件
        generateNfo(cartoonId);
        FileUtils.tryDeleteEmptyDirectory(cartoon.getOldFilePath());
    }

    @Override
    public void generateNfo(Integer cartoonId) {
        try {
            Cartoon cartoon = cartoonService.getById(cartoonId);

            String oldInfoFilePath = cartoon.getInfoFilePath();

            File cartoonNfoFile = new File(cartoon.getFileTypeEnum() == CartoonFileTypeEnum.IMAGE ? cartoon.getFilePath() : cartoon.getParentFilePath(), FileUtils.getCanSaveFileName(cartoon.getTitle() + ".cartoon"));

            List<CartoonTag> tagList = cartoonTagService.selectAllByCartoonId(cartoonId);
            List<CartoonAuthor> authorList = cartoonAuthorService.selectAllByCartoonId(cartoonId);
            cartoon.setTagList(tagList);
            cartoon.setAuthorList(authorList);

            CartoonNfoVO cartoonNfoVO = CartoonNfoVO.from(cartoon, cartoon.getParentId() != null ? cartoonService.getById(cartoon.getParentId()) : null);
            String json = JsonUtils.toJsonPretty(cartoonNfoVO);
            FileUtils.mkdirDirectory(cartoonNfoFile.getParentFile());

            FileUtils.write(json.getBytes(StandardCharsets.UTF_8), cartoonNfoFile);
            cartoon.setInfoFilePath(cartoonNfoFile.getAbsolutePath());
            cartoonService.updateById(cartoon);

            if (!StringUtils.isEmpty(oldInfoFilePath) && !StringUtils.equalsIgnoreCase(oldInfoFilePath, cartoonNfoFile.getAbsolutePath())) {
                File oldNfoFile = new File(oldInfoFilePath);
                oldNfoFile.delete();
            }

        } catch (Exception e) {
            log.error("error is ", e);
        }
    }


    private void organizeCarton(Integer cartoonId, File newParentFile) {
        Cartoon cartoon = cartoonService.getById(cartoonId);
        if (StringUtils.isEmpty(cartoon.getEpisodeName())) {
            cartoon.setEpisodeName(cartoon.getTitle());
        }
        //新的漫画文件夹
        String cartoonFileName = getCartoonFileName(cartoon);
        File newCartoonDirectory = new File(newParentFile, FileUtils.getCanSaveFileName(cartoonFileName));
        cartoon.setOldFilePath(cartoon.getFilePath());
        cartoon.setFilePath(newCartoonDirectory.getAbsolutePath());
        cartoon.setParentFilePath(newCartoonDirectory.getParentFile().getAbsolutePath());

        cartoon.setNewParentFilePath(newParentFile.getAbsolutePath());
        cartoonService.updateById(cartoon);

        resourceBackupService.setNeedMove(cartoon.getId().toString(), BackupFileTypeEnum.CARTOON.getType());
        if (cartoon.getFileTypeEnum() == CartoonFileTypeEnum.PDF) {
            return;
        }

        List<CartoonPage> cartoonPageList = cartoonPageService.selectByCartoonId(cartoon.getId());
        for (CartoonPage cartoonPage : cartoonPageList) {
            cartoonPage.setOldFilePath(cartoonPage.getFilePath());
            cartoonPage.setParentFilePath(newCartoonDirectory.getAbsolutePath());
            File newFile = new File(newCartoonDirectory, FileUtils.getCanSaveFileName(cartoonPage.getFileName()));
            cartoonPage.setFilePath(newFile.getAbsolutePath());
            if (!StringUtils.equalsIgnoreCase(newFile.getAbsolutePath(), cartoonPage.getOldFilePath())) {
                if (newFile.exists()) {
                    log.error("移动异常情况：目标位置上已有文件：{}", newFile.getAbsolutePath());
                    throw new RuntimeException("移动异常情况：目标位置上已有文件");
                }
            }
            if (!new File(cartoonPage.getOldFilePath()).exists()) {
                log.error("移动异常情况：源文件缺失：{}", cartoonPage.getOldFilePath());
                throw new RuntimeException("移动异常情况：源文件缺失");
            }
            cartoonPageService.updateById(cartoonPage);
            resourceBackupService.setNeedMove(cartoonPage.getUuid(), BackupFileTypeEnum.CARTOON_PAGE.getType());
        }

        //移动
        if (!newCartoonDirectory.exists()) {
            boolean mkdirs = newCartoonDirectory.mkdirs();
            if (!mkdirs) {
                log.error("创建新文件夹失败：{}", newCartoonDirectory.getAbsolutePath());
                throw new RuntimeException("创建新文件夹失败");
            }
        }


    }

    private String getCartoonFileName(Cartoon cartoon) {
        if (cartoon.getFileTypeEnum() == CartoonFileTypeEnum.PDF) {
            String title = Objects.equals(cartoon.getType(), CartoonTypeEnum.EPISODE.getType()) ? cartoon.getEpisodeName() : cartoon.getTitle();
            return title + ".pdf";
        } else {
            return Objects.equals(cartoon.getType(), CartoonTypeEnum.EPISODE.getType()) ? cartoon.getEpisodeName() : cartoon.getTitle();
        }
    }

    /**
     * 获取特征值
     */
    @Override
    @Transactional
    public FeatureVO getFeature(Integer id) {
        Cartoon cartoon = cartoonService.getOne(new LambdaQueryWrapper<Cartoon>().eq(Cartoon::getId, id).select(Cartoon::getId, Cartoon::getTitle, Cartoon::getLibraryId));
        FeatureVO featureVO = new FeatureVO();
        featureVO.setTitle(cartoon.getTitle());
        EntitySimilarityFeature entitySimilarityFeature = entitySimilarityFeatureService.getByLibraryIdAndEntityId(cartoon.getLibraryId(), cartoon.getId());
        if (entitySimilarityFeature != null) {
            featureVO.setFeatureList(JsonUtils.parse(entitySimilarityFeature.getFeatureData(), new TypeReference<List<String>>() {
            }));
            return featureVO;
        }
        cartoon = cartoonService.getAllById(id);
        Set<String> featureSet = new HashSet<>();
        List<String> authorAList = cartoon.getAuthorList().stream().map(CartoonAuthor::getName).toList();
        List<String> tagAList = cartoon.getTagList().stream().map(CartoonTag::getTag).toList();
        featureSet.addAll(authorAList);
        featureSet.addAll(tagAList);
        List<String> featureList = featureSet.stream().toList();
        entitySimilarityFeature = new EntitySimilarityFeature();
        entitySimilarityFeature.setEntityId(id);
        entitySimilarityFeature.setLibraryId(cartoon.getLibraryId());
        entitySimilarityFeature.setFeatureData(JsonUtils.toJson(featureList));
        entitySimilarityFeatureService.save(entitySimilarityFeature);
        featureVO.setFeatureList(featureList);
        return featureVO;
    }


    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void computeSimilarity(Integer libraryId) {
        Library library = libraryService.getById(libraryId);
        List<Cartoon> cartoonList = cartoonService.list(new QueryWrapper<Cartoon>().eq("library_id", libraryId).eq("need_analysis_similarity", 1)

        );

        Map<Integer, List<String>> cartoonIdToFeatureList = new HashMap<>();
        for (Cartoon compareA : cartoonList) {
            log.info("正在分析：library_id：{}，id:{}", libraryId, compareA.getId());
            entitySimilarityService.removeByLibraryIdAndSimilarityTypeAndCompareAOrB(library.getId(), EntitySimilarityTypeEnum.NAME, compareA.getId());
            entitySimilarityService.removeByLibraryIdAndSimilarityTypeAndCompareAOrB(library.getId(), EntitySimilarityTypeEnum.PROPERTY, compareA.getId());
            cartoonService.computeSimilarity(library, cartoonIdToFeatureList, compareA);
            compareA.setNeedAnalysisSimilarity(0);
            cartoonService.updateById(compareA);
            log.info("分析结束：library_id：{}，id:{}", libraryId, compareA);

        }
    }


    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void computeSimilarity(Library library, Map<Integer, List<String>> cartoonIdToFeatureList, Cartoon compareACartoon) {
        Integer compareA = compareACartoon.getId();
        List<Integer> compareBList = cartoonService.list(new QueryWrapper<Cartoon>().eq("library_id", compareACartoon.getLibraryId())).stream().map(Cartoon::getId).toList();
        entitySimilarityService.computeSimilarity(library, compareA, compareBList, cartoonService::getFeature);
    }

    @Override
    public List<Cartoon> selectByLibraryId(Integer libraryId) {
        return cartoonService.list(new QueryWrapper<Cartoon>().eq("library_id", libraryId));
    }

    @Override
    @Transactional
    public void updateFromNfo(Integer id, Boolean isAppend) {
        Cartoon cartoon = cartoonService.getById(id);
        if (StringUtils.isEmpty(cartoon.getInfoFilePath())) {
            return;
        }
        File infoFile = new File(cartoon.getInfoFilePath());
        if (!infoFile.exists()) {
            return;
        }
        String nfo = new String(FileUtils.toBytes(infoFile), StandardCharsets.UTF_8);
        CartoonNfoVO cartoonNfoVO = JsonUtils.parse(nfo, CartoonNfoVO.class);

        BeanUtils.copy(cartoonNfoVO, cartoon);
        cartoonService.updateById(cartoon);
        List<Tag> tagList = cartoonNfoVO.getTagList().stream().map(Tag::from).peek(tagService::checkDb).toList();
        List<Author> authorList = cartoonNfoVO.getAuthorList().stream().map(Author::from).peek(authorService::checkDb).toList();
        cartoonTagService.bind(id, tagList, null, !isAppend);
        cartoonAuthorService.bind(id, authorList, null, !isAppend);


        if (Objects.equals(cartoonNfoVO.getType(), CartoonTypeEnum.EPISODE.getType())) {
            Cartoon parent = cartoonService.getByLibraryIdAndTitleAndType(cartoon.getLibraryId(), cartoonNfoVO.getParentTitle(), CartoonTypeEnum.MAIN);
            List<Integer> mergeList = new ArrayList<>();
            if (parent != null) {
                mergeList.add(parent.getId());
            }
            mergeList.add(cartoon.getId());
            cartoonService.merge(mergeList, cartoonNfoVO.getParentTitle());
        }


    }

    @Override
    public Cartoon getByLibraryIdAndTitleAndType(Integer libraryId, String title, CartoonTypeEnum typeEnum) {
        return cartoonService.getOne(new QueryWrapper<Cartoon>().eq("library_id", libraryId).eq("title", title).eq("type", typeEnum.getType()));
    }

    @Override
    @Transactional
    public void updateDownloaded(Integer cartoonId) {
        LambdaUpdateWrapper<Cartoon> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Cartoon::getId, cartoonId);
        updateWrapper.set(Cartoon::getDownloaded, DownloadedEnum.DONE.getType());

        cartoonService.update(updateWrapper);
    }
}
