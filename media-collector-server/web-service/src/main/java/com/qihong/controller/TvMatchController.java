package com.qihong.controller;

import com.qihong.annotations.ModifyData;
import com.qihong.model.entity.Tv;
import com.qihong.model.enums.TmdbImageSizeEnum;
import com.qihong.model.enums.TvScraperTypeEnum;
import com.qihong.model.vo.*;
import com.qihong.model.vo.search.base.BaseTvSearchVo;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.service.*;
import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tv/match")
@Slf4j
public class TvMatchController extends BaseController {
    @Autowired
    private TmdbTvScraperService tmdbTvScraperService;

    @Autowired
    private JavMooScraperService javMooScraperService;

    @Autowired
    private JavSoxScraperService javSoxScraperService;

    @Autowired
    private GetChuScraperService getChuScraperService;

    @Autowired
    private Fc2ContentsMarketScraperService fc2ContentsMarketScraperService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private ITvService tvService;


    /**
     * 搜索可匹配电影
     */
    @PostMapping("search")
    public Result<PageResultVO<TvMatchListResponseVO>> search(@RequestBody @Validated TvMatchListRequestVO tvMatchListRequestVO) {
        TvScraperTypeEnum scraperTypeEnum = tvMatchListRequestVO.getType();
        SearchPage<? extends BaseTvSearchVo> page;
        switch (scraperTypeEnum) {
            case TMDB ->
                    page = tmdbTvScraperService.search(tvMatchListRequestVO.getTitle(), tvMatchListRequestVO.getPage(), tvMatchListRequestVO.getDate());
            default -> throw new RuntimeException("未知的类型");

        }
        return success(new PageResultVO<>(page.getResults().stream().map(TvMatchListResponseVO::from).collect(Collectors.toList()), page.getTotalResults()));
    }

    @GetMapping("file/byte/{type}")
    public ResponseEntity<byte[]> bytePoster(@RequestParam String url, @PathVariable("type") Integer type) {
        ResponseEntity.BodyBuilder responseBuilder = ResponseEntity.ok().cacheControl(CacheControl.maxAge(60, TimeUnit.DAYS));
        ResponseEntity<byte[]> response;
        switch (TvScraperTypeEnum.parse(type)) {
            case TMDB ->
                    response = responseBuilder.body(tmdbTvScraperService.getPosterImgBytes(url, TmdbImageSizeEnum.w200));
            default -> throw new RuntimeException("未知的类型");

        }
        return response;
    }

    /**
     * 刷新绑定数据（重新获取）
     */
    @PostMapping("refreshBindData/{id}")
    @ModifyData
    public Result<Void> refreshBindData(@PathVariable Integer id) {
        asyncHandleService.runTvSingleQueueTask((o) -> {
            Tv tv = tvService.getById(id);
            switch (tv.getScraperTypeEnum()) {
                case TMDB -> {
                    TvScraperMeta tvScraperMeta = new TvScraperMeta(tv.getScraperTypeEnum(), id, tv.getTmdbId().toString());
                    tmdbTvScraperService.scraper(tvScraperMeta);
                }
                default -> throw new RuntimeException("暂不支持");
            }
        });
        return success();
    }

    /**
     * 匹配电影操作（绑定
     */
    @PostMapping("bind")
    @ModifyData
    public Result<Void> match(@RequestBody @Validated MatchTvBindOperateRequestVO matchTvBindOperateRequestVO) {
        log.info(JsonUtils.toJson(matchTvBindOperateRequestVO));
        asyncHandleService.runDataUpdateFfmpegTask((o) -> {
            switch (matchTvBindOperateRequestVO.getType()) {
                case TMDB -> {
                    TvScraperMeta tvScraperMeta = new TvScraperMeta(matchTvBindOperateRequestVO.getType(), matchTvBindOperateRequestVO.getId(), matchTvBindOperateRequestVO.getMatchId());
                    tmdbTvScraperService.scraper(tvScraperMeta);
                }
            }
            messageService.notifyRefreshInfo("tv", matchTvBindOperateRequestVO.getId());
        });
        return success();
    }

    @GetMapping("scraperList")
    public Result<List<ScraperListResponseVO>> scraperList() {

        List<ScraperListResponseVO> collect = Arrays.stream(TvScraperTypeEnum.values()).filter(v -> {
            if (!isShowNsfw()) {
                return !v.isNsfw();
            }
            return true;
        }).map(ScraperListResponseVO::from).collect(Collectors.toList());

        return success(collect);
    }
}
