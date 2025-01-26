package com.qihong.controller;

import com.qihong.annotations.ModifyData;
import com.qihong.model.entity.Movie;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.enums.TmdbImageSizeEnum;
import com.qihong.model.vo.*;
import com.qihong.model.vo.search.base.BaseMovieSearchVo;
import com.qihong.model.vo.search.javlibrary.XXXSearchVo;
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
@RequestMapping("/movie/match")
@Slf4j
public class MovieMatchController extends BaseController {
    @Autowired
    private TmdbMovieScraperService tmdbMovieScraperService;

    @Autowired
    private IMovieService movieService;

    @Autowired
    private JavMooScraperService javMooScraperService;

    @Autowired
    private JavSoxScraperService javSoxScraperService;

    @Autowired
    private GetChuScraperService getChuScraperService;

    @Autowired
    private Fc2ContentsMarketScraperService fc2ContentsMarketScraperService;


    @Autowired
    private DmmAllScraperService dmmAllScraperService;


    @Autowired
    private AsyncHandleService asyncHandleService;


    /**
     * 搜索可匹配电影
     */
    @PostMapping("search")
    public Result<PageResultVO<MovieMatchListResponseVO>> matchList(@RequestBody @Validated MovieMatchListRequestVO movieMatchListRequestVO) {
        MovieScraperTypeEnum scraperTypeEnum = movieMatchListRequestVO.getType();
        SearchPage<? extends BaseMovieSearchVo> page;
        switch (scraperTypeEnum) {
            case TMDB ->
                    page = tmdbMovieScraperService.search(movieMatchListRequestVO.getTitle(), movieMatchListRequestVO.getPage());
            case JAVMOO ->
                    page = javMooScraperService.search(movieMatchListRequestVO.getTitle(), movieMatchListRequestVO.getPage());
            case JAVSOX ->
                    page = javSoxScraperService.search(movieMatchListRequestVO.getTitle(), movieMatchListRequestVO.getPage());
            case Getchu ->
                    page = getChuScraperService.search(movieMatchListRequestVO.getTitle(), movieMatchListRequestVO.getPage());
            case DMM ->
                    page = dmmAllScraperService.search(movieMatchListRequestVO.getTitle(), movieMatchListRequestVO.getPage());
            case Fc2ContentsMarket ->
                    page = fc2ContentsMarketScraperService.search(movieMatchListRequestVO.getTitle(), movieMatchListRequestVO.getPage());
            default -> throw new RuntimeException("未知的类型");

        }
        return success(new PageResultVO<>(page.getResults().stream().map(MovieMatchListResponseVO::from).collect(Collectors.toList()), page.getTotalResults()));
    }




    /**
     * 匹配电影操作（绑定
     */
    @ModifyData
    @PostMapping("bind")
    public Result<Void> match(@RequestBody @Validated MatchMovieBindOperateRequestVO matchMovieBindOperateRequestVO) {
        log.info(JsonUtils.toJson(matchMovieBindOperateRequestVO));
        asyncHandleService.runDataUpdateFfmpegTask((o) -> {
            switch (matchMovieBindOperateRequestVO.getType()) {
                case TMDB -> {
                    MovieScraperMeta movieScraperMeta = new MovieScraperMeta(matchMovieBindOperateRequestVO.getType(), matchMovieBindOperateRequestVO.getId(), matchMovieBindOperateRequestVO.getMatchId());
                    tmdbMovieScraperService.scraper(movieScraperMeta);
                }
                case JAVMOO -> {
                    XXXSearchVo attach = JsonUtils.parse(matchMovieBindOperateRequestVO.getAttach(), XXXSearchVo.class);
                    MovieScraperMeta movieScraperMeta = new MovieScraperMeta(matchMovieBindOperateRequestVO.getType(), matchMovieBindOperateRequestVO.getId(), matchMovieBindOperateRequestVO.getMatchId(), attach);
                    javMooScraperService.scraper(movieScraperMeta);
                }
                case Fc2ContentsMarket -> {
                    MovieScraperMeta movieScraperMeta = new MovieScraperMeta(matchMovieBindOperateRequestVO.getType(), matchMovieBindOperateRequestVO.getId(), matchMovieBindOperateRequestVO.getMatchId());
                    fc2ContentsMarketScraperService.scraper(movieScraperMeta);
                }
                case JAVSOX -> {
                    XXXSearchVo attach = JsonUtils.parse(matchMovieBindOperateRequestVO.getAttach(), XXXSearchVo.class);
                    MovieScraperMeta movieScraperMeta = new MovieScraperMeta(matchMovieBindOperateRequestVO.getType(), matchMovieBindOperateRequestVO.getId(), matchMovieBindOperateRequestVO.getMatchId(), attach);
                    javSoxScraperService.scraper(movieScraperMeta);
                }
                case Getchu -> {
                    MovieScraperMeta movieScraperMeta = new MovieScraperMeta(matchMovieBindOperateRequestVO.getType(), matchMovieBindOperateRequestVO.getId(), matchMovieBindOperateRequestVO.getMatchId());
                    getChuScraperService.scraper(movieScraperMeta);
                }
                case DMM_DVD, DMM_ANIMATE, DMM_DOUJIN, DMM_RENTAL, DMM, DMM_DIGITAL_ANIMATE, DMM_MONO_DOUJIN,
                     DMM_DIGITAL_VIDEO, DMM_MonthlyAnimech -> {
                    MovieScraperMeta movieScraperMeta = new MovieScraperMeta(dmmAllScraperService.getScraperType(), matchMovieBindOperateRequestVO.getId(), matchMovieBindOperateRequestVO.getMatchId(), matchMovieBindOperateRequestVO.getAttach());
                    dmmAllScraperService.scraper(movieScraperMeta);


                }
            }
        });
        return success();
    }


