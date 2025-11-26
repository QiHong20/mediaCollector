package com.qihong.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.qihong.annotations.ModifyData;
import com.qihong.exception.ServiceException;
import com.qihong.model.entity.*;
import com.qihong.model.enums.EntitySimilarityTypeEnum;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.model.enums.UserEntityTypeEnum;
import com.qihong.model.enums.orderType.MovieOrderTypeEnum;
import com.qihong.model.enums.orderType.TvOrderTypeEnum;
import com.qihong.model.vo.*;
import com.qihong.service.*;
import com.qihong.utils.BeanUtils;
import com.qihong.utils.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StopWatch;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.Collections;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tv")
@Slf4j
public class TvController extends BaseController {

    @Autowired
    private ITvService tvService;
    @Autowired
    private AsyncHandleService asyncHandleService;


    @Autowired
    private IEntityCollectionService entityCollectionService;

    @Autowired
    private IMovieFileService tvFileService;

    @Autowired
    private IVideoInfoService videoInfoService;

    @Autowired
    private IAudioInfoService audioInfoService;

    @Autowired
    private ISubtitleInfoService subtitleInfoService;


    @Autowired
    private IUserEntityService userEntityService;

    @Autowired
    private IEntitySimilarityService entitySimilarityService;

    @Autowired
    private ITvStudioService tvStudioService;

    @Autowired
    private ITvProducerService tvProducerService;

    @Autowired
    private ITvActorService tvActorService;
    @Autowired
    private ITvGenreService tvGenreService;

    @Autowired
    private IEntityCollectionService collectionMovieService;


    @Autowired
    private ITvTagService tvTagService;

    @Autowired
    private ITvEpisodeService tvEpisodeService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private ITvSeasonService tvSeasonService;

    /**
     * 电视剧推荐页面数据
     */
    @PostMapping("recommend/{libraryId}")
    public Result<TvRecommendResponseVO> recommend(@PathVariable Integer libraryId) {
        TvRecommendResponseVO tvRecommendResponseVO = new TvRecommendResponseVO();

        Page<Tv> objectPage = new Page<>();
        objectPage.setCurrent(1);
        objectPage.setSize(20);
        List<Runnable> tasks = new ArrayList<>(Lists.newArrayList(
                () -> {
                    TvVO tvVO = new TvVO();
                    tvVO.setContinueMode(true);
                    tvVO.setIsSimpleData(true);
                    tvVO.setUserId(this.getUserId());
                    tvVO.setUserId(this.getUserId());
                    tvVO.setLibraryId(libraryId);
                    tvRecommendResponseVO.setContinueTvList(tvService.selectTvPage(objectPage, tvVO).getRecords().stream().map(TvListResponseVO::from).toList());
                },
                () -> {
                    TvVO tvVO = new TvVO();
                    tvVO.setUnViewedMode(true);
                    tvVO.setIsSimpleData(true);
                    tvVO.setUserId(this.getUserId());
                    tvVO.setUserId(this.getUserId());
                    tvVO.setLibraryId(libraryId);
                    tvRecommendResponseVO.setUnViewedTvList(tvService.selectTvPage(objectPage, tvVO).getRecords().stream().map(TvListResponseVO::from).toList());
                },
                () -> {
                    TvVO tvVO = new TvVO();
                    tvVO.setOrderType(TvOrderTypeEnum.CreateTime.type);
                    tvVO.setAsc(false);
                    tvVO.setIsSimpleData(true);
                    tvVO.setUserId(this.getUserId());
                    tvVO.setUserId(this.getUserId());
                    tvVO.setLibraryId(libraryId);
                    tvRecommendResponseVO.setLastAddTvList(tvService.selectTvPage(objectPage, tvVO).getRecords().stream().map(TvListResponseVO::from).toList());
                },
                () -> {
                    TvVO tvVO = new TvVO();
                    tvVO.setOrderType(TvOrderTypeEnum.LastViewTime.type);
                    tvVO.setAsc(false);
                    tvVO.setIsSimpleData(true);
                    tvVO.setUserId(this.getUserId());
                    tvVO.setUserId(this.getUserId());
                    tvVO.setLibraryId(libraryId);

                    tvRecommendResponseVO.setLastViewTvList(tvService.selectTvPage(objectPage, tvVO).getRecords().stream().map(TvListResponseVO::from).toList());
                }

        ));
        asyncHandleService.runSameWebTaskSync(tasks);
        return success(tvRecommendResponseVO);
    }

