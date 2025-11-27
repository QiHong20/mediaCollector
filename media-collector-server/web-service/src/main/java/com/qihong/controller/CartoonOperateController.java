package com.qihong.controller;

import com.qihong.annotations.ModifyData;
import com.qihong.common.task.executor.BaseTask;
import com.qihong.model.entity.Cartoon;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.enums.CartoonTypeEnum;
import com.qihong.model.enums.DownloadedEnum;
import com.qihong.model.vo.*;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.service.*;
import com.qihong.utils.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/cartoon/operate")
@Slf4j
public class CartoonOperateController extends BaseController {

    @Autowired
    private ICartoonService cartoonService;

    @Autowired
    private AsyncHandleService asyncHandleService;


    @Autowired
    private EMailService eMailService;

    @Autowired
    private IMovieFileService movieFileService;


    @Autowired
    private JmttCartoonScraperService jmttCartoonScraperService;


    @Autowired
    private NHentaiCartoonScraperService nHentaiCartoonScraperService;

    @PostMapping("merge")
    @ModifyData
    public Result<Void> merge(@RequestBody @Validated CartoonMergeRequestVO cartoonMergeRequestVO) {
        cartoonService.merge(cartoonMergeRequestVO.getCartoonList(), null);
        return success();
    }

    /**
     * 整理漫画文件（主要是移动）
     */
    @PostMapping("organize/{id}")
    @ModifyData
    public Result<Void> organize(@PathVariable Integer id) {

//        CountDownLatch countDownLatch = new CountDownLatch(1);
        asyncHandleService.runCartoonSingleQueueTask(o -> {
            cartoonService.organize(id);
//            countDownLatch.countDown();
        });
//        countDownLatch.await(2, TimeUnit.MINUTES);
        return success();
    }

    /**
     * 上传百度云
     */
    @PostMapping("uploadBd/{id}")
    @ModifyData
    public Result<Void> uploadBd(@PathVariable Integer id) {
        BaseTask.ProgressHandler defaultProgressHandler = new BaseTask.ProgressHandler();
        asyncHandleService.runBaiduUploadBigTask(o -> cartoonService.uploadBd(id, defaultProgressHandler), "" + id, defaultProgressHandler);
        return success();
    }

    /**
     * 重新生成nfo文件
     */
    @PostMapping("generateNfo/{id}")
    @ModifyData
    public Result<Void> generateNfo(@PathVariable Integer id) {

        asyncHandleService.runCartoonSingleQueueTask(o -> {
            cartoonService.generateNfo(id);
        });
        return success();
    }

    /**
     * 刷新漫画页信息
     */
    @PostMapping("refreshInfo/{id}")
    @ModifyData
    public Result<Void> refreshPageInfo(@PathVariable Integer id) {

        List<MovieFile> cartoonPages = movieFileService.selectByCartoonId(id);

        for (MovieFile cartoonPage : cartoonPages) {
            asyncHandleService.runFastFfmpegTask(movieFileService.updateCartoonPageInfo(cartoonPage.getId()));
        }

        return success();
    }

    /**
     * 取消禁漫天堂重组
     */
    @PostMapping("cancelJmttCompose/{id}")
    @ModifyData
    public Result<Void> cancelJmttCompose(@PathVariable Integer id) {

        Cartoon byId = cartoonService.getById(id);
        byId.setNotJmttCompose(1);
        cartoonService.updateById(byId);
        return success();
    }


