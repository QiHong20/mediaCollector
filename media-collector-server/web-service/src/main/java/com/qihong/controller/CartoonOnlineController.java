package com.qihong.controller;

import com.qihong.annotations.ModifyData;
import com.qihong.common.task.DownloadTask;
import com.qihong.model.entity.Cartoon;
import com.qihong.model.enums.CartoonScraperTypeEnum;
import com.qihong.model.vo.*;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.service.*;
import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/cartoon/online")
@Slf4j
public class CartoonOnlineController extends BaseController {


    @Autowired
    private ICartoonService cartoonService;


    @Autowired
    private JmttCartoonScraperService jmttCartoonScraperService;

    @Autowired
    private EHentaiCartoonScraperService eHentaiCartoonScraperService;


    @Autowired
    private NHentaiCartoonScraperService nHentaiCartoonScraperService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    /**
     * 搜索可匹配漫画
     */
    @PostMapping("search")
    public Result<PageResultVO<CartoonMatchListResponseVO>> matchList(@RequestBody @Validated CartoonMatchListRequestVO cartoonMatchListRequestVO) {
        CartoonScraperTypeEnum scraperTypeEnum = cartoonMatchListRequestVO.getType();

        switch (scraperTypeEnum) {
            case JMTT -> {
                SearchPage<CartoonSearchVO> page = jmttCartoonScraperService.search(cartoonMatchListRequestVO.getTitle(), cartoonMatchListRequestVO.getPage());
                log.info(JsonUtils.toJson(page));
                return success(new PageResultVO<>(page.getResults().stream().map(CartoonMatchListResponseVO::from).peek(v -> {
                    if (cartoonMatchListRequestVO.getLibraryId() == null) {
                        return;
                    }
                    Cartoon cartoon = cartoonService.getByJmttIdAndLibraryId(Integer.parseInt(v.getMatchId()), cartoonMatchListRequestVO.getLibraryId());
                    if (cartoon != null) {
                        v.setCartoonId(cartoon.getId());
                    }

                }).collect(Collectors.toList()), page.getTotalResults()));
            }
//            case E_HENTAIL -> {
//                SearchPage<CartoonSearchVO> page = eHentaiCartoonScraperService.search(cartoonMatchListRequestVO.getTitle(), cartoonMatchListRequestVO.getPage());
//                log.info(JsonUtils.toJson(page));
//                return success(new PageResultVO<>(page.getResults().stream().map(CartoonMatchListResponseVO::from).peek(v -> {
//                }).collect(Collectors.toList()), page.getTotalResults()));
//            }
            case N_HENTAIL -> {
                SearchPage<CartoonSearchVO> page = nHentaiCartoonScraperService.search(cartoonMatchListRequestVO.getTitle(), cartoonMatchListRequestVO.getPage());
                log.info(JsonUtils.toJson(page));
                return success(new PageResultVO<>(page.getResults().stream().map(CartoonMatchListResponseVO::from).peek(v -> {
                    if (cartoonMatchListRequestVO.getLibraryId() == null) {
                        return;
                    }
                    Cartoon cartoon = cartoonService.getByNHentaiIdAndLibraryId(Integer.parseInt(v.getMatchId()), cartoonMatchListRequestVO.getLibraryId());
                    if (cartoon != null) {
                        v.setCartoonId(cartoon.getId());
                    }
                }).collect(Collectors.toList()), page.getTotalResults()));
            }
        }

        return success(new PageResultVO<>(new ArrayList<>(), 0L));
    }


    /**
     * 搜索可匹配漫画
     */
    @PostMapping("info")
    public Result<CartoonOnlineInfoResponseVO> info(@RequestBody @Validated MatchCartoonInfoOperateRequestVO matchCartoonInfoOperateRequestVO) {
        CartoonScraperTypeEnum scraperTypeEnum = matchCartoonInfoOperateRequestVO.getType();
        CartoonScraperService cartoonScraperService;
        switch (scraperTypeEnum) {
            case JMTT -> cartoonScraperService = jmttCartoonScraperService;
            case N_HENTAIL -> cartoonScraperService = nHentaiCartoonScraperService;
            default -> throw new RuntimeException("未知的类型");
        }
        CartoonScraperMeta cartoonScraperMeta = new CartoonScraperMeta();
        cartoonScraperMeta.setCartoonScraperTypeEnum(scraperTypeEnum);
        cartoonScraperMeta.setTarget(matchCartoonInfoOperateRequestVO.getMatchedId());
        CartoonSearchVO info = cartoonScraperService.getInfo(cartoonScraperMeta);
        return success(CartoonOnlineInfoResponseVO.from(info));

    }


