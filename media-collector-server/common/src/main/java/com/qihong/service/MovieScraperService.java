package com.qihong.service;

import com.qihong.common.task.executor.DataUpdateTaskManager;
import com.qihong.common.task.executor.DownloadTaskManager;
import com.qihong.model.entity.*;
import com.qihong.model.enums.CollectionTypeEnum;
import com.qihong.model.enums.MovieFileSourceEnum;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.MovieScraperMeta;
import com.qihong.model.vo.search.base.BaseMovieSearchVo;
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
public abstract class MovieScraperService {

    @Autowired
    protected IMovieService movieService;


    @Autowired
    protected AsyncHandleService asyncHandleService;

    @Autowired
    protected MessageService messageService;

    @Autowired
    protected IMovieActorService movieActorService;

    @Autowired
    protected IMovieProducerService movieProducerService;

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

    @Autowired
    private MovieFileCreatorService movieFileCreatorService;

    @Autowired
    protected IMovieTagService movieTagService;

    @Autowired
    protected IMovieStudioService movieStudioService;

    @Autowired
    protected IMovieGenreService movieGenreService;

    @Autowired
    protected IGenreService genreService;

    @Autowired
    protected IStudioService studioService;

    @Autowired
    protected IConfigService configService;

    @Autowired
    protected IEntityCollectionService collectionMovieService;

    @Autowired
    protected DataUpdateTaskManager dataUpdateTaskManager;

    @Autowired
    protected DownloadTaskManager downloadTaskManager;

    public byte[] getPosterImgBytes(String url) {
        return HttpClientUtil.getBytes(url);
    }


    @Data
    public static class ScraperStatus {
        private Boolean isStarted = false;

    }

    protected abstract SearchPage<? extends BaseMovieSearchVo> searchHandle(String keyword, Integer page);