    /**
     * 重新检测并下载缺失页面
     */
    @PostMapping("checkAndDownloadPage/{id}")
    @ModifyData
    public Result<Void> checkAndDownloadPage(@PathVariable Integer id) {

        Cartoon cartoon = cartoonService.getById(id);

        if (!Objects.equals(cartoon.getMatched(), 1)) {
            return success();
        }

        if (cartoon.getJmttId() != null) {
            CartoonScraperMeta movieScraperMeta = new CartoonScraperMeta(jmttCartoonScraperService.getScraperType(), cartoon.getId(), null, cartoon.getJmttId() + "");
            jmttCartoonScraperService.scraper(movieScraperMeta, true);
        } else if (cartoon.getNhentaiId() != null) {
            CartoonScraperMeta movieScraperMeta = new CartoonScraperMeta(jmttCartoonScraperService.getScraperType(), cartoon.getId(), null, cartoon.getNhentaiId() + "");
            nHentaiCartoonScraperService.scraper(movieScraperMeta, true);
        }
        asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("cartoon", cartoon.getId()));
        return success();
    }

    /**
     * 发送pdf
     */
    @RequestMapping("pdf/{id}/send/{mail}")
    @ModifyData
    public Result<Void> pdf(@PathVariable Integer id, @PathVariable String mail) {
        Cartoon cartoon = cartoonService.getById(id);
        List<File> imageList = getMovieFileFileList(id);
        File file = PdfUtils.generatePdfFile(imageList);
        eMailService.sendMail(mail, cartoon.getTitle(), cartoon.getTitle(), file, cartoon.getTitle() + ".pdf");
        return success();


    }

    /**
     * 下载pdf
     */
    @RequestMapping("pdf/{id}")
    @ModifyData
    public Result<byte[]> pdf(@PathVariable Integer id) {

        List<File> imageList = getMovieFileFileList(id);
        byte[] bytes = PdfUtils.generatePdf(imageList);
        return success(bytes);
    }

    private List<File> getMovieFileFileList(Integer id) {
        Cartoon cartoon = cartoonService.getById(id);

        List<MovieFile> cartoonPageList = new ArrayList<>();
        if (Objects.equals(cartoon.getType(), CartoonTypeEnum.MAIN.getType())) {

            List<Cartoon> cartoonList = cartoonService.selectByParentId(id);

            for (Cartoon childCartoon : cartoonList) {
                List<MovieFile> cartoonPages = movieFileService.selectByCartoonId(childCartoon.getId());
                movieFileService.sort(cartoonPages);
                cartoonPageList.addAll(cartoonPages);
            }
        } else {
            cartoonPageList = movieFileService.selectByCartoonId(id);
            movieFileService.sort(cartoonPageList);
        }


        List<File> imageList = cartoonPageList.stream()
                .map(v -> {
                    File file = new File(v.getFilePath());
                    if (!file.exists()) {
                        // 下载至临时位置
                        byte[] bytes = movieFileService.getBytesByUuid(v.getUuid());
                        try {
                            file = File.createTempFile(UuidUtils.getStringUuid(), "");
                            FileUtils.write(bytes, file);
                        } catch (Exception e) {
                            log.error("error is ", e);
                            return null;
                        }

                    }


                    //TODO 判断是否是jmtt的格式
                    if (cartoon.getJmttId() != null) {
                        //处理图片
                        byte[] imgByte = FileUtils.toBytes(file);
                        try {
                            imgByte = jmttCartoonScraperService.reComposeImage(cartoon, v, imgByte);
                            file = File.createTempFile(UuidUtils.getStringUuid(), "");
                            FileUtils.write(imgByte, file);
                        } catch (Exception e) {
                            log.error("error is ", e);
                            return null;
                        }
                    }

                    return file;

                    //获取漫画
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return imageList;
    }

    /**
     * 自动匹配
     */
    @PostMapping("autoMatch")
    @ModifyData
    public Result<CartoonMixInfoResponseVO> autoMatch(@RequestBody CartoonAutoMatchRequestVO cartoonAutoMatchRequestVO) throws InterruptedException {
        for (Integer cartoonId : cartoonAutoMatchRequestVO.getCartoonIdList()) {
            Cartoon cartoon = cartoonService.getById(cartoonId);
            if (cartoon.getMatched() == 1) {
                Thread.sleep(1000);
                continue;
            }
            SearchPage<CartoonSearchVO> search = nHentaiCartoonScraperService.search(cartoon.getTitle(), 1);
            if (CollectionUtils.size(search.getResults()) <= 0) {
                Thread.sleep(1000);
                continue;
            } else if (CollectionUtils.size(search.getResults()) == 1) {
                CartoonScraperMeta movieScraperMeta = new CartoonScraperMeta(nHentaiCartoonScraperService.getScraperType(), cartoonId, null, search.getResults().get(0).getSearchId());
                nHentaiCartoonScraperService.scraper(movieScraperMeta, false);
                asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("cartoon", cartoonId));
            } else {
                CartoonSearchVO maxRateCartoon = null;
                double maxRate = 0.0;
                //自动匹配
                for (CartoonSearchVO result : search.getResults()) {
                    byte[] imageA = HttpClientUtil.getBytes(result.getCoverUrl());
                    byte[] imageB = FileUtils.toBytes(movieFileService.getCover(cartoonId).getFilePath());
                    double v1 = ImageUtils.computeSimilarityByPh(imageA, imageB);
                    if (v1 < 0.5) {
                        continue;
                    }
                    double v2 = ImageUtils.computeSimilarityByHistogram(imageA, imageB);
                    if (v2 < 0.4) {
                        continue;
                    }
                    if ((v1 + v2) / 2 > maxRate) {
                        maxRate = (v1 + v2) / 2;
                        maxRateCartoon = result;
                    }
                    if (maxRate > 0.93) {
                        break;
                    }
                }
                if (maxRateCartoon != null) {
                    log.info("自动匹配");
                    CartoonScraperMeta movieScraperMeta = new CartoonScraperMeta(nHentaiCartoonScraperService.getScraperType(), cartoonId, null, maxRateCartoon.getSearchId());
                    nHentaiCartoonScraperService.scraper(movieScraperMeta, false);
                    asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("cartoon", cartoonId));
                }

            }

            Thread.sleep(1000);
        }

        return Result.success();
    }

    /**
     * jmtt 小于268850 的图片处理
     */
    @PostMapping("jmttImageHandle/{id}")
    @ModifyData
    public Result<Void> jmttImageHandle(@PathVariable Integer id) {
        Cartoon cartoon = cartoonService.getById(id);

        ValidateUtils.notNull(cartoon.getJmttId(), "未找到jmttid");
        ValidateUtils.assertTrue(cartoon.getJmttId() < 268850, "该id无需处理");
        List<MovieFile> cartoonPageList = movieFileService.selectByCartoonId(id);

        for (MovieFile cartoonPage : cartoonPageList) {
            if (Objects.equals(cartoonPage.getIsCover(), 1)) {
                continue;
            }
            File file = new File(cartoonPage.getFilePath());
            byte[] bytes = jmttCartoonScraperService.handleImageData(cartoonPage, cartoon, FileUtils.toBytes(file));
            FileUtils.write(bytes, file);

            cartoonPage.setUuid(UuidUtils.getStringUuid());
            movieFileService.updateById(cartoonPage);
        }

        asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("cartoon", id), 1000);
        return success();

    }

    /**
     * jmtt 小于268850 的图片处理
     */
    @PostMapping("jmttImageHandle/page/{id}")
    @ModifyData
    public Result<Void> jmttImagePageHandle(@PathVariable Integer id) {
        MovieFile cartoonPage = movieFileService.getById(id);
        if (Objects.equals(cartoonPage.getIsCover(), 1)) {
            return success();
        }
        Cartoon cartoon = cartoonService.getById(cartoonPage.getCartoonId());

        ValidateUtils.notNull(cartoon.getJmttId(), "未找到jmttid");
        ValidateUtils.assertTrue(cartoon.getJmttId() < 268850, "该id无需处理");


        File file = new File(cartoonPage.getFilePath());
        byte[] bytes = jmttCartoonScraperService.handleImageData(cartoonPage, cartoon, FileUtils.toBytes(file));
        FileUtils.write(bytes, file);

        cartoonPage.setUuid(UuidUtils.getStringUuid());
        movieFileService.updateById(cartoonPage);

        asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("cartoon", id), 1000);
        return success();

    }

