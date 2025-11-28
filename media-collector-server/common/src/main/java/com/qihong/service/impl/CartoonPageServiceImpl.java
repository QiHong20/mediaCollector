//package com.qihong.service.impl;
//
//import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
//import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
//import com.qihong.common.task.DownloadTask;
//import com.qihong.common.task.executor.AbstractTaskManager;
//import com.qihong.common.task.executor.BaseTask;
//import com.qihong.common.task.executor.DataUpdateTaskManager;
//import com.qihong.model.entity.Cartoon;
//import com.qihong.model.enums.BackupFileTypeEnum;
//import com.qihong.model.enums.CartoonPageSourceEnum;
//import com.qihong.model.enums.DownloadedEnum;
//import com.qihong.model.mapper.CartoonPageMapper;
//import com.qihong.model.vo.CartoonPageVO;
//import com.qihong.model.vo.ImageMetaInfo;
//import com.qihong.model.vo.LibraryBaiduUploadCondition;
//import com.qihong.service.*;
//import com.qihong.utils.*;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.io.IOUtils;
//import org.apache.commons.lang3.StringUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.util.CollectionUtils;
//
//import java.io.*;
//import java.net.URI;
//import java.util.Collection;
//import java.util.Comparator;
//import java.util.List;
//import java.util.Objects;
//import java.util.regex.Matcher;
//import java.util.regex.Pattern;
//import java.util.stream.Collectors;
//
/// **
// * @author qihong
// */
//@Service
//@Slf4j
//public class CartoonPageServiceImpl extends ServiceImpl<CartoonPageMapper, CartoonPage> implements ICartoonPageService {
//
//    @Autowired
//    private ICartoonService cartoonService;
//
//    @Autowired
//    private DataUpdateTaskManager dataUpdateTaskManager;
//
//    @Autowired
//    private ICartoonPageService cartoonPageService;
//
//    @Autowired
//    private IBaiduDeleteFileTaskService baiduDeleteFileTaskService;
//
//    @Autowired
//    private ILibraryService libraryService;
//
//    @Autowired
//    private IConfigService configService;
//
//    @Autowired
//    private BaiDuYunService baiDuYunService;
//
//    @Autowired
//    private CartoonPageFileCacheService cartoonPageFileCacheService;
//
//    @Autowired
//    private IResourceBackupService resourceBackupService;
//
//
//    @Autowired
//    private JmttCartoonScraperService jmttCartoonScraperService;
//
//
//    @Autowired
//    private AsyncHandleService asyncHandleService;
//
//    @Autowired
//    private MessageService messageService;
//
//
//    @Override
//    public AbstractTaskManager getDataUpdateTaskManager() {
//        return dataUpdateTaskManager;
//    }
//
//
//    @Override
//    public boolean saveBatch(Collection<CartoonPage> entityList) {
//        this.getBaseMapper().insertBatchSomeColumn(entityList);
//        return true;
//    }
//
//    @Override
//    public List<CartoonPage> getByCartoonId(Integer cartoonId) {
//        return cartoonPageService.list(new QueryWrapper<CartoonPage>()
//                .eq("cartoon_id", cartoonId)
//                .orderByAsc("sort"));
//    }
//
//    @Override
//    public CartoonPage getByCartoonIdAndFileName(Integer cartoonId, String fileName) {
//        return cartoonPageService.getOne(new QueryWrapper<CartoonPage>().eq("cartoon_id", cartoonId).eq("file_name", fileName));
//    }
//
//    @Override
//    @Transactional
//    public void removeByCartoonId(Integer cartoonId) {
//        List<CartoonPage> cartoonPageList = cartoonPageService.selectByCartoonId(cartoonId);
//        resourceBackupService.setNeedDeleteBatch(cartoonPageList.stream().map(CartoonPage::getUuid).collect(Collectors.toList()), BackupFileTypeEnum.CARTOON_PAGE.getType());
//        cartoonPageService.remove(new QueryWrapper<CartoonPage>().eq("cartoon_id", cartoonId));
//    }
//
//    @Override
//    public CartoonPage saveLocalPage(Integer cartoonId, File cartoonFile, Integer libraryId) {
//        CartoonPage cartoonPage = new CartoonPage();
//        cartoonPage.setCartoonId(cartoonId);
//        cartoonPage.setLibraryId(libraryId);
//        cartoonPage.setSource(CartoonPageSourceEnum.LOCAL.getType());
//        cartoonPage.setFilePath(cartoonFile.getAbsolutePath());
//        cartoonPage.setFileName(new File(cartoonFile.getAbsolutePath()).getName());
//        cartoonPage.setParentFilePath(cartoonFile.getParentFile().getAbsolutePath());
//        cartoonPage.setFileSize(cartoonFile.length());
//        //获取图片的顺序，通过文件名中获取数字
//        cartoonPageService.save(cartoonPage);
//        Integer id = cartoonPage.getId();
//        asyncHandleService.waitTimeAsyncHandle((o) -> getDataUpdateTaskManager().addTask(cartoonPageService.updateCartoonPageInfo(id)), 10000);
//        return cartoonPage;
//
//
//    }
//
//
////    private static Integer getSort(String filePath) {
////        Pattern pattern = Pattern.compile("\\d+\\.?\\d*", Pattern.DOTALL);
////        Matcher matcher = pattern.matcher(filePath);
////        String v = "0";
////        while (matcher.find()) {
////            v = matcher.group(0);
////            return Integer.parseInt(v);
////        }
////        return Integer.parseInt(v);
////    }
//
//
//    @Override
//    public CartoonPage getByUrl(Integer cartoonId, String imageUrl) {
//        return cartoonPageService.getOne(new QueryWrapper<CartoonPage>()
//                .eq("url", imageUrl)
//                .eq("cartoon_id", cartoonId)
//                .last("limit 1")
//        );
//    }
//
//    @Override
//    @Transactional
//    public void setCartoonPageDownloaded(Integer cartoonPageId) {
//        //仅修改downloaded字段
//        CartoonPage cartoonPageUpdate = new CartoonPage();
//        cartoonPageUpdate.setId(cartoonPageId);
//        cartoonPageUpdate.setDownloaded(DownloadedEnum.DONE.getType());
//        cartoonPageService.updateById(cartoonPageUpdate);
//        CartoonPage cartoonPage = cartoonPageService.getById(cartoonPageId);
//        long count = cartoonPageService.count(new QueryWrapper<CartoonPage>()
//                .eq("cartoon_id", cartoonPage.getCartoonId())
//                .eq("downloaded", DownloadedEnum.WAIT.getType())
//        );
//        if (count == 0) {
//            cartoonService.setCartoonDownloaded(cartoonPage.getCartoonId());
//        }
//    }
//
//    @Override
//    public CartoonPage getByCartoonIdAndIndex(Integer id, Integer resourceIndex) {
//        final List<CartoonPage> list = cartoonPageService.list(new QueryWrapper<CartoonPage>()
//                .eq("cartoon_id", id)
//                .eq("sort", resourceIndex));
//        if (list.size() > 1) {
//            log.error("错误的长度.");
//        }
//        if (list.size() <= 0) {
//            log.error("错误的长度.");
//        }
//        return list.get(0);
//
//
//    }
//
//    @Override
//    public CartoonPage getByFilePath(String absolutePath) {
//        return cartoonPageService.getOne(new QueryWrapper<CartoonPage>().eq("file_path", absolutePath));
//    }
//
//    @Override
//    public CartoonPage getByUuid(String uuid) {
//        return cartoonPageService.getOne(new QueryWrapper<CartoonPage>().eq("uuid", uuid));
//    }
//
//    @Override
//    public List<CartoonPage> selectByCartoonId(Integer cartoonId) {
//        CartoonPageVO cartoonPageVO = new CartoonPageVO();
//        cartoonPageVO.setCartoonId(cartoonId);
//        return cartoonPageService.selectList(cartoonPageVO);
//    }
//
//    public static String getNumber(String text) {
//        String regex = "\\d+";
//        Pattern pattern = Pattern.compile(regex);
//        Matcher matcher = pattern.matcher(text);
//
//        String number = null;
//        while (matcher.find()) {
//            number = matcher.group();
//        }
//
//        if (StringUtils.isEmpty(number)) {
//            return "";
//        }
//
//        return number;
//
//    }
//
//    public static Long getInteger(String text) {
//        String regex = "\\d+";
//        Pattern pattern = Pattern.compile(regex);
//        Matcher matcher = pattern.matcher(text);
//
//        String number = null;
//        while (matcher.find()) {
//            number = matcher.group();
//        }
//
//        if (StringUtils.isEmpty(number)) {
//            return 0L;
//        }
//        return Long.parseLong(number);
//
//    }
//
//
//    @Override
//    public List<CartoonPage> selectNotAnalyseHashList(Integer cartoonId) {
//        QueryWrapper<CartoonPage> wrapper = new QueryWrapper<>();
//        wrapper.isNull("cartoon_page_hash.md5");
//        wrapper.eq("cartoon_page.cartoon_id", cartoonId);
//        return this.getBaseMapper().selectNotAnalyseHashList(wrapper);
//    }
//
//    @Override
//    public CartoonPage getCover(Integer cartoonId) {
//        return cartoonPageService.getOne(new QueryWrapper<CartoonPage>()
//                .eq("cartoon_id", cartoonId)
//                .orderByDesc("is_cover", "sort")
//                .last("limit 1")
//        );
//    }
//
//    @Override
//    public long countUnDownloadedByCartoonId(Integer cartoonId) {
//        return cartoonPageService.count(new QueryWrapper<CartoonPage>()
//                .eq("cartoon_id", cartoonId)
//                .ne("downloaded", DownloadedEnum.DONE.getType())
//        );
//    }
//
//    @Override
//    public List<CartoonPage> selectList(CartoonPageVO cartoonPageVO) {
//        QueryWrapper<CartoonPage> queryWrapper = new QueryWrapper<>();
//        queryWrapper.in(!CollectionUtils.isEmpty(cartoonPageVO.getIdList()), "`cartoon_page`.id", cartoonPageVO.getIdList());
//        queryWrapper.eq(cartoonPageVO.getLibraryId() != null, "`cartoon_page`.library_id", cartoonPageVO.getLibraryId());
//        queryWrapper.eq(cartoonPageVO.getCartoonId() != null, "`cartoon_page`.cartoon_id", cartoonPageVO.getCartoonId());
/// /        if (SubjectUtils.getUser() != null) {
/// /            wrapper.select("cartoon_page.*", "( SELECT count(1) FROM user_favorite WHERE user_favorite.entity_id = cartoon_page.id AND user_favorite.type=3 and user_favorite.user_id=" + SubjectUtils.getUser().getId() + ") as is_favorite");
/// /        }
//
//        queryWrapper.orderByAsc("file_name");
//        List<CartoonPage> list = this.getBaseMapper().selectCartoonPageList(queryWrapper, cartoonPageVO);
//        int max = list.stream().map(CartoonPage::getFileName).mapToInt(StringUtils::length).max().orElse(20);
////        list.sort(Comparator.comparingLong(a -> getInteger(a.getFileName())));
//        list.sort(Comparator.comparing(a -> StringUtils.leftPad(getNumber(a.getFileName()), max, "0")));
//        return list;
//    }
//
//    @Override
//    public long getSumFileSizeByLibraryId(Integer id) {
//        return this.getBaseMapper().getSumFileSizeByLibraryId(id);
//    }
//
//    @Override
//    public List<LibraryBaiduUploadCondition> getLibraryBaiduUploadCondition() {
//        return this.getBaseMapper().getLibraryBaiduUploadCondition();
//    }
//
//    @Override
//    public byte[] getBytesByUuid(String uuid) {
//        CartoonPage cartoonPage = cartoonPageService.getByUuid(uuid);
//        if (cartoonPage == null
//                || (Objects.equals(cartoonPage.getSource(), CartoonPageSourceEnum.NETWORK.getType()) && !Objects.equals(cartoonPage.getDownloaded(), DownloadedEnum.DONE.getType()))) {
//            return null;
//        }
//
//        byte[] binaryData;
//
//        if (cartoonPage.getSourceEnum() == CartoonPageSourceEnum.PDF_PART) {
//            Cartoon cartoon = cartoonService.getById(cartoonPage.getCartoonId());
//            PdfUtils.PdfDataVO.PdfImageInfoVO pdfPos = cartoonPage.getPdfPosVO();
//
//            File file = new File(cartoon.getFilePath());
//            if (file.exists()) {
//                binaryData = PdfUtils.getPdfImageDataOfPage(file, pdfPos.getPage(), pdfPos.getName());
//            } else {
//                File cartoonFile = baiDuYunService.getFile(cartoon.getId().toString(), BackupFileTypeEnum.CARTOON.getType());
//                binaryData = PdfUtils.getPdfImageDataOfPage(cartoonFile, pdfPos.getPage(), pdfPos.getName());
//            }
//        } else {
//            File file = new File(cartoonPage.getFilePath());
//            if (file.exists()) {
//                binaryData = FileUtils.toBytes(file);
//            } else if (resourceBackupService.isBackup(cartoonPage.getUuid(), BackupFileTypeEnum.CARTOON_PAGE.getType())) {
//                binaryData = baiDuYunService.getFileBytes(cartoonPage.getUuid(), BackupFileTypeEnum.CARTOON_PAGE.getType(), 0, cartoonPage.getFileSize() - 1);
//            } else {
//                throw new RuntimeException("未找到该漫画页");
//            }
//
//        }
//        return binaryData;
//    }
//
//
//    @Override
//    public File getFileByUuid(String uuid) {
//        return cartoonPageFileCacheService.getFileWithTempFile(uuid, uuidKey -> {
//            CartoonPage cartoonPage = cartoonPageService.getByUuid(uuid);
//            if (cartoonPage == null
//                    || (Objects.equals(cartoonPage.getSource(), CartoonPageSourceEnum.NETWORK.getType()) && !Objects.equals(cartoonPage.getDownloaded(), DownloadedEnum.DONE.getType()))) {
//                return null;
//            }
//
//            byte[] binaryData = null;
//
//            if (cartoonPage.getSourceEnum() == CartoonPageSourceEnum.PDF_PART) {
//                Cartoon cartoon = cartoonService.getById(cartoonPage.getCartoonId());
//                PdfUtils.PdfDataVO.PdfImageInfoVO pdfPos = cartoonPage.getPdfPosVO();
//
//                File file = new File(cartoon.getFilePath());
//                if (file.exists()) {
//
//                    binaryData = PdfUtils.getPdfImageDataOfPage(file, pdfPos.getPage(), pdfPos.getName());
//                } else {
//                    File cartoonFile = baiDuYunService.getFile(cartoon.getId().toString(), BackupFileTypeEnum.CARTOON.getType());
//                    binaryData = PdfUtils.getPdfImageDataOfPage(cartoonFile, pdfPos.getPage(), pdfPos.getName());
//                }
//            } else {
//                File file = new File(cartoonPage.getFilePath());
//                if (file.exists()) {
//                    binaryData = FileUtils.toBytes(file);
//
//                } else if (resourceBackupService.isBackup(cartoonPage.getUuid(), BackupFileTypeEnum.CARTOON_PAGE.getType())) {
//                    File fileWithBytes = baiDuYunService.getFile(cartoonPage.getUuid(), BackupFileTypeEnum.CARTOON_PAGE.getType());
//                    File tempFile = FileUtils.createTempFile();
//                    try (FileInputStream fileInputStream = new FileInputStream(fileWithBytes); FileOutputStream outputStream = new FileOutputStream(tempFile)) {
//                        IOUtils.copy(fileInputStream, outputStream);
//                    } catch (Exception e) {
//                        throw new RuntimeException(e);
//                    }
//                    return tempFile;
//                } else {
//                    throw new RuntimeException("未找到该漫画页");
//                }
//            }
//
//            if (binaryData != null) {
//                File tempFile = FileUtils.createTempFile();
//                FileUtils.write(binaryData, tempFile);
//                return tempFile;
//
//            }
//            return null;
//
//        });
//
//    }
//
//    @Override
//    public void uploadBd(Integer cartoonPageId) {
//        cartoonPageService.uploadBd(cartoonPageId, null);
//    }
//
//    @Override
//    public void uploadBd(Integer cartoonPageId, BaseTask.ProgressHandler progressHandler) {
//
//        try {
//            CartoonPage cartoonPage = cartoonPageService.getById(cartoonPageId);
//            if (StringUtils.isEmpty(cartoonPage.getFilePath())) {
//                return;
//            }
//            File file = new File(cartoonPage.getFilePath());
//            if (!file.exists()) {
//                return;
//            }
//
//            baiDuYunService.upload(file, cartoonPage.getUuid(), BackupFileTypeEnum.CARTOON_PAGE.getType(), libraryService.getDataPwd(cartoonPage.getLibraryId()), progressHandler);
//            baiDuYunService.moveFile(cartoonPage.getUuid(), BackupFileTypeEnum.CARTOON_PAGE.getType(), file);
//
//        } catch (Exception e) {
//            log.error("error is ", e);
//        }
//    }
//
//    @Override
//    public void checkAndSave(Integer cartoonId, List<CartoonPage> pageList) {
//        List<CartoonPage> cartoonPageList = cartoonPageService.selectByCartoonId(cartoonId);
//        List<CartoonPage> newPageList = pageList
//                .stream()
//                .filter(v -> cartoonPageList
//                        .stream()
//                        .noneMatch(vv -> StringUtils.equalsIgnoreCase(getPageName(vv.getUrl()), getPageName(v.getUrl()))))
//                .collect(Collectors.toList());
//        if (!CollectionUtils.isEmpty(newPageList)) {
//            cartoonPageService.saveBatch(newPageList);
//        }
//    }
//
//    private static String getPageName(String url) {
//        return URI.create(url).getPath();
//    }
//
//    @Override
//    public void download(Integer cartoonPageId) {
//        CartoonPage cartoonPage = cartoonPageService.getById(cartoonPageId);
//        if (Objects.equals(cartoonPage.getDownloaded(), DownloadedEnum.DOWNLOADING.getType())) {
//            return;
//        }
//
//        cartoonPage.setDownloaded(DownloadedEnum.DOWNLOADING.getType());
//        cartoonPage.setUuid(UuidUtils.getStringUuid());
//        cartoonPageService.updateById(cartoonPage);
//        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
//
//        switch (cartoonPage.getSourceTypeEnum()) {
//            case JMTT -> {
//                DownloadTask downloadTask = jmttCartoonScraperService.getDownloadPageTask(jmttCartoonScraperService.getUrl(cartoonPage.getUrl()), byteArrayOutputStream);
//                downloadTask.successHandle(o -> {
//                    File destFile = new File(cartoonPage.getFilePath());
//                    switch (cartoonPage.getSourceTypeEnum()) {
//                        case JMTT -> {
//                            byte[] imageData = byteArrayOutputStream.toByteArray();
//                            if (!Objects.equals(cartoonPage.getIsCover(), 1)) {
//                                Cartoon cartoon = cartoonService.getById(cartoonPage.getCartoonId());
//                                imageData = jmttCartoonScraperService.handleImageData(cartoonPage, cartoon, imageData);
//                            }
//                            FileUtils.write(imageData, destFile);
//                        }
//                        default -> throw new RuntimeException("未知的类型");
//                    }
//
//                    log.info("成功下载一个图片");
//                    cartoonPage.setDownloaded(DownloadedEnum.DONE.getType());
//                    cartoonPage.setFileSize(destFile.length());
//
//
//                    ImageMetaInfo imageMetaInfoByFfmpeg = ImageUtils.getImageMetaInfoByFfmpeg(destFile);
//                    cartoonPage.setWidth(imageMetaInfoByFfmpeg.getWidth());
//                    cartoonPage.setHeight(imageMetaInfoByFfmpeg.getHeight());
//                    cartoonPageService.updateById(cartoonPage);
//                    long count = cartoonPageService.countUnDownloadedByCartoonId(cartoonPage.getCartoonId());
//                    if (count <= 0) {
//                        cartoonService.updateDownloaded(cartoonPage.getCartoonId());
//                        asyncHandleService.waitTimeAsyncHandle(oo -> messageService.notifyRefreshInfo("cartoon", cartoonPage.getCartoonId()));
//                    }
//                    asyncHandleService.waitTimeAsyncHandle(oo -> messageService.notifyRefreshCartoonPage(cartoonPage.getId()));
//                }).errorHandle(o -> {
//                    log.info("下载图片发生异常:{}", JsonUtils.toJson(cartoonPage));
//                    cartoonPage.setDownloaded(DownloadedEnum.FAILED.getType());
//                    cartoonPageService.updateById(cartoonPage);
//                });
//                asyncHandleService.download(downloadTask);
//            }
//            default -> throw new RuntimeException("未知的类型");
//        }
//
//
//    }
//
//
//    /**
//     * ready file byte by byte.
//     *
//     * @param cartoonPage cartoonPage.
//     * @param start       long.
//     * @param end         long.
//     * @return byte array.
//     * @throws IOException exception.
//     */
//    @Override
//    public byte[] readByteRange(CartoonPage cartoonPage, long start, long end) throws IOException {
//        File file = new File(cartoonPage.getFilePath());
//        if (!file.exists() && !resourceBackupService.isBackup(cartoonPage.getUuid(), BackupFileTypeEnum.CARTOON_PAGE.getType())) {
//            throw new RuntimeException("未找到该文件");
//        }
//        if (file.exists()) {
//            try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
//                raf.seek(start);
//                byte[] result = new byte[(int) (end - start) + 1];
//                raf.read(result);
//                return result;
//            }
//        } else {
//            //从百度云获取
//            return baiDuYunService.getFileBytes(cartoonPage.getUuid(), BackupFileTypeEnum.CARTOON_PAGE.getType(), start, end);
//        }
//    }
//
//    /**
//     * ready file byte by byte.
//     *
//     * @param cartoonPage cartoonPage.
//     * @param start       long.
//     * @param end         long.
//     * @return byte array.
//     * @throws IOException exception.
//     */
//    @Override
//    public void readByteRange(OutputStream os, CartoonPage cartoonPage, long start, long end) throws IOException {
//        File file = new File(cartoonPage.getFilePath());
//        if (!file.exists() && !resourceBackupService.isBackup(cartoonPage.getUuid(), BackupFileTypeEnum.CARTOON_PAGE.getType())) {
//            throw new RuntimeException("未找到该文件");
//        }
//        if (file.exists()) {
/// /            BaiDuYunService.TempFileBytes tempFileBytes = new BaiDuYunService.TempFileBytes(file);
/// /            tempFileBytes.setSkip(start);
/// /            tempFileBytes.setDataLength(end - start + 1);
/// /            try (InputStream is = tempFileBytes.getInputStream()) {
/// /                IOUtils.copy(is, os);
/// /            }
//            FileUtils.copy(file, os, start, end);
//        } else {
//            //从百度云获取
//            //获取到多少就写入多少
//            baiDuYunService.getFileInputStreamWriteOutputStream(
//                    cartoonPage.getUuid(),
//                    BackupFileTypeEnum.CARTOON_PAGE.getType(),
//                    start,
//                    end,
//                    os);
//        }
//    }
//
//    @Override
//    public BaseTask updateCartoonPageInfo(Integer id) {
//        return new BaseTask() {
//            @Override
//            public Object task() throws InterruptedException {
//                CartoonPage cartoonPage = cartoonPageService.getById(id);
//
//                File imageFile = new File(cartoonPage.getFilePath());
//                if (!imageFile.exists()) {
//                    return null;
//                }
//                if (cartoonPage.getWidth() != null) {
//                    return cartoonPage;
//                }
//                ImageMetaInfo imageMetaInfoByFfmpeg = ImageUtils.getImageMetaInfoByFfmpeg(imageFile);
//                cartoonPage.setHeight(imageMetaInfoByFfmpeg.getHeight());
//                cartoonPage.setWidth(imageMetaInfoByFfmpeg.getWidth());
//                cartoonPage.setFileSize(imageMetaInfoByFfmpeg.getFileSize());
//                cartoonPageService.updateById(cartoonPage);
//                return cartoonPage;
//
//            }
//
//            @Override
//            public String getTaskName() {
//                return "更新漫画页数据";
//            }
//
//        };
//    }
//}
//
//