    /**
     * 刷新绑定数据（重新获取）
     */
    @ModifyData
    @PostMapping("refreshBindData/{id}")
    public Result<Void> refreshBindData(@PathVariable Integer id) {
        asyncHandleService.runMovieSingleQueueTask(o -> {
            Movie movie = movieService.getById(id);
            switch (movie.getScraperTypeEnum()) {
                case TMDB -> {
                    MovieScraperMeta movieScraperMeta = new MovieScraperMeta(movie.getScraperTypeEnum(), id, movie.getTmdbId().toString());
                    tmdbMovieScraperService.scraper(movieScraperMeta);
                }
                case DMM_DVD, DMM_ANIMATE, DMM_DOUJIN, DMM_RENTAL, DMM, DMM_DIGITAL_ANIMATE, DMM_MONO_DOUJIN,
                     DMM_DIGITAL_VIDEO, DMM_MonthlyAnimech -> {
                    MovieScraperMeta movieScraperMeta = new MovieScraperMeta(movie.getScraperTypeEnum(), id, movie.getDmmId().toString());
                    dmmAllScraperService.scraper(movieScraperMeta);
                }
                default -> throw new RuntimeException("暂不支持");
            }
        });

        return success();
    }

    /**
     * 刮削源列表
     */
    @GetMapping("scraperList")
    public Result<List<ScraperListResponseVO>> scraperList() {

        List<ScraperListResponseVO> collect = Arrays.stream(MovieScraperTypeEnum.values())
                .filter(v -> {
            if (!v.canScraper()) {
                return false;
            }

            if (!isShowNsfw()) {
                return !v.isNsfw();
            }
            return true;
        }).map(ScraperListResponseVO::from).collect(Collectors.toList());

        return success(collect);
    }

    @GetMapping("file/byte/{type}")
    public ResponseEntity<byte[]> bytePoster(@RequestParam String url, @PathVariable("type") Integer type) {
        ResponseEntity.BodyBuilder responseBuilder = ResponseEntity.ok().cacheControl(CacheControl.maxAge(60, TimeUnit.DAYS));
        ResponseEntity<byte[]> response;
        switch (MovieScraperTypeEnum.parse(type)) {
            case TMDB ->
                    response = responseBuilder.body(tmdbMovieScraperService.getPosterImgBytes(url, TmdbImageSizeEnum.w200));
            case JAVMOO -> response = responseBuilder.body(javMooScraperService.getPosterImgBytes(url));
            case Fc2ContentsMarket ->
                    response = responseBuilder.body(fc2ContentsMarketScraperService.getPosterImgBytes(url));
            case Getchu -> response = responseBuilder.body(getChuScraperService.getPosterImgBytes(url));
            case DMM -> response = responseBuilder.body(dmmAllScraperService.getPosterImgBytes(url));
            default -> throw new RuntimeException("未知的类型");

        }
        return response;
    }

}