    /**
     * 电视剧列表
     */
    @PostMapping("list")
    public Result<PageResultVO<TvListResponseVO>> list(@RequestBody @Validated TvListRequestVO tvListRequestVO) {
        Page<Tv> page = new Page<>(tvListRequestVO.getPage(), tvListRequestVO.getPageSize());
        String value = tvListRequestVO.getKeyword();
        TvVO tvVO = BeanUtils.copy(tvListRequestVO, TvVO.class);
        tvVO.setKeyword(value);
        tvVO.setUserId(this.getUserId());
        tvVO.setIsSimpleData(true);
        if (tvListRequestVO.getCollectionId() != null) {
            List<EntityCollection> entityCollectionList = entityCollectionService.selectByCollectionId(tvListRequestVO.getCollectionId());
            tvVO.setTvIdList(entityCollectionList.stream().map(EntityCollection::getEntityId).collect(Collectors.toList()));
            if (org.apache.commons.collections4.CollectionUtils.isEmpty(tvVO.getTvIdList())) {
                return Result.success(new PageResultVO<>(new ArrayList<>()));
            }
        }
        page = tvService.selectTvPage(page, tvVO);


        return Result.success(new PageResultVO<>(page.getRecords().stream()
                .peek(v -> this.setExtendProperty(v, tvListRequestVO))
                .map(TvListResponseVO::from).collect(Collectors.toList()), page.getTotal()));
    }