    public final SearchPage<? extends BaseMovieSearchVo> search(String keyword, Integer page) {
        SearchPage<? extends BaseMovieSearchVo> searchPage = searchHandle(keyword, page);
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


    private void start(Movie movie, MovieScraperMeta movieScraperMeta) {

        scraperStart(movie, movieScraperMeta);
    }

    private void end() {
        scraperEnd();
    }


    abstract List<Tag> getTagList();

    abstract List<Actor> getProducerList();

    abstract List<Studio> getStudioList();


    abstract List<Genre> getGenreList();

    abstract List<Actor> getActorList();


    abstract void scraperStart(Movie movie, MovieScraperMeta movieScraperMeta);

    abstract void scraperEnd();


    abstract void fillMovieCustomProperty(Movie movie);

//    void updateImageFileMetaInfo(Integer movieFileId) {
//        log.info("updateImageFileMetaInfo id:{}", movieFileId);
//    }

//    abstract byte[] getPosterData();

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
//    abstract byte[] getMovieImageData();
//
//
//    abstract byte[] getFanartData();

    abstract String getMatchedId();

    abstract List<Collections> getCollectionList(Integer libraryId);

    /**
     * 获取情节
     */
    protected String getPlot() {
        return null;
    }

    /**
     * 获取大纲你
     */
    protected String getOutline() {
        return null;
    }

    abstract String getTitle();

    abstract String getOriginalTitle();

    abstract String getOriginalLanguage();


    abstract String getRelease();

    public abstract MovieScraperTypeEnum getScraperType();

    /**
     * 多线程同时删除 新增是出现死锁 修改默认事务隔离级别
     * https://www.freesion.com/article/3013872329/
     * https://blog.csdn.net/qq_40772692/article/details/121476144
     *
     * @param movieScraperMeta
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void scraper(MovieScraperMeta movieScraperMeta) {
        Integer movieId = movieScraperMeta.getMovieId();
        Movie movie = movieService.getById(movieScraperMeta.getMovieId());
        movie.setStatus(2);
        movieService.updateById(movie);
        asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("movie", movieId), 1000);

        try {
            log.info("正在刮削：{}", movie.getTitle());
            start(movie, movieScraperMeta);
            //如果已经完成匹配再次匹配 则之前
//        String oldMatchedId;
//        Integer oldScraperType;
//        boolean reMatch = false;
            //是否和上一次相等
            boolean isEqualLastMatch = false;
            if (Objects.equals(movie.getMatched(), 1)) {
//            reMatch = true;
                isEqualLastMatch = Objects.equals(movie.getMatchedId(), getMatchedId()) && Objects.equals(movie.getScraperType(), getScraperType().getType());

                if (movie.getScraperTypeEnum() == MovieScraperTypeEnum.JAVMOO && getScraperType() == MovieScraperTypeEnum.DMM_DVD) {
                    isEqualLastMatch = true;
                }
//            if (movie.getScraperTypeEnum() == MovieScraperTypeEnum.Getchu && getScraperType() == MovieScraperTypeEnum.DMM_ANIMATE) {
//                isEqualLastMatch = true;
//            }

//            oldMatchedId = movie.getMatchedId();
//            oldScraperType = movie.getScraperType();
            }
            //填充数据

            movie.setTitle(getTitle());
            movie.setOriginalTitle(getOriginalTitle());
            movie.setOriginalLanguage(getOriginalLanguage());
            movie.setPremiered(getRelease());
            movie.setMatched(1);
            movie.setPlot(getPlot());
            movie.setOutline(getOutline());
            movie.setMatchedId(getMatchedId());
            movie.setScraperType(getScraperType().getType());
            fillMovieCustomProperty(movie);
            log.info("填充影片({})数据", movie.getTitle());

            //绑定演员
            movieActorService.bind(movieId, getActorList());
            log.info("关联影片({})演员", movie.getTitle());

            //绑定制作人
            movieProducerService.bind(movieId, getProducerList());
            log.info("关联影片({})制作人", movie.getTitle());

            //绑定tag
            movieTagService.bind(movie.getId(), getTagList(), getScraperType());
            log.info("关联影片({})标签", movie.getTitle());

            //绑定制片公司信息
            movieStudioService.bind(movie.getId(), getStudioList());
            log.info("关联影片({})制片公司", movie.getTitle());

            //绑定分类
            movieGenreService.bind(movie.getId(), getGenreList(), getScraperType());
            log.info("关联影片({})制片分类", movie.getTitle());

            collectionMovieService.bind(movie.getLibraryId(), movie.getId(), getCollectionList(movie.getLibraryId()), CollectionTypeEnum.SYSTEM);
            log.info("关联影片({})默认集合", movie.getTitle());

            if (!isEqualLastMatch) {
                //清除之前所有来自网络（刮削）的movieFile
                movieFileService.clearMovieFile(movieId, MovieFileSourceEnum.NETWORK);

            }
            String jacketImgUrl = getJacketImgUrl();
            if (!isEqualLastMatch || movieFileService.countNetworkFileByMovieIdAndTypeAndUrl(movieId, MovieFileTypeEnum.JACKET_IMG, jacketImgUrl) <= 0) {
                if (!StringUtils.isEmpty(jacketImgUrl)) {
                    movieFileService.clearMovieFile(movieId, MovieFileTypeEnum.JACKET_IMG, MovieFileSourceEnum.NETWORK);
                    log.info("获取保存影片({})jacketImg地址", movie.getTitle());
                    movieFileCreatorService.newWaitDownloadMovieFile(movie, MovieFileTypeEnum.JACKET_IMG, jacketImgUrl);
                }
            }
            String posterUrl = getPosterUrl();
            if (!isEqualLastMatch || movieFileService.countNetworkFileByMovieIdAndTypeAndUrl(movieId, MovieFileTypeEnum.POSTER, posterUrl) <= 0) {
                if (!StringUtils.isEmpty(posterUrl)) {
                    movieFileService.clearMovieFile(movieId, MovieFileTypeEnum.POSTER, MovieFileSourceEnum.NETWORK);
                    log.info("获取保存影片({})poster地址", movie.getTitle());
                    movieFileCreatorService.newWaitDownloadMovieFile(movie, MovieFileTypeEnum.POSTER, posterUrl);
                }


            }
            String bannerUrl = getBannerUrl();
            if (!isEqualLastMatch || movieFileService.countNetworkFileByMovieIdAndTypeAndUrl(movieId, MovieFileTypeEnum.BANNER, bannerUrl) <= 0) {
                if (!StringUtils.isEmpty(bannerUrl)) {
                    movieFileService.clearMovieFile(movieId, MovieFileTypeEnum.BANNER, MovieFileSourceEnum.NETWORK);
                    log.info("获取保存影片({})banner地址", movie.getTitle());
                    movieFileCreatorService.newWaitDownloadMovieFile(movie, MovieFileTypeEnum.BANNER, bannerUrl);
                }

            }
            String backgroundUrl = getBackgroundUrl();
            if (!isEqualLastMatch || movieFileService.countNetworkFileByMovieIdAndTypeAndUrl(movieId, MovieFileTypeEnum.BACKGROUND, backgroundUrl) <= 0) {
                if (!StringUtils.isEmpty(backgroundUrl)) {
                    movieFileService.clearMovieFile(movieId, MovieFileTypeEnum.BACKGROUND, MovieFileSourceEnum.NETWORK);
                    log.info("获取保存影片({})background地址", movie.getTitle());
                    movieFileCreatorService.newWaitDownloadMovieFile(movie, MovieFileTypeEnum.BACKGROUND, backgroundUrl);
                }
            }


            movie.setTryMatched(1);
            movie.setNeedAnalysisSimilarity(1);
            movieService.updateOneAndClearCache(movie);

//        log.info("生成影片({})nfo", movie.getTitle());
//        String nfoFileName = FileUtils.getPrefixName(movie.getFileName()) + ".nfo";
//
//        File nfoFile = new File(new File(movie.getFilePath()).getParentFile(), nfoFileName);
//
//        writeFile(movieService.generateNfoText(movieId), nfoFile);


//        try {
//            getMovieImage(movieScraperMeta, movie);
//        } catch (Exception e) {
//            log.error("error is", e);
//        }
            end();
            log.info("片({})刮削完成", movie.getTitle());
        } finally {
            Movie movieUpdate = new Movie();
            movieUpdate.setId(movieId);
            movieUpdate.setStatus(1);
            movieService.updateById(movieUpdate);
            asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("movie", movieId), 2000);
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