    @GetMapping("file/byte/{type}")
    public ResponseEntity<byte[]> bytePoster(@RequestParam String url, @PathVariable("type") Integer type) throws IOException {
        ResponseEntity.BodyBuilder response = ResponseEntity
                .ok();
        switch (CartoonScraperTypeEnum.parse(type)) {
            case JMTT -> {
                //不走代理
//                HttpClientUtil.notNeedProxy();
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

                DownloadTask downloadTask = jmttCartoonScraperService.getDownloadPageTask(jmttCartoonScraperService.getUrl(url), byteArrayOutputStream);
                downloadTask.run();

                return response
                        .cacheControl(CacheControl.maxAge(60, TimeUnit.DAYS))
                        .body(byteArrayOutputStream.toByteArray());
            }
            case N_HENTAIL -> {
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

                DownloadTask downloadTask = nHentaiCartoonScraperService.getDownloadPageTask(nHentaiCartoonScraperService.getUrl(url), byteArrayOutputStream);
                downloadTask.run();
                return response
                        .cacheControl(CacheControl.maxAge(60, TimeUnit.DAYS))
                        .body(byteArrayOutputStream.toByteArray());
            }

        }
        return response.body(null);
    }


    /**
     * 匹配漫画操作（绑定
     */
    @PostMapping("bind")
    @ModifyData
    public Result<Void> match(@RequestBody @Validated MatchCartoonScrapOperateRequestVO matchCartoonScrapOperateRequestVO) {
        log.info(JsonUtils.toJson(matchCartoonScrapOperateRequestVO));

        switch (matchCartoonScrapOperateRequestVO.getType()) {
            case JMTT -> {
                CartoonScraperMeta movieScraperMeta = new CartoonScraperMeta(matchCartoonScrapOperateRequestVO.getType(), matchCartoonScrapOperateRequestVO.getId(), null, matchCartoonScrapOperateRequestVO.getMatchedId());
                jmttCartoonScraperService.scraper(movieScraperMeta, false);
            }
            case N_HENTAIL -> {
                CartoonScraperMeta movieScraperMeta = new CartoonScraperMeta(matchCartoonScrapOperateRequestVO.getType(), matchCartoonScrapOperateRequestVO.getId(), null, matchCartoonScrapOperateRequestVO.getMatchedId());
                nHentaiCartoonScraperService.scraper(movieScraperMeta, false);
            }
        }
        asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("cartoon", matchCartoonScrapOperateRequestVO.getId()));
        return success();
    }

    /**
     * 重新刮削数据
     */
    @PostMapping("reScraper/{id}")
    @ModifyData
    public Result<Void> match(@PathVariable Integer id) {

        Cartoon cartoon = cartoonService.getById(id);

        if (!Objects.equals(cartoon.getMatched(), 1)) {
            return success();
        }

        if (cartoon.getJmttId() != null) {
            CartoonScraperMeta movieScraperMeta = new CartoonScraperMeta(jmttCartoonScraperService.getScraperType(), cartoon.getId(), null, cartoon.getJmttId() + "");
            jmttCartoonScraperService.scraper(movieScraperMeta, false);
        } else if (cartoon.getNhentaiId() != null) {
            CartoonScraperMeta movieScraperMeta = new CartoonScraperMeta(jmttCartoonScraperService.getScraperType(), cartoon.getId(), null, cartoon.getNhentaiId() + "");

            nHentaiCartoonScraperService.scraper(movieScraperMeta, false);
        }
        asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("cartoon", cartoon.getId()));
        return success();
    }


    /**
     * 下载
     */
    @PostMapping("download")
    @ModifyData
    public Result<Void> download(@RequestBody @Validated CartoonOnlineDownloadOperateRequestVO cartoonOnlineDownloadOperateRequestVO) {
        log.info(JsonUtils.toJson(cartoonOnlineDownloadOperateRequestVO));
        CartoonScraperService cartoonScraperService;
        switch (cartoonOnlineDownloadOperateRequestVO.getType()) {
            case JMTT -> cartoonScraperService = jmttCartoonScraperService;
            case N_HENTAIL -> cartoonScraperService = nHentaiCartoonScraperService;
            default -> throw new RuntimeException("暂不支持");

        }

        asyncHandleService.runCartoonSingleQueueTask(o -> {
            CartoonScraperMeta movieScraperMeta = new CartoonScraperMeta(cartoonOnlineDownloadOperateRequestVO.getType(), null, cartoonOnlineDownloadOperateRequestVO.getLibraryId(), cartoonOnlineDownloadOperateRequestVO.getMatchedId());
            cartoonScraperService.scraper(movieScraperMeta, true);
        });

        return success();
    }

    @GetMapping("scraperList")
    public Result<List<CartoonScraperListResponseVO>> scraperList() {

        List<CartoonScraperListResponseVO> collect = Arrays.stream(CartoonScraperTypeEnum.values()).filter(v -> {
            if (!isShowNsfw()) {
                return !v.isNsfw();
            }
            return true;
        }).map(CartoonScraperListResponseVO::from).collect(Collectors.toList());

        return success(collect);
    }
}
