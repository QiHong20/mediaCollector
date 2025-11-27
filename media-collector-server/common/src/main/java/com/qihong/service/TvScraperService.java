package com.qihong.service;

import com.qihong.common.task.executor.DataUpdateTaskManager;
import com.qihong.common.task.executor.DownloadTaskManager;
import com.qihong.model.entity.*;
import com.qihong.model.enums.MovieFileSourceEnum;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.model.enums.TvScraperTypeEnum;
import com.qihong.model.vo.BaseTvEpisodeDetailVo;
import com.qihong.model.vo.BaseTvSeasonDetailVo;
import com.qihong.model.vo.TvScraperMeta;
import com.qihong.model.vo.search.base.BaseTvSearchVo;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.service.impl.MovieFileCreatorService;
import com.qihong.utils.FileUtils;
import com.qihong.utils.HttpClientUtil;
import com.qihong.utils.SimilarityUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;
import java.util.Objects;

@Slf4j
public abstract class TvScraperService {

    @Autowired
    protected ITvService tvService;

    @Autowired
    protected MessageService messageService;

    @Autowired
    protected ITvActorService tvActorService;

    @Autowired
    protected ITvProducerService tvProducerService;

    @Autowired
    protected ITvStudioService tvStudioService;

    @Autowired
    protected ITvTagService tvTagService;

    @Autowired
    protected ITvGenreService tvGenreService;

    @Autowired
    private ITvEpisodeService tvEpisodeService;

    @Autowired
    private ITvSeasonService tvSeasonService;

    @Autowired
    private MovieFileCreatorService movieFileCreatorService;

//    @Autowired
//    protected ITvActorService tvActorService;
//
//    @Autowired
//    protected ITvProducerService tvProducerService;

    @Autowired
    protected ICollectionsService collectionService;

    @Autowired
    protected IActorService actorService;

    @Autowired
    protected ITagService tagService;

    @Autowired
    protected IVideoInfoService videoInfoService;

    @Autowired
    protected IAudioInfoService audioInfoService;

    @Autowired
    protected ISubtitleInfoService subtitleInfoService;

    @Autowired
    protected IMovieFileService movieFileService;

//    @Autowired
//    protected ITvTagService tvTagService;
//
//    @Autowired
//    protected ITvStudioService tvStudioService;
//
//    @Autowired
//    protected ITvGenreService tvGenreService;

    @Autowired
    protected IGenreService genreService;

    @Autowired
    protected IStudioService studioService;

    @Autowired
    protected IConfigService configService;

//    @Autowired
//    protected ITvCollectionService collectionTvService;

    @Autowired
    protected DataUpdateTaskManager dataUpdateTaskManager;

    @Autowired
    protected DownloadTaskManager downloadTaskManager;


    public abstract SearchPage<? extends BaseTvSearchVo> searchHandle(String keyword, Integer page, String date);

    public byte[] getPosterImgBytes(String url) {
        return HttpClientUtil.getBytes(url);
    }


    @Data
    public static class ScraperStatus {
        private Boolean isStarted = false;

    }


    public final SearchPage<? extends BaseTvSearchVo> search(String keyword, Integer page, String date) {
        SearchPage<? extends BaseTvSearchVo> searchPage = searchHandle(keyword, page, date);
        searchPage.getResults().sort((a, b) -> {
            double similarityA = SimilarityUtils.similarity(keyword, a.getTitle());
            double similarityB = SimilarityUtils.similarity(keyword, b.getTitle());
            if (Objects.equals(similarityA, similarityB)) {
                return 0;
            }
            return similarityA < similarityB ? 1 : -1;
        });

        return searchPage;
    }


    private void start(Tv tv, TvScraperMeta tvScraperMeta) {

        scraperStart(tv, tvScraperMeta);
    }

    private void end() {
        scraperEnd();
    }


    abstract List<Tag> getTagList();

    abstract List<Actor> getProducerList();

    abstract List<Studio> getStudioList();


