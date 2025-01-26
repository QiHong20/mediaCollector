package com.qihong.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.qihong.annotations.ModifyData;
import com.qihong.model.entity.Collections;
import com.qihong.model.entity.*;
import com.qihong.model.enums.EntitySimilarityTypeEnum;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.model.enums.ResolutionEnum;
import com.qihong.model.enums.UserEntityTypeEnum;
import com.qihong.model.enums.orderType.MovieOrderTypeEnum;
import com.qihong.model.vo.*;
import com.qihong.service.*;
import com.qihong.utils.BeanUtils;
import com.qihong.utils.DateUtils;
import com.qihong.utils.FileUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StopWatch;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@RestController
@RequestMapping("/movie")
@Slf4j
public class MovieController extends BaseController {

    @Autowired
    private IMovieService movieService;


    @Autowired
    private ICollectionsService collectionsService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private IUserEntityService userEntityService;

    @Autowired
    private IVideoInfoService videoInfoService;

    @Autowired
    private IMovieActorService movieActorService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private ISubtitleInfoService subtitleInfoService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private IEntitySimilarityService entitySimilarityService;

    @Autowired
    private IMovieStudioService movieStudioService;

    @Autowired
    private IMovieProducerService movieProducerService;
    @Autowired
    private IMovieGenreService movieGenreService;

    @Autowired
    private IEntityCollectionService entityCollectionService;


    @Autowired
    private IMovieTagService movieTagService;

    @Autowired
    private MoviePreviewController moviePreviewController;

    /**
     * 影片推荐页面数据
     */
    @PostMapping("recommend/{libraryId}")
    public Result<MovieRecommendResponseVO> recommend(@PathVariable Integer libraryId) {
        MovieRecommendResponseVO movieRecommendResponseVO = new MovieRecommendResponseVO();

        Page<Movie> moviePage = new Page<>();
        moviePage.setCurrent(1);
        moviePage.setSize(20);
        List<Runnable> tasks = new ArrayList<>(Lists.newArrayList(
                () -> {
                    MovieVO movieVO = new MovieVO();
                    movieVO.setUserId(this.getUserId());
                    movieVO.setContinueMode(true);
                    movieVO.setLibraryId(libraryId);
                    movieVO.setIsSimpleData(true);
                    movieRecommendResponseVO.setContinueMovieList(movieService.selectMoviePage(moviePage, movieVO).getRecords()
                            .stream()
                            .map(MovieListResponseVO::from)
                            .toList());
                },
                () -> {
                    MovieVO movieVO = new MovieVO();
                    movieVO.setUnViewedMode(true);
                    movieVO.setUserId(this.getUserId());

                    movieVO.setLibraryId(libraryId);
                    movieVO.setIsSimpleData(true);
                    movieRecommendResponseVO.setUnViewedMovieList(movieService.selectMoviePage(moviePage, movieVO).getRecords()
                            .stream()
                            .map(MovieListResponseVO::from)
                            .toList());
                },
                () -> {
                    MovieVO movieVO = new MovieVO();
                    movieVO.setOrderType(MovieOrderTypeEnum.CreateTime.type);
                    movieVO.setAsc(false);
                    movieVO.setUserId(this.getUserId());

                    movieVO.setLibraryId(libraryId);
                    movieVO.setIsSimpleData(true);
                    movieRecommendResponseVO.setLastAddMovieList(movieService.selectMoviePage(moviePage, movieVO).getRecords()
                            .stream()
                            .map(MovieListResponseVO::from)
                            .toList());
                },
                () -> {
                    MovieVO movieVO = new MovieVO();
                    movieVO.setOrderType(MovieOrderTypeEnum.LastViewTime.type);
                    movieVO.setAsc(false);
                    movieVO.setUserId(this.getUserId());
                    movieVO.setLibraryId(libraryId);
                    movieVO.setIsSimpleData(true);
                    Page<Movie> moviePage1 = movieService.selectMoviePage(moviePage, movieVO);
                    movieRecommendResponseVO.setLastViewMovieList(moviePage1.getRecords()
                            .stream()
                            .map(MovieListResponseVO::from)
                            .toList());
                }

        ));
        asyncHandleService.runSameWebTaskSync(tasks);
        return success(movieRecommendResponseVO);
    }

