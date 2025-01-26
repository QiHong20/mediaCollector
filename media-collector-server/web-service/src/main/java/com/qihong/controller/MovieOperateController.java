package com.qihong.controller;

import com.qihong.annotations.ModifyData;
import com.qihong.common.task.executor.BaseTask;
import com.qihong.model.entity.Library;
import com.qihong.model.entity.Movie;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.*;
import com.qihong.model.vo.search.base.BaseMovieSearchVo;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.service.*;
import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/movie/operate")
@Slf4j
public class MovieOperateController extends BaseController {

    @Autowired
    private IMovieService movieService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private GetChuScraperService getChuScraperService;

    @Autowired
    private DmmAllScraperService dmmAllScraperService;

    @Autowired
    private IEntityCollectionService entityCollectionService;

    @Autowired
    private ICollectionsService collectionsService;


    /**
     * 整理文件
     */
    @PostMapping("organize/{id}")
    @ModifyData
    public Result<Void> organizeFile(@PathVariable("id") Integer movieId) {
        movieService.fileOrganize(movieId);
        return success();
    }


    /**
     * 添加metadata信息至影片文件
     */
    @ModifyData
    @PostMapping("convertVideoAddMetadata/{movieId}")
    public Result<Void> moreActorMovie(@PathVariable Integer movieId) {
        List<MovieFile> movieFileList = movieFileService.selectByMovieIdAndType(movieId, MovieFileTypeEnum.VIDEO);
        asyncHandleService.convertVideoAddMetadata(movieFileList.get(0).getId());
        return Result.success();
    }


    /**
     * 重新生成nfo
     */
    @ModifyData
    @PostMapping("reGenerateNfo/{movieId}")
    public Result<Void> reGenerateNfo(@PathVariable Integer movieId) {

        asyncHandleService.runMovieSingleQueueTask(o -> movieService.reGenerateNfoFile(movieId));

        return Result.success();
    }


    /**
     * 修改所属库
     */
    @ModifyData
    @PostMapping("changeLibrary")
    public Result<Void> changeLibrary(@RequestBody @Validated MovieChangLibraryVO movieChangLibraryVO) {
        asyncHandleService.runMovieSingleQueueTask(o -> movieService.changeLibrary(movieChangLibraryVO));

        return Result.success();
    }


    /**
     * 设置封面
     */
    @ModifyData
    @PostMapping("configPoster")
    public Result<Void> configPoster(@RequestBody @Validated MovieConfigPosterRequestVO movieChangLibraryVO) {
        asyncHandleService.runMovieSingleQueueTask(o -> movieService.configPoster(movieChangLibraryVO));

        return Result.success();
    }