    abstract List<Genre> getGenreList();

    abstract List<Actor> getActorList();


    abstract void scraperStart(Tv tv, TvScraperMeta tvScraperMeta);

    abstract void scraperEnd();


    abstract void fillTvCustomProperty(Tv tv);

    abstract void fillTvEpisodeCustomProperty(TvEpisode tvEpisode, BaseTvEpisodeDetailVo episode);

    abstract void fillTvSeasonCustomProperty(TvSeason tvSeason, BaseTvSeasonDetailVo season);


    abstract String getPosterUrl();

    String getBannerUrl() {
        return null;
    }

    String getBackgroundUrl() {
        return null;
    }

    String getJacketImgUrl() {
        return null;
    }


    String getFanartUrl() {
        return null;
    }
//
//    abstract byte[] getTvImageData();
//
//
//    abstract byte[] getFanartData();

    abstract String getMatchedId();

    abstract List<Collections> getCollectionList(Integer libraryId);

    /**
     * 获取介绍
     */
    protected String getPlot() {
        return null;
    }


    abstract String getTitle();

    abstract String getRelease();

    /**
     * 获取介绍
     */
    protected String getOutline() {
        return null;
    }

    public abstract TvScraperTypeEnum getScraperType();

    abstract List<? extends BaseTvSeasonDetailVo> getSeasons();