    /**
     * 影片列表
     */
    @PostMapping("list")
    public Result<PageResultVO<MovieListResponseVO>> list(@RequestBody @Validated MovieListRequestVO pageRequestVO) {
        Page<Movie> page = new Page<>(pageRequestVO.getPage(), pageRequestVO.getPageSize());
        String value = pageRequestVO.getKeyword();
        MovieVO movieVO = BeanUtils.copy(pageRequestVO, MovieVO.class);
        movieVO.setKeyword(value);
        movieVO.setUserId(this.getUserId());
        movieVO.setIsSimpleData(true);
        StopWatch stopWatch = new StopWatch();
        stopWatch.start("查询");

//        if (pageRequestVO.getCollectionId() == null
//                && StringUtils.equalsIgnoreCase(pageRequestVO.getOrderType(), "title")
//                && StringUtils.isEmpty(pageRequestVO.getTitle())) {
//            Library library = libraryService.getById(pageRequestVO.getLibraryId());
//            movieVO.setCollectionMode(library.getCollectionMode());
//        }
        if (pageRequestVO.getCollectionId() != null) {
            List<EntityCollection> entityCollectionList = entityCollectionService.selectByCollectionId(pageRequestVO.getCollectionId());
            movieVO.setMovieIdList(entityCollectionList.stream().map(EntityCollection::getEntityId).collect(Collectors.toList()));
            if (CollectionUtils.isEmpty(movieVO.getMovieIdList())) {
                return Result.success(new PageResultVO<>(new ArrayList<>()));
            }
        }

        page = movieService.selectMoviePage(page, movieVO);
        stopWatch.stop();
        log.info("{}", stopWatch.getTotalTimeSeconds());

        List<MovieListResponseVO> collect = page.getRecords().stream()
                .peek(v -> this.setExtendProperty(v, pageRequestVO))
                .map(MovieListResponseVO::from)
                .collect(Collectors.toList());
//        if (pageRequestVO.getCollectionId() == null
//                && StringUtils.equalsIgnoreCase(pageRequestVO.getOrderType(), "title")
//                && StringUtils.equalsIgnoreCase(pageRequestVO.getQueryProperty1(), "all")
//                && StringUtils.isEmpty(pageRequestVO.getTitle())) {
//            Library library = libraryService.getById(pageRequestVO.getLibraryId());
//            if (Objects.equals(library.getCollectionMode(), 2) || Objects.equals(library.getCollectionMode(), 3)) {
//                //查出所有的集合
//                List<Collections> collectionsList = collectionsService.selectByLibraryId(pageRequestVO.getLibraryId());
//                collect.addAll(collectionsList.stream().filter(v -> {
//                    if (StringUtils.isNotEmpty(pageRequestVO.getTitle())) {
//                        return v.getName().contains(pageRequestVO.getTitle());
//                    }
//                    return true;
//                }).map(MovieListResponseVO::from).toList());
//
//                if (pageRequestVO.getAsc()) {
//                    collect.sort((a, b) -> StringUtils.compare(a.getTitle(), b.getTitle()));
//                } else {
//                    collect.sort((a, b) -> StringUtils.compare(b.getTitle(), a.getTitle()));
//                }
//
//            }
//        }

        return Result.success(new PageResultVO<>(collect, page.getTotal()));
    }