    /**
     * 刷新影片元数据
     *
     * @param movieId 电影id
     */
    @ModifyData
    @PostMapping("updateVAS/{movieId}")
    public Result<Void> updateVAS(@PathVariable Integer movieId) {
        List<MovieFile> movieFileList = movieFileService.selectByMovieIdAndType(movieId, MovieFileTypeEnum.VIDEO, MovieFileTypeEnum.VIDEO_OTHER, MovieFileTypeEnum.VIDEO_INTERVIEW);
        movieFileList.stream().map(MovieFile::getId).forEach(movieFileService::updateFileInfo);

        movieService.refreshPoster(movieId);
        movieService.refreshBackground(movieId);
        asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("movie", movieId), 2000);
        return success();
    }

    /**
     * 重新获取影片评分
     *
     * @param movieId 电影id
     */
    @ModifyData
    @PostMapping("refreshRate/{movieId}")
    public Result<Void> refreshRate(@PathVariable Integer movieId) {
        asyncHandleService.runMovieSingleQueueTask(o -> {
            movieService.refreshRate(movieId);
            messageService.notifyRefreshInfo("movie", movieId);
        });

        return success();
    }

    /**
     * 影片文件排序
     */
    @ModifyData
    @PostMapping("video/sort")
    public Result<Void> episodeSort(@RequestBody @Validated List<MovieFileSortRequestVO> movieFileSortRequestList) {
        movieService.sortVideo(movieFileSortRequestList);
        return success();

    }

    /**
     * 上传百度云
     */
    @ModifyData
    @PostMapping("uploadBd/{movieId}")
    public Result<Void> uploadBd(@PathVariable Integer movieId) {
        List<MovieFile> movieFiles = movieFileService.selectByMovieId(movieId);
        movieFiles.forEach(movieFile -> {
            BaseTask.ProgressHandler defaultProgressHandler = new BaseTask.ProgressHandler();
            BaseTask.ProgressHandler finalBaseTaskProgressHandler = defaultProgressHandler;

            asyncHandleService.runBaiduUploadBigTask(o -> movieFileService.uploadBd(movieFile.getId(), finalBaseTaskProgressHandler),
                    movieFile.getFileName(),
                    defaultProgressHandler
            );

            defaultProgressHandler = new BaseTask.ProgressHandler();
            BaseTask.ProgressHandler finalBaseTaskProgressHandler1 = defaultProgressHandler;
            asyncHandleService.runBaiduUploadSmallFileTask(o -> movieFileService.generateAndUploadPreviewSetZip(movieFile.getId(), finalBaseTaskProgressHandler1),
                    movieFile.getFileName() + "(预览图)",
                    defaultProgressHandler);
            defaultProgressHandler = new BaseTask.ProgressHandler();
            BaseTask.ProgressHandler finalBaseTaskProgressHandler2 = defaultProgressHandler;
            asyncHandleService.runBaiduUploadSmallFileTask(o -> movieFileService.generateAndUploadPreviewVideoSetZip(movieFile.getId(), finalBaseTaskProgressHandler2),
                    movieFile.getFileName() + "(预览视频)",
                    defaultProgressHandler);
        });
        return success();
    }

    /**
     * 合并
     */
    @ModifyData
    @PostMapping("merge")
    public Result<Void> merge(@RequestBody @Validated MovieMergeRequestVO movieMergeRequestVO) {
        movieService.merge(movieMergeRequestVO);
        asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("movie", movieMergeRequestVO.getMovieList().toArray(new Integer[0])), 1000);
        return success();
    }

    /**
     * 分离
     */
    @ModifyData
    @PostMapping("detach/{id}")
    public Result<Void> detach(@PathVariable Integer id) {
        movieService.detach(id);
        asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("movie", id), 1000);
        return success();
    }

    /**
     * 检测并下载
     */
    @ModifyData
    @PostMapping("checkAndRecoveryData/{id}")
    public Result<Void> checkAndRecoveryData(@PathVariable Integer id) {
        asyncHandleService.runMovieSingleQueueTask((o) -> movieService.checkAndRecoveryData(id));
        return success();
    }

    /**
     * 生成
     */
    @ModifyData
    @PostMapping("generateVideoPreview/{id}")
    public Result<Void> generateVideoPreview(@PathVariable Integer id) {
        List<MovieFile> movieFileList = movieFileService.selectByMovieIdAndType(id, MovieFileTypeEnum.VIDEO, MovieFileTypeEnum.VIDEO_OTHER, MovieFileTypeEnum.VIDEO_INTERVIEW);

        for (MovieFile movieFile : movieFileList) {
            BaseTask.ProgressHandler defaultProgressHandler = new BaseTask.ProgressHandler();

            BaseTask.ProgressHandler finalBaseTaskProgressHandler1 = defaultProgressHandler;
            asyncHandleService.runBaiduUploadSmallFileTask(o -> movieFileService.generateAndUploadPreviewSetZip(movieFile.getId(), finalBaseTaskProgressHandler1),
                    "上传预览图集合：" + movieFile.getFileName(), defaultProgressHandler);
            defaultProgressHandler = new BaseTask.ProgressHandler();
            BaseTask.ProgressHandler finalBaseTaskProgressHandler = defaultProgressHandler;
            asyncHandleService.runBaiduUploadSmallFileTask(o -> movieFileService.generateAndUploadPreviewVideoSetZip(movieFile.getId(), finalBaseTaskProgressHandler),
                    movieFile.getFileName() + "(预览视频)", defaultProgressHandler);
        }
        return success();
    }

    /**
     *
     */
    @ModifyData
    @PostMapping("autoMatch2Dmm/{movieId}")
    public Result<Void> autoMatch2DmmDvd(@PathVariable Integer movieId) {
        Integer userId = this.getUserId();

        asyncHandleService.runMovieSingleQueueTask(o -> {
            Movie movie = movieService.getById(movieId);
            boolean isDvd = false;

            if (movie.getDmmId() != null) {
                return;
            }
            if (StringUtils.isEmpty(movie.getMatchedId())) {
                return;
            }
            if (Objects.equals(movie.getGechuId(), 0)) {
                return;
            }

            String searchTitle;
            if (movie.getGechuId() != null) {
                searchTitle = movie.getVideoId();
            } else {
                isDvd = true;
                if (StringUtils.containsIgnoreCase(movie.getTitle(), "FC2")) {
                    return;
                }
                Pattern compile = Pattern.compile(".*?(\\w+\\-\\d+).+?");

                Matcher matcher = compile.matcher(movie.getTitle());
                if (!matcher.find()) {
                    return;
                }
                searchTitle = matcher.group(1);
            }
            SearchPage<? extends BaseMovieSearchVo> search = dmmAllScraperService.search(searchTitle, 1);
            if (!(search.getResults().size() > 0)) {
                return;

            }
            List<? extends BaseMovieSearchVo> list;
            if (isDvd) {
                String tt = searchTitle.replaceAll("-", "");
                list = search.getResults()
                        .stream()
                        .filter(v -> !StringUtils.contains(v.getTitle(), "bod"))
                        .filter(v -> !StringUtils.contains(v.getTitle(), "dod"))
                        .filter(v -> StringUtils.containsIgnoreCase(v.getTitle(), tt))
                        .collect(Collectors.toList());
            } else {
                list = search.getResults()
                        .stream()
                        .filter(v -> dmmAllScraperService.isSupport(v.getUrl()))
                        .filter(v -> !StringUtils.contains(v.getTitle(), "FANZA限定"))
                        .filter(v -> !StringUtils.contains(v.getTitle(), "FANZA限定"))
                        .filter(v -> StringUtils.containsIgnoreCase(v.getSearchId(), movie.getVideoId().replaceAll("-", "")))
                        .collect(Collectors.toList());
            }

            if (CollectionUtils.size(list) == 1 && isDvd) {
                BaseMovieSearchVo baseMovieSearchVo = search.getResults().get(0);
                MovieScraperMeta movieScraperMeta = new MovieScraperMeta(baseMovieSearchVo.getType(), movieId, baseMovieSearchVo.getSearchId());
                dmmAllScraperService.scraper(movieScraperMeta);
                messageService.notifyRefreshInfo("movie", movieId);
            } else if (CollectionUtils.size(list) == 1 && !isDvd && !StringUtils.isEmpty(movie.getVideoId())) {
                BaseMovieSearchVo baseMovieSearchVo = search.getResults().get(0);
                MovieScraperMeta movieScraperMeta = new MovieScraperMeta(baseMovieSearchVo.getType(), movieId, baseMovieSearchVo.getSearchId(), JsonUtils.toJson(baseMovieSearchVo));
                dmmAllScraperService.scraper(movieScraperMeta);
                messageService.notifyRefreshInfo("movie", movieId);
            } else if (CollectionUtils.size(list) >= 1) {

                Library library = libraryService.getById(movie.getLibraryId());
                // 通知前端处理
                messageService.notifyMovieMatchSelect(userId, Objects.equals(library.getNsfw(), 1), movieId, movie.getTitle(), isDvd ? MovieScraperTypeEnum.DMM_DVD : MovieScraperTypeEnum.DMM, list
                        .stream()
                        .map(MovieMatchListResponseVO::from).collect(Collectors.toList()));
            } else if (CollectionUtils.size(search.getResults()) >= 1) {
                Library library = libraryService.getById(movie.getLibraryId());
                messageService.notifyMovieMatchSelect(userId, Objects.equals(library.getNsfw(), 1), movieId, movie.getTitle(), isDvd ? MovieScraperTypeEnum.DMM_DVD : MovieScraperTypeEnum.DMM, search.getResults()
                        .stream()
                        .map(MovieMatchListResponseVO::from).collect(Collectors.toList()));
            }
        });
        return Result.success();
    }


    /**
     *
     */
    @ModifyData
    @PostMapping("autoMatchByDmm/{movieId}")
    public Result<Void> autoMatchByDmm(@PathVariable Integer movieId) {
        Integer userId = this.getUserId();
        asyncHandleService.runMovieSingleQueueTask(o -> {
            Movie movie = movieService.getById(movieId);
            if (Objects.equals(movie.getMatched(), 1)) {
                return;
            }
            String title = movie.getTitle();
            title = title.replaceAll("\\(.+?\\)", "");
            title = title.replaceAll("（.+?）", "");
            title = title.replaceAll("\\.chs", "");
            title = title.replaceAll("\\[.+?\\]", "");
            title = title.replaceAll("(.+)催眠.*", "$1 ");
            title = title.replaceAll("催眠(.*)", " $1");
            title = title.replaceAll("奴隷.*", " ");
            title = title.replaceAll("SLAVE.*", " ");
            title = title.replaceAll("＃\\d", "");
            SearchPage<? extends BaseMovieSearchVo> search = dmmAllScraperService.search(title, 1);
            Library library = libraryService.getById(movie.getLibraryId());

            if (!search.getResults().isEmpty()) {
                // 通知前端处理
                messageService.notifyMovieMatchSelect(userId,
                        Objects.equals(library.getNsfw(), 1),
                        movieId,
                        movie.getTitle(),
                        MovieScraperTypeEnum.DMM,
                        search.getResults().stream().map(MovieMatchListResponseVO::from).collect(Collectors.toList()));


            } else {
                log.info("{} 未找到匹配", movie.getTitle());
            }
        });
        return Result.success();
    }

    /**
     * 添加metadata信息至影片文件
     */
    @ModifyData
    @PostMapping("autoMatchByGetchu/{movieId}")
    public Result<Void> autoMatchByGetchu(@PathVariable Integer movieId) {

        Integer userId = this.getUserId();
        asyncHandleService.runMovieSingleQueueTask(o -> {
            Movie movie = movieService.getById(movieId);
            if (Objects.equals(movie.getMatched(), 1)) {
                return;
            }
            String title = movie.getTitle();
            title = title.replaceAll("\\(.+?\\)", "");
            title = title.replaceAll("（.+?）", "");
            title = title.replaceAll("\\.chs", "");
            title = title.replaceAll("\\[.+?\\]", "");
            title = title.replaceAll("(.+)催眠.*", "$1○○");
            title = title.replaceAll("催眠(.*)", "○○$1");
            title = title.replaceAll("奴隷.*", "○○");
            title = title.replaceAll("SLAVE.*", "○○○○○");
            title = title.replaceAll("＃\\d", "");
            SearchPage<? extends BaseMovieSearchVo> search = getChuScraperService.search(title, 1);
            Library library = libraryService.getById(movie.getLibraryId());
            if (search.getResults().size() > 0) {
                // 通知前端处理
                messageService.notifyMovieMatchSelect(userId, Objects.equals(library.getNsfw(), 1), movieId, movie.getTitle(), MovieScraperTypeEnum.Getchu, search.getResults().stream().map(MovieMatchListResponseVO::from).collect(Collectors.toList()));
            }
        });
        return Result.success();
    }


}