    private void setExtendProperty(Tv tv, TvListRequestVO pageRequestVO) {
        TvOrderTypeEnum parse = TvOrderTypeEnum.parse(pageRequestVO.getOrderType());
        if (parse == null) {
            return;
        }
        tv.setExtendPropertyType(parse.type);
        switch (parse) {
            case CreateTime -> tv.setExtendProperty(DateUtils.formatSince(tv.getCreateTime()));
            case UpdateTime -> tv.setExtendProperty(DateUtils.formatSince(tv.getUpdateTime()));
            case DoubanRate -> tv.setExtendProperty(tv.getDoubanRate() != null ? tv.getDoubanRate() : null);
            case TmdbRate -> tv.setExtendProperty(tv.getTmdbRate() != null ? tv.getTmdbRate() : null);
            case UserAvgRate -> tv.setExtendProperty(tv.getUserAvgRate());
            case ImdbRate -> tv.setExtendProperty(tv.getImdbRate() != null ? tv.getImdbRate() : null);
            case Premiered -> {
                if (StringUtils.isNotEmpty(tv.getPremiered())) {
                    tv.setExtendProperty(tv.getPremiered());
                } else if (StringUtils.isNotEmpty(tv.getRelease())) {
                    tv.setExtendProperty(tv.getRelease());
                }
            }
            case LastViewTime -> {
                Date lastViewTime = tv.getLastViewTime();
                if (lastViewTime == null) {
                    tv.setExtendProperty("未播放");
                } else {
                    tv.setExtendProperty(DateUtils.formatSince(lastViewTime));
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
     * @param tvId 电视剧id
     */
    @RequestMapping("info/{tvId}")
    public Result<TvInfoResponseVO> info(@PathVariable Integer tvId, @RequestBody TvInfoRequestVO tvInfoRequestVO) {
        TvVO tvVO = new TvVO();
        tvVO.setId(tvId);
        tvVO.setUserId(this.getUserId());
        List<Tv> tvs = tvService.selectTvList(tvVO);
        if (CollectionUtils.isEmpty(tvs)) {
            return success(null);
        }
        Tv tv = tvs.get(0);
        List<Runnable> tasks = new ArrayList<>();

        if (tvInfoRequestVO.getNeedInfo()) {
            tasks.addAll(Lists.newArrayList(
                    () -> {
                        TvSeasonVO tvSeasonVO = new TvSeasonVO();
                        tvSeasonVO.setUserId(this.getUserId());
                        tvSeasonVO.setTvId(tvId);
                        tv.setSeasons(tvSeasonService.selectList(tvSeasonVO));
                    },
                    () -> tv.setProducer(tvProducerService.selectAllByTvId(tvId)),
                    () -> tv.setTags(tvTagService.selectAllByTvId(tvId)),
                    () -> tv.setStudio(tvStudioService.selectAllByTvId(tvId)),
                    () -> tv.setCollections(entityCollectionService.selectAllByLibraryIdAndEntityId(tv.getLibraryId(), tvId)),
                    () -> tv.setGenres(tvGenreService.selectAllByTvId(tvId)))

            );
        }


        if (tvInfoRequestVO.getNeedActor()) {
            tasks.addAll(Lists.newArrayList(() -> tv.setActorShowList(actorList(tv.getId()).getData())));
        }
        if (tvInfoRequestVO.getNeedRelation()) {
            tasks.addAll(Lists.newArrayList(
                    () -> tv.setRelationList(relationList(tv.getId()).getData()),
                    () -> tv.setSameNameList(sameNameList(tv.getId()).getData())));
        }


        asyncHandleService.runSameWebTaskSync(tasks);
        return success(TvInfoResponseVO.from(tv));
    }

    /**
     * 混合影片信息
     */
    @PostMapping("mixInfo")
    public Result<TvMixInfoResponseVO> info(@RequestBody TvMixInfoRequestVO tvMixInfoRequestVO) {
        List<Tv> collect = tvMixInfoRequestVO.getTvIdList().stream().map(tvService::getAllById).collect(Collectors.toList());
        return Result.success(TvMixInfoResponseVO.from(collect));
    }

    /**
     * 修改电视剧信息
     */
    @PostMapping("update")
    @ModifyData
    public Result<Void> update(@RequestBody TvUpdateRequestVO tvUpdateRequestVO) {
        tvService.edit(tvUpdateRequestVO);
        for (Integer id : tvUpdateRequestVO.getIdList()) {
            asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("tv", id), 1000);
        }
        return success();
    }


    /**
     * 获取出现次数多的文件夹
     */
    @GetMapping("getMoreFilePath/{libraryId}")
    public Result<List<String>> getMoreFilePath(@PathVariable Integer libraryId) {

        List<Tv> list = tvService.list(new QueryWrapper<Tv>()
                .select("new_parent_file_path")
                .eq("library_id", libraryId)
                .groupBy("new_parent_file_path")
                .orderByDesc("count(1)"));

        return success(list.stream().filter(Objects::nonNull).map(Tv::getNewParentFilePath).toList());
    }

    /**
     * 删除Tv信息
     */
    @PostMapping("delete/{id}")
    @ModifyData
    public Result<Void> delete(@PathVariable Integer id) {
        tvService.removeOne(id, true);
        //通知ui更新
        asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyDeleteEntity("tv", id), 1000);
        return success();
    }

    /**
     * 最近播放数据（用于直接跳转播放
     */
    @PostMapping("lastPlayInfo/tv/{tvId}")
    public Result<TvLastPlayInfoResponseVO> lastPlayInfo(@PathVariable Integer tvId) {
        Tv tv = tvService.getById(tvId);
        UserEntity userEntity = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(tv.getLibraryId(), UserEntityTypeEnum.TV, tvId, this.getUserId());
        TvLastPlayInfoResponseVO lastPlayInfoResponseVO = new TvLastPlayInfoResponseVO();
        //为空时从第一季的第一集开始播放
        if (StringUtils.isEmpty(userEntity.getLastViewPoint())) {

            TvSeason tvSeason = tvSeasonService.getByTvIdAndNumber(tvId, 1);
            List<TvEpisode> tvEpisodes = tvEpisodeService.selectBySeasonId(tvSeason.getId());
            if (CollectionUtils.isEmpty(tvEpisodes)) {
                throw new RuntimeException("未找到该的视频文件");
            }
            //返回第一个视频文件的id
            List<MovieFile> movieFileList = movieFileService.selectByTvEpisodeIdAndType(tvEpisodes.get(0).getId(), MovieFileTypeEnum.VIDEO);
            if (CollectionUtils.isEmpty(movieFileList)) {
                throw new RuntimeException("未找到该的视频文件");
            }
            MovieFile movieFile = movieFileList.get(0);
            lastPlayInfoResponseVO.setMovieFileId(movieFile.getId());

            VideoInfo videoInfo = videoInfoService.getByMovieFileId(movieFile.getId());
            TvEpisode tvEpisode = tvEpisodeService.getById(movieFile.getTvEpisodeId());
            lastPlayInfoResponseVO.setTitle(tvEpisode.getTitle());
            lastPlayInfoResponseVO.setWidth(movieFile.getWidth());
            lastPlayInfoResponseVO.setHeight(movieFile.getHeight());
            lastPlayInfoResponseVO.setDuration(videoInfo.getDurationInSeconds());
            lastPlayInfoResponseVO.setEpisodes(tvEpisodeService.selectBySeasonId(tvEpisode.getSeasonId()).stream().map(TvEpisodeSimpleInfoResponseVO::from).toList());

        } else {

            Integer seasonId = Integer.parseInt(userEntity.getLastViewPoint());

            lastPlayInfoResponseVO = this.getBySeasonId(seasonId);
            lastPlayInfoResponseVO.setEpisodes(tvEpisodeService.selectBySeasonId(seasonId).stream().map(TvEpisodeSimpleInfoResponseVO::from).toList());

        }
        return success(lastPlayInfoResponseVO);
    }

    /**
     * 最近播放数据（用于直接跳转播放
     */
    @PostMapping("lastPlayInfo/tvSeason/{tvSeasonId}")
    public Result<LastPlayInfoResponseVO> lastPlayInfoBySeasonId(@PathVariable Integer tvSeasonId) {
        LastPlayInfoResponseVO bySeasonId = this.getBySeasonId(tvSeasonId);
        return success(bySeasonId);
    }

    /**
     * 最近播放数据（用于直接跳转播放
     */
    @PostMapping("lastPlayInfo/tvEpisode/{tvEpisodeId}")
    public Result<LastPlayInfoResponseVO> lastPlayInfoByEpisodeId(@PathVariable Integer tvEpisodeId) {
        LastPlayInfoResponseVO bySeasonId = this.getByEpisodeId(tvEpisodeId);
        return success(bySeasonId);
    }


    private TvLastPlayInfoResponseVO getBySeasonId(Integer seasonId) {
        TvSeason tvSeason = tvSeasonService.getById(seasonId);
        UserEntity userEntity = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(tvSeason.getLibraryId(), UserEntityTypeEnum.TV_SEASON, seasonId, this.getUserId());
        TvLastPlayInfoResponseVO lastPlayInfoResponseVO = new TvLastPlayInfoResponseVO();
        //为空时从第一季的第一集开始播放
        if (StringUtils.isEmpty(userEntity.getLastViewPoint())) {
            List<TvEpisode> tvEpisodes = tvEpisodeService.selectBySeasonId(tvSeason.getId());
            if (CollectionUtils.isEmpty(tvEpisodes)) {
                throw new ServiceException("未找到该的视频文件");
            }
            //返回第一个视频文件的id
            List<MovieFile> movieFileList = movieFileService.selectByTvEpisodeIdAndType(tvEpisodes.get(0).getId(), MovieFileTypeEnum.VIDEO);
            if (CollectionUtils.isEmpty(movieFileList)) {
                throw new ServiceException("未找到该的视频文件");
            }
            MovieFile movieFile = movieFileList.get(0);
            lastPlayInfoResponseVO.setMovieFileId(movieFile.getId());
            VideoInfo videoInfo = videoInfoService.getByMovieFileId(movieFile.getId());
            lastPlayInfoResponseVO.setDuration(videoInfo.getDurationInSeconds());
            lastPlayInfoResponseVO.setWidth(movieFile.getWidth());
            lastPlayInfoResponseVO.setHeight(movieFile.getHeight());
            TvEpisode tvEpisode = tvEpisodeService.getById(movieFile.getTvEpisodeId());
            lastPlayInfoResponseVO.setTitle(tvEpisode.getTitle());

        } else {
            Integer episodeId = Integer.parseInt(userEntity.getLastViewPoint());
            lastPlayInfoResponseVO = this.getByEpisodeId(episodeId);

        }
        return lastPlayInfoResponseVO;
    }

    private TvLastPlayInfoResponseVO getByEpisodeId(Integer episodeId) {
        TvEpisode tvEpisode = tvEpisodeService.getById(episodeId);
        UserEntity userEntity = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(tvEpisode.getLibraryId(), UserEntityTypeEnum.TV_EPISODE, episodeId, this.getUserId());
        TvLastPlayInfoResponseVO lastPlayInfoResponseVO = new TvLastPlayInfoResponseVO();
        lastPlayInfoResponseVO.setTitle(tvEpisode.getTitle());
        //为空时从第一季的第一集开始播放
        if (StringUtils.isEmpty(userEntity.getLastViewPoint())) {
            TvEpisode tvEpisodes = tvEpisodeService.getById(tvEpisode.getId());
            if (tvEpisodes == null) {
                throw new RuntimeException("未找到该的视频文件");
            }
            //返回第一个视频文件的id
            List<MovieFile> movieFileList = movieFileService.selectByTvEpisodeIdAndType(tvEpisodes.getId(), MovieFileTypeEnum.VIDEO);
            if (CollectionUtils.isEmpty(movieFileList)) {
                throw new RuntimeException("未找到该的视频文件");
            }
            MovieFile movieFile = movieFileList.get(0);
            lastPlayInfoResponseVO.setMovieFileId(movieFile.getId());
            VideoInfo videoInfo = videoInfoService.getByMovieFileId(movieFile.getId());
            lastPlayInfoResponseVO.setDuration(videoInfo.getDurationInSeconds());
            lastPlayInfoResponseVO.setWidth(movieFile.getWidth());
            lastPlayInfoResponseVO.setHeight(movieFile.getHeight());

        } else {
            UserEntity userEntityMovieFile = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(tvEpisode.getLibraryId(), UserEntityTypeEnum.MOVIE_FILE, Integer.parseInt(userEntity.getLastViewPoint()), this.getUserId());
            lastPlayInfoResponseVO.setMovieFileId(userEntityMovieFile.getEntityId());
            MovieFile movieFile = movieFileService.getById(userEntityMovieFile.getEntityId());
            lastPlayInfoResponseVO.setTime(userEntityMovieFile.getLastViewPoint());
            VideoInfo videoInfo = videoInfoService.getByMovieFileId(userEntityMovieFile.getEntityId());
            lastPlayInfoResponseVO.setDuration(videoInfo.getDurationInSeconds());

            lastPlayInfoResponseVO.setWidth(movieFile.getWidth());
            lastPlayInfoResponseVO.setHeight(movieFile.getHeight());
        }
        lastPlayInfoResponseVO.setEpisodes(tvEpisodeService.selectBySeasonId(tvEpisode.getSeasonId()).stream().map(TvEpisodeSimpleInfoResponseVO::from).toList());

        return lastPlayInfoResponseVO;
    }

//    /**
//     * 更多主角相关影片
//     */
//    @PostMapping("list/moreSameActor/{tvId}")
//    public Result<MoreActorMovieList> moreActorTv(@PathVariable Integer tvId) {
//        MoreActorMovieList moreActorMovieList = new MoreActorMovieList();
//        Tv tv = tvService.getById(tvId);
//        MovieActor movieActor = tvActorService.getPrimaryActorByMovieId(tvId);
//
//        if (movieActor == null) {
//            return success(moreActorMovieList);
//        }
//        Page<Movie> page = new Page<>(1, 99999);
//        MovieVO movieVO = new MovieVO();
//        movieVO.setUserId(this.getUserId());
//        movieVO.setLibraryId(tv.getLibraryId());
//        movieVO.setNotId(tv.getId());
//        movieVO.setActorId(movieActor.getActorId());
//        page = tvService.selectMoviePage(page, movieVO);
//
//
//        moreActorMovieList.setActorId(movieActor.getActorId());
//        moreActorMovieList.setActorName(movieActor.getName());
//        moreActorMovieList.setMovieList(page.getRecords().stream().map(MovieListResponseVO::from).collect(Collectors.toList()));
//        return Result.success(moreActorMovieList);
//    }


    /**
     * 更多相关电视剧
     */
    @PostMapping("list/relation/{id}")
    public Result<List<TvListResponseVO>> relationList(@PathVariable Integer id) {
        Tv movie = tvService.getById(id);
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        List<Integer> similarityIdList = entitySimilarityService.selectByLibraryIdAndSimilarityTypeAndCompareACompareB(movie.getLibraryId(), EntitySimilarityTypeEnum.PROPERTY, movie.getId());
        stopWatch.stop();
        log.info("查询相似表花费：{}秒", stopWatch.getTotalTimeSeconds());
        if (CollectionUtils.isEmpty(similarityIdList)) {
            return success(new ArrayList<>());
        }
        TvVO tvVO = new TvVO();
        tvVO.setTvIdList(similarityIdList.stream().limit(30).toList());
        tvVO.setLibraryId(movie.getLibraryId());
        tvVO.setUserId(this.getUserId());
        tvVO.setIsSimpleData(true);
        List<Tv> movies = tvService.selectTvList(tvVO);
        movies.sort(Comparator.comparingInt(a -> similarityIdList.indexOf(a.getId())));
        return success(movies.stream().map(TvListResponseVO::from).collect(Collectors.toList()));
    }

    /**
     * 更多相关名称电视剧
     */
    @PostMapping("list/sameName/{id}")
    public Result<List<TvListResponseVO>> sameNameList(@PathVariable Integer id) {
        Tv tv = tvService.getById(id);
        List<Integer> similarityIdList = entitySimilarityService.selectByLibraryIdAndSimilarityTypeAndCompareACompareB(tv.getLibraryId(), EntitySimilarityTypeEnum.NAME, tv.getId());
        if (CollectionUtils.isEmpty(similarityIdList)) {
            return success(new ArrayList<>());
        }
        TvVO tvVO = new TvVO();
        tvVO.setTvIdList(similarityIdList.stream().limit(30).toList());
        tvVO.setLibraryId(tv.getLibraryId());
        tvVO.setUserId(this.getUserId());
        tvVO.setIsSimpleData(true);
        List<Tv> tvs = tvService.selectTvList(tvVO);
        tvs.sort(Comparator.comparingInt(a -> similarityIdList.indexOf(a.getId())));
        return success(tvs.stream().map(TvListResponseVO::from).collect(Collectors.toList()));
    }

    /**
     * 演员列表
     *
     * @param tvId 影片id
     */
    @PostMapping("actor/list/{tvId}")
    public Result<List<ActorListResponseVO>> actorList(@PathVariable Integer tvId) {
        List<TvActor> tvActors = tvActorService.selectAllByTvId(tvId);

        List<ActorListResponseVO> collect = Collections.synchronizedList(tvActors.stream().map(ActorListResponseVO::from)
                .collect(Collectors.toList()));
        asyncHandleService.runSameWebTaskSync(
                () -> tvProducerService.addRole(tvProducerService.selectAllByTvIdAndRole(tvId, "director"), "导演", collect),
                () -> tvProducerService.addRole(tvProducerService.selectAllByTvIdAndRole(tvId, "Comic Book"), "漫画原作", collect),
                () -> tvProducerService.addRole(tvProducerService.selectAllByTvIdAndRole(tvId, "Original Series Creator"), "小说原作", collect)
        );


        ActorListResponseVO.sort(collect);
        return Result.success(collect);
    }


}