    private void setExtendProperty(Movie movie, MovieListRequestVO pageRequestVO) {
        MovieOrderTypeEnum parse = MovieOrderTypeEnum.parse(pageRequestVO.getOrderType());
        if (parse == null) {
            return;
        }
        movie.setExtendPropertyType(parse.type);
        switch (parse) {
            case CreateTime -> movie.setExtendProperty(DateUtils.formatSince(movie.getCreateTime()));
            case UpdateTime -> movie.setExtendProperty(DateUtils.formatSince(movie.getUpdateTime()));
            case Premiered -> {
                if (StringUtils.isNotEmpty(movie.getPremiered())) {
                    movie.setExtendProperty(movie.getPremiered());
                } else if (StringUtils.isNotEmpty(movie.getRelease())) {
                    movie.setExtendProperty(movie.getRelease());
                }
            }
            case ViewedPercent -> {
                if (movie.getViewedPercent() != null && movie.getDuration() != null) {
                    movie.setExtendProperty("剩余" + DateUtils.convertToPrettyDuration((long) ((1 - movie.getViewedPercent()) * movie.getDuration())));
                }
            }
            case PlayAmount -> movie.setExtendProperty(movie.getPlayAmount() + "次");
            case Duration -> movie.setExtendProperty(DateUtils.convertToPrettyDuration(movie.getDuration()));
            case UserAvgRate -> movie.setExtendProperty(movie.getUserAvgRate());
            case DmmRate -> movie.setExtendProperty(movie.getDmmRate() != null ? movie.getDmmRate() : null);
            case Fc2Rate -> movie.setExtendProperty(movie.getFc2Rate() != null ? movie.getFc2Rate() : null);
            case DoubanRate -> movie.setExtendProperty(movie.getDoubanRate() != null ? movie.getDoubanRate() : null);
            case TmdbRate -> movie.setExtendProperty(movie.getTmdbRate() != null ? movie.getTmdbRate() : null);
            case ImdbRate -> movie.setExtendProperty(movie.getImdbRate() != null ? movie.getImdbRate() : null);
            case BitRate ->
                    movie.setExtendProperty(movie.getBitRate() != null ? FileUtils.toPrettyFileSize(movie.getBitRate().longValue() * 1024) : null);
            case MovieSize ->
                    movie.setExtendProperty(movie.getMovieSize() != null ? FileUtils.toPrettyFileSize(movie.getMovieSize()) : null);
            case FrameRate -> movie.setExtendProperty(movie.getFrameRate() != null ? movie.getFrameRate() : null);
            case Resolution ->
                    movie.setExtendProperty((movie.getWidth() != null && movie.getHeight() != null) ? ResolutionEnum.getResolutionPretty(movie.getWidth(), movie.getHeight()) : null);
            case LastViewTime -> {
                Date lastViewTime = movie.getLastViewTime();
                if (lastViewTime == null) {
                    movie.setExtendProperty("未播放");
                } else {
                    movie.setExtendProperty(DateUtils.formatSince(lastViewTime));
                }
            }
        }
    }

    @PostMapping("orderList")
    public Result<List<QueryOrderSelectVO>> list() {
        return success(Arrays.stream(MovieOrderTypeEnum.values()).map(QueryOrderSelectVO::from).toList());
    }

    /**
     * 影片信息
     *
     * @param movieId 影片id
     */
    @RequestMapping("info/{movieId}")
    public Result<MovieInfoResponseVO> info(@PathVariable Integer movieId, @RequestBody MovieInfoRequestVO movieInfoRequestVO) {
        MovieVO movieVO = new MovieVO();
        movieVO.setId(movieId);
        movieVO.setUserId(this.getUserId());
        List<Movie> movies = movieService.selectMovieList(movieVO);
        if (CollectionUtils.isEmpty(movies)) {
            return success(null);
        }
        Movie movie = movies.get(0);

        List<Runnable> tasks = new ArrayList<>();
        if (movieInfoRequestVO.getNeedInfo()) {
            tasks.addAll(Lists.newArrayList(
                    () -> movie.setMovieFiles(movieFileService.selectByMovieId(movieId)),
                    () -> movie.setProducer(movieProducerService.selectAllByMovieId(movieId)),
                    () -> movie.setTags(movieTagService.selectAllByMovieId(movieId)),
                    () -> movie.setStudio(movieStudioService.selectAllByMovieId(movieId)),
                    () -> movie.setGenres(movieGenreService.selectAllByMovieId(movieId)),
                    () -> movie.setCollections(entityCollectionService.selectAllByLibraryIdAndEntityId(movie.getLibraryId(), movieId)),
                    () -> movie.setSubtitleInfoList(subtitleInfoService.selectByMovieId(movieId))
            ));
        }

        if (movieInfoRequestVO.getNeedActor()) {
            tasks.addAll(Lists.newArrayList(
                    () -> movie.setActorShowList(actorList(movieId).getData())
            ));
        }

        if (movieInfoRequestVO.getNeedPreview()) {
            tasks.addAll(Lists.newArrayList(
                    () -> {
                        if (movieInfoRequestVO.getMovieFileId() != null) {
                            movie.setPreviewList(moviePreviewController.movieFilePreviewList(movieInfoRequestVO.getMovieFileId()).getData());
                        } else {
                            movie.setPreviewList(moviePreviewController.moviePreviewList(movieId).getData());
                        }
                    },
                    () -> {
                        movie.setInterviewList(moviePreviewController.movieInterviewList(movieId).getData());
                    },
                    () -> {
                        movie.setOtherList(moviePreviewController.movieOtherList(movieId).getData());
                    }
            ));
        }

        if (movieInfoRequestVO.getNeedRelation()) {
            tasks.addAll(Lists.newArrayList(
                    () -> movie.setMoreActorMovieList(moreActorMovie(movieId).getData()),
                    () -> movie.setRelationMovieList(relationList(movieId).getData()),
                    () -> movie.setSameNameMovieList(sameNameList(movieId).getData()),
                    () -> movie.setSameCollectionMovieList(sameCollectionList(movieId).getData())
            ));
        }
        asyncHandleService.runSameWebTaskSync(tasks);
        return success(MovieInfoResponseVO.from(movie));
    }