    /**
     * 多线程同时删除 新增是出现死锁 修改默认事务隔离级别
     * https://www.freesion.com/article/3013872329/
     * https://blog.csdn.net/qq_40772692/article/details/121476144
     *
     * @param tvScraperMeta
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void scraper(TvScraperMeta tvScraperMeta) {
        Integer tvId = tvScraperMeta.getTvId();
        Tv tv = tvService.getById(tvScraperMeta.getTvId());
        log.info("正在刮削：{}", tv.getTitle());
        tv.setStatus(2);
        tvService.updateById(tv);
        messageService.notifyRefreshInfo("tv", tvId);

        try {
            start(tv, tvScraperMeta);
            //如果已经完成匹配再次匹配 则之前
//        String oldMatchedId;
//        Integer oldScraperType;
//        boolean reMatch = false;
            //是否和上一次相等
            boolean isEqualLastMatch = false;
            if (Objects.equals(tv.getMatched(), 1)) {
//            reMatch = true;
                isEqualLastMatch = Objects.equals(tv.getMatchedId(), getMatchedId()) && Objects.equals(tv.getScraperType(), getScraperType().getType());
//            oldMatchedId = tv.getMatchedId();
//            oldScraperType = tv.getScraperType();
            }
            //填充数据
            fillTvCustomProperty(tv);
            tv.setTitle(getTitle());
            tv.setRelease(getRelease());
            tv.setPremiered(getRelease());
            tv.setMatched(1);
            tv.setPlot(getPlot());
            tv.setOutline(getOutline());
            tv.setMatchedId(getMatchedId());
            tv.setScraperType(getScraperType().getType());


            log.info("填充电视剧({})数据", tv.getTitle());

            tvActorService.clearAllByTvId(tvId);
            tvProducerService.clearAllByTvId(tvId);
            //绑定演员
            tvActorService.bind(tvId, getActorList());
            log.info("关联影片({})演员", tv.getTitle());

            //绑定制作人
            tvProducerService.bind(tvId, getProducerList());
            log.info("关联影片({})制作人", tv.getTitle());

            //绑定制片公司信息
            tvStudioService.bind(tvId, getStudioList());
            log.info("关联影片({})制片公司", tv.getTitle());


            //绑定tag
            tvTagService.bind(tv.getId(), getTagList(), getScraperType());
            log.info("关联影片({})标签", tv.getTitle());


            //绑定分类
            tvGenreService.bind(tv.getId(), getGenreList(), getScraperType());
            log.info("关联影片({})制片分类", tv.getTitle());


            log.info("刮削电视剧({})剧集数据", tv.getTitle());
            List<? extends BaseTvSeasonDetailVo> seasons = getSeasons();

            //清除无效的集信息
            List<TvEpisode> tvEpisodeList = tvEpisodeService.selectByTvId(tvId);

            for (TvEpisode tvEpisode : tvEpisodeList) {
                if (movieFileService.countByTvEpisodeId(tvEpisode.getId()) <= 0) {
                    tvEpisodeService.removeById(tvEpisode.getId());
                }
            }

            //清除无效的季信息
            List<TvSeason> tvSeasonList = tvSeasonService.selectByTvId(tvId);
            for (TvSeason tvSeason : tvSeasonList) {
                if (tvEpisodeService.countByTvSeasonId(tvSeason.getId()) <= 0) {
                    tvSeasonService.removeById(tvSeason.getId());
                }
            }


            // 新增季数据
            for (BaseTvSeasonDetailVo season : seasons) {
                TvSeason tvSeason = tvSeasonService.getByTvIdAndNumber(tvId, season.getSeasonNumber());
                if (tvSeason == null) {
                    tvSeason = tvSeasonService.init(tvId, season.getSeasonNumber());
                }

                tvSeason.setTitle(season.getTitle());
                tvSeason.setPlot(season.getOverview());
                tvSeason.setTagline(season.getOverview());
                tvSeason.setMatchedId(season.getMatchedId());
                tvSeason.setRelease(season.getReleaseDate());
                tvSeason.setLibraryId(tv.getLibraryId());
                tvSeason.setPremiered(season.getReleaseDate());
                fillTvSeasonCustomProperty(tvSeason, season);
                tvSeasonService.updateById(tvSeason);

                //绑定演员
                tvActorService.bind(tvId, tvSeason.getId(), season.getActorList());
                log.info("关联{}第{}季演员", tv.getTitle(), season.getSeasonNumber());

                //绑定制作人
                tvProducerService.bind(tvId, tvSeason.getId(), season.getProducerList());
                log.info("关联{}第{}季制作人", tv.getTitle(), season.getSeasonNumber());

                //更新集数据
                List<? extends BaseTvEpisodeDetailVo> episodes = season.getEpisodes();
                for (BaseTvEpisodeDetailVo episode : episodes) {
                    TvEpisode tvEpisode = tvEpisodeService.getBySeasonIdAndNumber(tvSeason.getId(), episode.getEpisodeNumber());
                    if (tvEpisode == null) {
                        tvEpisode = tvEpisodeService.init(tvSeason.getId(), episode.getEpisodeNumber());
                    }

                    fillTvEpisodeCustomProperty(tvEpisode, episode);

                    tvEpisode.setLibraryId(tv.getLibraryId());
                    tvEpisode.setTvId(tv.getId());
                    tvEpisode.setTitle(episode.getTitle());
                    tvEpisode.setMatchedId(episode.getMatchedId());
                    tvEpisode.setPlot(episode.getOverview());
                    tvEpisode.setPremiered(episode.getReleaseDate());
                    tvEpisode.setRuntime(episode.getRuntime());


                    tvEpisodeService.updateById(tvEpisode);

                    //绑定演员
                    tvActorService.bind(tvId, tvSeason.getId(), tvEpisode.getId(), episode.getActorList());
                    log.info("关联{}第{}季第{}集演员", tv.getTitle(), season.getSeasonNumber(), episode.getEpisodeNumber());

                    //绑定制作人
                    tvProducerService.bind(tvId, tvSeason.getId(), tvEpisode.getId(), episode.getProducerList());
                    log.info("关联{}第{}季第{}集制作人", tv.getTitle(), season.getSeasonNumber(), episode.getEpisodeNumber());

                }
            }

            if (!isEqualLastMatch) {
                //清除之前所有来自网络（刮削）的tvFile
                movieFileService.clearTvFile(tvId, MovieFileSourceEnum.NETWORK);
                String jacketImgUrl = getJacketImgUrl();
                if (!StringUtils.isEmpty(jacketImgUrl)) {
                    log.info("获取保存影片({})jacketImg地址", tv.getTitle());
                    movieFileCreatorService.newWaitDownloadTvFile(tv, MovieFileTypeEnum.JACKET_IMG, jacketImgUrl);
                }

                String posterUrl = getPosterUrl();
                if (!StringUtils.isEmpty(posterUrl)) {
                    log.info("获取保存影片({})poster地址", tv.getTitle());
                    movieFileCreatorService.newWaitDownloadTvFile(tv, MovieFileTypeEnum.POSTER, posterUrl);
                }

                String bannerUrl = getBannerUrl();
                if (!StringUtils.isEmpty(bannerUrl)) {
                    log.info("获取保存影片({})banner地址", tv.getTitle());
                    movieFileCreatorService.newWaitDownloadTvFile(tv, MovieFileTypeEnum.BANNER, bannerUrl);
                }

                String backgroundUrl = getBackgroundUrl();
                if (!StringUtils.isEmpty(backgroundUrl)) {
                    log.info("获取保存影片({})background地址", tv.getTitle());
                    movieFileCreatorService.newWaitDownloadTvFile(tv, MovieFileTypeEnum.BACKGROUND, backgroundUrl);
                }

                for (BaseTvSeasonDetailVo season : seasons) {
                    TvSeason tvSeason = tvSeasonService.getByTvIdAndNumber(tvId, season.getSeasonNumber());
                    log.info("获取保存季照片({})background地址", tv.getTitle());
                    movieFileCreatorService.newWaitDownloadTvFile(tvSeason, MovieFileTypeEnum.POSTER, season.getPosterUrl());


                    List<? extends BaseTvEpisodeDetailVo> episodes = season.getEpisodes();

                    for (BaseTvEpisodeDetailVo episode : episodes) {
                        TvEpisode tvEpisode = tvEpisodeService.getBySeasonIdAndNumber(tvSeason.getId(), episode.getEpisodeNumber());
                        log.info("获取保存集照片({}) 海报地址", tv.getTitle());
                        movieFileCreatorService.newWaitDownloadTvFile(tvEpisode, MovieFileTypeEnum.MOVIE_IMAGE, episode.getPosterUrl());
                    }

                }

            }

            tv.setTryMatched(1);
            tv.setNeedAnalysisSimilarity(1);
            tvService.updateOneAndClearCache(tv);

//        log.info("生成影片({})nfo", tv.getTitle());
//        String nfoFileName = FileUtils.getPrefixName(tv.getFileName()) + ".nfo";
//
//        File nfoFile = new File(new File(tv.getFilePath()).getParentFile(), nfoFileName);
//
//        writeFile(tvService.generateNfoText(tvId), nfoFile);


//        try {
//            getTvImage(tvScraperMeta, tv);
//        } catch (Exception e) {
//            log.error("error is", e);
//        }
            end();
            log.info("片({})刮削完成", tv.getTitle());
        } finally {
            Tv tvUpdate = new Tv();
            tvUpdate.setId(tvId);
            tvUpdate.setStatus(1);
            tvService.updateById(tvUpdate);
            messageService.notifyRefreshInfo("tv", tvId);
        }
    }


    private void writeFile(String txt, File nfoFile) {
        try (FileOutputStream fileOutputStream = new FileOutputStream(nfoFile)) {
            IOUtils.write(txt, fileOutputStream, "utf-8");
        } catch (Exception e) {
            log.error("error is", e);
        }
    }

    private void writeFile(byte[] data, File file) {
        try (FileOutputStream fileOutputStream = new FileOutputStream(file)) {
            IOUtils.write(data, fileOutputStream);
        } catch (Exception e) {
            log.error("error is", e);
        }
    }


    @NotNull
    private String getSuffix(String filePath) {
        if (!StringUtils.isEmpty(filePath)) {
            return FileUtils.getSuffixName(filePath);
        }
        return ".jpg";
    }
}