//    /**
//     * 重新下载失败的漫画
//     */
//    @PostMapping("downloadFailedPage/{id}")
//    @ModifyData
//    public Result<Void> downloadFailedPage(@PathVariable Integer id) {
//        Cartoon cartoon = cartoonService.getById(id);
//
//        if (Objects.equals(cartoon.getType(), CartoonTypeEnum.MAIN.getType())) {
//            List<Cartoon> cartoonList = cartoonService.selectByParentId(id);
//            for (Cartoon subCartoon : cartoonList) {
//                reDownloadFailedPage(subCartoon.getId());
//            }
//
//        } else {
//            reDownloadFailedPage(id);
//        }
//        return success();
//
//    }

//    /**
//     * 重新下载漫画
//     */
//    @PostMapping("reDownload/{id}")
//    @ModifyData
//    public Result<Void> reDownload(@PathVariable Integer id) {
//        Cartoon cartoon = cartoonService.getById(id);
//        cartoon.setDownloaded(DownloadedEnum.DOWNLOADING.getType());
//        cartoonService.updateById(cartoon);
//        if (Objects.equals(cartoon.getType(), CartoonTypeEnum.MAIN.getType())) {
//            List<Cartoon> cartoonList = cartoonService.selectByParentId(id);
//            for (Cartoon subCartoon : cartoonList) {
//                subCartoon.setDownloaded(DownloadedEnum.DOWNLOADING.getType());
//                cartoonService.updateById(subCartoon);
//                reDownloadPage(subCartoon.getId());
//            }
//
//        } else {
//            reDownloadPage(id);
//        }
//        return success();
//
//    }


//    private void reDownloadPage(Integer id) {
//        List<MovieFile> cartoonPages = movieFileService.selectByCartoonId(id);
//        for (MovieFile cartoonPage : cartoonPages) {
//            movieFileService.download(cartoonPage.getId());
//        }
//    }

//    private void reDownloadFailedPage(Integer id) {
//        List<MovieFile> cartoonPages = movieFileService.selectByCartoonId(id);
//        for (MovieFile cartoonPage : cartoonPages) {
//            if (Objects.equals(cartoonPage.getDownloaded(), DownloadedEnum.FAILED.getType())) {
//                movieFileService.download(cartoonPage.getId());
//            }
//        }
//    }

}