    /**
     * 获取混合影片信息
     */
    @PostMapping("mixInfo")
    public Result<MovieMixInfoResponseVO> mixInfo(@RequestBody MovieMixInfoRequestVO movieMixInfoRequestVO) {

        List<Integer> movieIdList = movieMixInfoRequestVO.getMovieIdList();
        int batchSize = movieIdList.size() / 5 + 1;

        List<Movie> collect = IntStream.range(0, movieIdList.size())
                .boxed()
                .collect(Collectors.groupingBy(index -> index / batchSize))
                .values()
                .parallelStream()
                .map(batch -> batch.stream().map(movieIdList::get)
                        .map(v -> movieService.getAllById(v, false))
                        .collect(Collectors.toList()))
                .flatMap(List::stream)
                .collect(Collectors.toList());

        return Result.success(MovieMixInfoResponseVO.from(collect));
    }

    /**
     * 修改影片信息
     */
    @PostMapping("update")
    @ModifyData
    public Result<Void> update(@RequestBody MovieUpdateRequestVO movieUpdateRequestVO) {
        movieService.edit(movieUpdateRequestVO);
        for (Integer id : movieUpdateRequestVO.getIdList()) {
            asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("movie", id), 1000);
        }
        return success();
    }

    /**
     * 最近播放数据（用于直接跳转播放
     */
    @PostMapping("lastPlayInfo/{movieId}")
    public Result<LastPlayInfoResponseVO> lastPlayInfo(@PathVariable Integer movieId) {
        Movie movie = movieService.getById(movieId);
        UserEntity userEntity = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(movie.getLibraryId(), UserEntityTypeEnum.MOVIE, movieId, this.getUserId());
        LastPlayInfoResponseVO lastPlayInfoResponseVO = new LastPlayInfoResponseVO();
        lastPlayInfoResponseVO.setTitle(movie.getTitle());
        if (StringUtils.isEmpty(userEntity.getLastViewPoint())) {
            //返回第一个视频文件的id
            List<MovieFile> movieFileList = movieFileService.selectByMovieIdAndType(movieId, MovieFileTypeEnum.VIDEO);
            if (CollectionUtils.isEmpty(movieFileList)) {
                throw new RuntimeException("未找到该影片的视频文件");
            }
            MovieFile movieFile = movieFileList.get(0);
            lastPlayInfoResponseVO.setMovieFileId(movieFile.getId());
            lastPlayInfoResponseVO.setTime("0");
            lastPlayInfoResponseVO.setWidth(movieFile.getWidth());
            lastPlayInfoResponseVO.setHeight(movieFile.getHeight());
            VideoInfo videoInfo = videoInfoService.getByMovieFileId(movieFile.getId());
            lastPlayInfoResponseVO.setDuration(videoInfo.getDurationInSeconds());

        } else {
            UserEntity userEntityMovieFile = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(movie.getLibraryId(), UserEntityTypeEnum.MOVIE_FILE, Integer.parseInt(userEntity.getLastViewPoint()), this.getUserId());
            lastPlayInfoResponseVO.setMovieFileId(userEntityMovieFile.getEntityId());
            lastPlayInfoResponseVO.setTime(userEntityMovieFile.getLastViewPoint());

            MovieFile movieFile = movieFileService.getById(userEntityMovieFile.getEntityId());

            lastPlayInfoResponseVO.setWidth(movieFile.getWidth());
            lastPlayInfoResponseVO.setHeight(movieFile.getHeight());
            VideoInfo videoInfo = videoInfoService.getByMovieFileId(movieFile.getId());
            lastPlayInfoResponseVO.setDuration(videoInfo.getDurationInSeconds());

        }
        return success(lastPlayInfoResponseVO);


    }


    /**
     * 获取出现次数多的文件夹
     */
    @GetMapping("getMoreFilePath/{libraryId}")
    public Result<List<String>> getMoreFilePath(@PathVariable Integer libraryId) {

        List<Movie> list = movieService.list(new QueryWrapper<Movie>()
                .select("new_parent_file_path")
                .eq("library_id", libraryId)
                .groupBy("new_parent_file_path")
                .orderByDesc("count(1)"));

        return success(list.stream().filter(Objects::nonNull).map(Movie::getNewParentFilePath).toList());
    }

    /**
     * 删除影片信息
     */
    @PostMapping("delete/{id}")
    @ModifyData
    public Result<Void> delete(@PathVariable Integer id) {
        movieService.removeOne(id);
        //通知ui更新
        asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyDeleteEntity("movie", id), 1000);
        return success();
    }


    /**
     * 更多主角相关影片
     */
    @PostMapping("list/moreSameActor/{movieId}")
    public Result<MoreActorMovieList> moreActorMovie(@PathVariable Integer movieId) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        MoreActorMovieList moreActorMovieList = new MoreActorMovieList();
        Movie movie = movieService.getOne(new QueryWrapper<Movie>().select("id", "library_id").eq("id", movieId));
        MovieActor movieActor = movieActorService.getPrimaryActorByMovieId(movieId);

        if (movieActor == null) {
            return success(moreActorMovieList);
        }
        Page<Movie> page = new Page<>(1, 99999);
        MovieVO movieVO = new MovieVO();
        movieVO.setUserId(this.getUserId());
        movieVO.setLibraryId(movie.getLibraryId());
        movieVO.setNotId(movieId);
        movieVO.setIsSimpleData(true);
        movieVO.setActorId(movieActor.getActorId());
        page = movieService.selectMoviePage(page, movieVO);


        moreActorMovieList.setActorId(movieActor.getActorId());
        moreActorMovieList.setActorName(movieActor.getName());
        moreActorMovieList.setMovieList(page.getRecords().stream().map(MovieListResponseVO::from).collect(Collectors.toList()));
        stopWatch.stop();
        log.info("moreActorMovie 花费{}s", stopWatch.getTotalTimeSeconds());
        return Result.success(moreActorMovieList);
    }


    /**
     * 更多相关影片
     */
    @PostMapping("list/relation/{id}")
    public Result<List<MovieListResponseVO>> relationList(@PathVariable Integer id) {
        Movie movie = movieService.getById(id);
        List<Integer> similarityIdList = entitySimilarityService.selectByLibraryIdAndSimilarityTypeAndCompareACompareB(movie.getLibraryId(), EntitySimilarityTypeEnum.PROPERTY, movie.getId());
        if (CollectionUtils.isEmpty(similarityIdList)) {
            return success(new ArrayList<>());
        }
        MovieVO movieVO = new MovieVO();
        movieVO.setMovieIdList(similarityIdList.stream().limit(300).toList());
        movieVO.setLibraryId(movie.getLibraryId());
        movieVO.setUserId(this.getUserId());
        movieVO.setIsSimpleData(true);
        List<Movie> movies = movieService.selectMovieList(movieVO);
        movies.sort(Comparator.comparingInt(a -> similarityIdList.indexOf(a.getId())));
        return success(movies.stream().map(MovieListResponseVO::from).collect(Collectors.toList()));
    }

    /**
     * 更多相关名称影片
     */
    @PostMapping("list/sameName/{id}")
    public Result<List<MovieListResponseVO>> sameNameList(@PathVariable Integer id) {
        Movie movie = movieService.getById(id);
        List<Integer> similarityIdList = entitySimilarityService.selectByLibraryIdAndSimilarityTypeAndCompareACompareB(movie.getLibraryId(), EntitySimilarityTypeEnum.NAME, movie.getId());
        if (CollectionUtils.isEmpty(similarityIdList)) {
            return success(new ArrayList<>());
        }
        MovieVO movieVO = new MovieVO();
        movieVO.setMovieIdList(similarityIdList.stream().limit(300).toList());
        movieVO.setLibraryId(movie.getLibraryId());
        movieVO.setUserId(this.getUserId());
        movieVO.setIsSimpleData(true);
        List<Movie> movies = movieService.selectMovieList(movieVO);
        movies.sort(Comparator.comparingInt(a -> similarityIdList.indexOf(a.getId())));
        return success(movies.stream().map(MovieListResponseVO::from).collect(Collectors.toList()));
    }

    /**
     * 更多相关合集影片
     */
    @PostMapping("list/sameCollection/{id}")
    public Result<List<RelationCollectionMovieListResponseVO>> sameCollectionList(@PathVariable Integer id) {
        Movie movie = movieService.getById(id);


        List<EntityCollection> entityCollections = entityCollectionService.selectByLibraryIdAndEntityId(movie.getLibraryId(), movie.getId());

        List<Collections> collect = entityCollections.stream().map(v -> collectionsService.getById(v.getCollectionId())).collect(Collectors.toList());
        List<RelationCollectionMovieListResponseVO> result = new ArrayList<>();

        for (Collections collections : collect) {
            List<Integer> movieIds = entityCollectionService.list(new QueryWrapper<EntityCollection>().eq("collection_id", collections.getId())).stream().map(EntityCollection::getEntityId).toList();
            MovieVO movieVO = new MovieVO();
            movieVO.setMovieIdList(movieIds.stream().limit(300).toList());
            movieVO.setLibraryId(movie.getLibraryId());
            movieVO.setUserId(this.getUserId());
            movieVO.setIsSimpleData(true);
            List<Movie> movies = movieService.selectMovieList(movieVO);
            RelationCollectionMovieListResponseVO data = new RelationCollectionMovieListResponseVO();
            data.setMovieList(movies.stream().map(MovieListResponseVO::from).toList());
            data.setName(collections.getName());
            result.add(data);
        }
        return success(result);
    }

    /**
     * 演员列表
     *
     * @param id 影片id
     */
    @PostMapping("actor/list/{id}")
    public Result<List<ActorListResponseVO>> actorList(@PathVariable Integer id) {
        List<MovieActor> movieActors = movieActorService.selectAllByMovieId(id);
        List<ActorListResponseVO> collect = movieActors.stream().map(ActorListResponseVO::from).collect(Collectors.toList());

        List<MovieProducer> movieProducers = movieProducerService.selectAllByMovieId(id);
        List<ActorListResponseVO> collect2 = movieProducers.stream().map(ActorListResponseVO::from).collect(Collectors.toList());
        collect.addAll(collect2);

//        asyncHandleService.runSameWebTaskSync(() -> movieProducerService.addRole(movieProducerService.selectAllByMovieIdAndRole(id, "director"), "导演", collect),
//                () -> movieProducerService.addRole(movieProducerService.selectAllByMovieIdAndRole(id, "Comic Book"), "漫画原作", collect),
//                () -> movieProducerService.addRole(movieProducerService.selectAllByMovieIdAndRole(id, "Original Series Creator"), "小说原作", collect)
//        );
        ActorListResponseVO.sort(collect);

        return Result.success(collect);
    }


    /**
     * 获取相同的影片
     */
    @PostMapping("repeat")
    public Result<List<GetRepeatMovieResponseVO>> repeatMovie(@RequestBody @Validated GetRepeatMovieRequestVO getRepeatMovieRequestVO) {
        switch (getRepeatMovieRequestVO.getQueryProperty1()) {
            case 1 -> {
                List<MovieFile> movieFileList = movieFileService.queryRepeatMovie(getRepeatMovieRequestVO.getLibraryId());

                if (CollectionUtils.isEmpty(movieFileList)) {
                    return success(new ArrayList<>());
                }


                List<Movie> movieList = movieService.list(new QueryWrapper<Movie>().in("id", movieFileList.stream().map(MovieFile::getMovieId).toList()));

                Map<Integer, List<Movie>> collect = movieList.stream().collect(Collectors.groupingBy(Movie::getId));
                List<GetRepeatMovieResponseVO> list = movieFileList.stream().map(MovieFile::getMd5).distinct().map(v -> {
                    GetRepeatMovieResponseVO dataVO = new GetRepeatMovieResponseVO();
                    dataVO.setMd5(v);
                    List<MovieFile> md5MovieFileList = movieFileList.stream().filter(vv -> StringUtils.equalsIgnoreCase(vv.getMd5(), v)).toList();
                    MovieFile movieFile = md5MovieFileList.get(0);
                    dataVO.setFileSize(movieFile.getFileSize());
                    dataVO.setMovieList(md5MovieFileList.stream()
                            .map(MovieFile::getMovieId)
                            .map(vvv -> {
                                List<Movie> movieList1 = collect.get(vvv);
                                if (CollectionUtils.isEmpty(movieList1)) {
                                    log.error("异常的影片文件movieId:{}", vvv);
                                    return null;
                                }

                                Movie movie = movieList1.get(0);
                                return MovieListResponseVO.from(movie);
                            })
                            .filter(Objects::nonNull)
                            .toList());

                    return dataVO;

                }).toList();
                return success(list);
            }
            case 2 -> {
                List<Movie> movieList = movieService.queryRepeatMovie(getRepeatMovieRequestVO.getLibraryId());

                if (CollectionUtils.isEmpty(movieList)) {
                    return success(new ArrayList<>());
                }
                Map<Integer, List<Movie>> collect = movieList.stream().collect(Collectors.groupingBy(Movie::getId));
                List<GetRepeatMovieResponseVO> list = movieList.stream().map(Movie::getMatchedId).distinct().map(v -> {
                    GetRepeatMovieResponseVO dataVO = new GetRepeatMovieResponseVO();
                    dataVO.setMatchedId(v);
                    List<Movie> matchIdMovieFileList = movieList.stream().filter(vv -> StringUtils.equalsIgnoreCase(vv.getMatchedId(), v)).toList();
                    Movie movie1 = matchIdMovieFileList.get(0);
                    dataVO.setTitle(movie1.getTitle());
                    dataVO.setMovieList(matchIdMovieFileList.stream()
                            .map(Movie::getId)
                            .map(vvv -> {
                                List<Movie> movieList1 = collect.get(vvv);
                                if (CollectionUtils.isEmpty(movieList1)) {
                                    log.error("异常的影片文件movieId:{}", vvv);
                                    return null;
                                }

                                Movie movie = movieList1.get(0);
                                return MovieListResponseVO.from(movie);
                            })
                            .filter(Objects::nonNull)
                            .toList());

                    return dataVO;

                }).toList();
                return success(list);
            }

            case 3 -> {
                List<Movie> movieList = movieService.queryRepeatNameMovie(getRepeatMovieRequestVO.getLibraryId());

                if (CollectionUtils.isEmpty(movieList)) {
                    return success(new ArrayList<>());
                }
                Map<Integer, List<Movie>> collect = movieList.stream().collect(Collectors.groupingBy(Movie::getId));
                List<GetRepeatMovieResponseVO> list = movieList.stream().map(Movie::getTitle).distinct().map(v -> {
                    GetRepeatMovieResponseVO dataVO = new GetRepeatMovieResponseVO();
                    List<Movie> matchIdMovieFileList = movieList
                            .stream().filter(vv -> StringUtils.equalsIgnoreCase(vv.getTitle(), v))
                            .toList();
                    Movie movie1 = matchIdMovieFileList.get(0);
                    dataVO.setTitle(movie1.getTitle());
                    dataVO.setMovieList(matchIdMovieFileList.stream()
                            .map(Movie::getId)
                            .map(vvv -> {
                                List<Movie> movieList1 = collect.get(vvv);
                                if (CollectionUtils.isEmpty(movieList1)) {
                                    log.error("异常的影片文件movieId:{}", vvv);
                                    return null;
                                }

                                Movie movie = movieList1.get(0);
                                return MovieListResponseVO.from(movie);
                            })
                            .filter(Objects::nonNull)
                            .toList());

                    return dataVO;

                }).toList();
                return success(list);
            }
            default -> {
                throw new RuntimeException("暂未实现");
            }
        }
    }

}
