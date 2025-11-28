package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.qihong.model.entity.Movie;
import com.qihong.model.entity.MovieFile;
import com.qihong.service.*;
import com.qihong.service.api.DmmApi;
import com.qihong.service.api.Fc2ContentsMarketApi;
import com.qihong.utils.FileUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author qihong
 */
@Service
@Slf4j
public class MovieScanService {

    @Autowired
    private IMovieActorService movieActorService;

    @Autowired
    private IEntityCollectionService entityCollectionService;

    @Autowired
    private IMovieProducerService movieProducerService;


    @Autowired
    private IVideoInfoService videoInfoService;

    @Autowired
    private MovieFileCreatorService movieFileCreatorService;

    @Autowired
    private IAudioInfoService audioInfoService;

    @Autowired
    private ISubtitleInfoService subtitleInfoService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private IResourceBackupService resourceBackupService;


    @Autowired
    private CommonFileCacheService commonFileCacheService;


    @Autowired
    private IUserEntityService userEntityService;

    @Autowired
    private IUserFavoriteService userFavoriteService;

    @Autowired
    private IViewLogService viewLogService;

    @Autowired
    private IBaiduDeleteFileTaskService baiduDeleteFileTaskService;

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private IMovieTagService movieTagService;

    @Autowired
    private IMovieStudioService movieStudioService;

    @Autowired
    private IMovieGenreService movieGenreService;


    @Autowired
    private IEntitySimilarityService entitySimilarityService;

    @Autowired
    private ILibraryService libraryService;

    @Autowired
    private BaiduyunLogService baiduyunLogService;

    @Autowired
    private IEntityAllCacheService entityAllCacheService;

    @Autowired
    private IMovieService movieService;

    @Autowired
    private EntitySimilarityFeatureService entitySimilarityFeatureService;

    @Autowired
    private ITagService tagService;

    @Autowired
    private ICollectionsService collectionsService;

    @Autowired
    private IStudioService studioService;


    @Autowired
    private IGenreService genreService;

    @Autowired
    private IMoviePreviewService moviePreviewService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private FfmpegService ffmpegService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private TmdbBaseApi tmdbBaseApi;

    @Autowired
    private DoubanApi doubanApi;


    @Autowired
    private List<DmmApi> dmmApiList;


    @Autowired
    private Fc2ContentsMarketApi fc2ContentsMarketApi;

    @Autowired
    private ImdbApi imdbApi;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void newMovieFile(Integer libraryId, File file) {
//        videoFile.getDirectory().waitFileAddEnd();
        //是否主文件模式（一个文件夹一部影片，此时该文件夹内的所有照片都是该影片的海报等影片）

        //TODO 是否需要检测单文件夹模式
        //查找该文件所属影片
        MovieFile movieFileBelong = getMovieFileBelonged(file);
        if (movieFileBelong != null) {
            this.setMovieFileBelonged(file, movieFileBelong.getMovieId());
        }
        MovieFile movieFile = movieFileCreatorService.newLocalMovieFile(movieFileBelong != null ? movieFileBelong.getMovieId() : null, file, libraryId);
        if (movieFile == null) {
            log.error("异常的影片文件:{}", file.getAbsolutePath());
            return;
        }
        switch (movieFile.getMovieFileTypeEnum()) {
            case NFO -> { //TODO 分析该nfo
//                movieService.loadFromNfo(movie.getId(), movieFile.getId());
            }
            case SUBTITLE -> {
//                subtitleInfoService.newExternalSubtitle(movie, movieFile);
            }
        }


        log.info("保存成功 {}", file.getName());

        if (movieFileBelong != null) {
            asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("movie", movieFileBelong.getMovieId()), 2000);
        }

    }

    private boolean checkNewMovie(File videoFile) {
        String filePath = videoFile.getAbsolutePath();
        if (!videoFile.exists()) {
            return true;
        }
        long count = movieFileService.countByFilePath(filePath);
        //已扫描过则退出
        return count > 0;
    }

    private Movie saveMovie(Integer libraryId, File videoFile) {
        Movie movie = new Movie();
        log.info("发现一部影片：{},正在录入", videoFile.getName());
        //文件名
        movie.setOriginalFileName(videoFile.getName());
        movie.setOriginalFilePath(videoFile.getAbsolutePath());
        movie.setParentFilePath(videoFile.getParentFile().getAbsolutePath());
        movie.setNewParentFilePath(movie.getParentFilePath());
        //获取影片名
        movie.setTitle(FileUtils.getPrefixName(videoFile));
//        movie.setType(movieTypeEnum.getType());
        movie.setLibraryId(libraryId);
        movieService.save(movie);
        return movie;
    }

    /**
     * 保存一个电影相关信息
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void newMovie(Integer libraryId, File videoFile) {
        //检测是否已有该影片
        if (this.checkNewMovie(videoFile)) {
            return;
        }

        log.info("文件系统发现新影片：{}", videoFile.getName());

        //TODO 检测是否已有该影片（多影片文件型影片 （xxx-A.mp4 xxx-b.mp4））
        //生成电影对象
        Movie movie = this.saveMovie(libraryId, videoFile);
        log.info("初始化：{}", videoFile.getName());
        movieService.init(movie.getId());
        // 检查并更新影片文件
        log.info("新增影片文件：{}", videoFile.getName());
        MovieFile movieFile = movieFileCreatorService.newLocalMovieFile(movie.getId(), videoFile, libraryId);
        log.info("获取影片文件：{}", videoFile.getName());
        setMovieFileBelonged(videoFile, movie.getId());
        log.info("通知前端：{}", videoFile.getName());
        asyncHandleService.waitTimeAsyncHandle(o -> {

            messageService.notifyAddEntity("movie", movie.getId());

        }, 3000);
        log.info("更新文件详情及VAS：{}", videoFile.getName());
        movieFileService.updateFileInfo(movieFile.getId());
        log.debug("新影片完成保存");
    }


    private MovieFile getMovieFileBelonged(File file) {
        String parentPath = file.getAbsoluteFile().getParentFile().getAbsolutePath();
        String movieName = FileUtils.getMovieName(file);
        return movieFileService.getOne(new QueryWrapper<MovieFile>()
                .isNotNull("movie_id")
                .likeRight("file_path", new File(parentPath, movieName).getAbsolutePath().replaceAll("\\\\", "\\\\\\\\"))
                .last("limit 1 "));
    }


    private void setMovieFileBelonged(File file, Integer movieId) {
        String parentPath = file.getAbsoluteFile().getParentFile().getAbsolutePath();
        if (FileUtils.isSubtitle(file)) {
            return;
        }
        String movieName = FileUtils.getMovieName(file);
        List<Integer> collect = movieFileService.list(new QueryWrapper<MovieFile>()
                .isNull("movie_id")
                .likeRight("file_path", new File(parentPath, movieName).getAbsolutePath().replaceAll("\\\\", "\\\\\\\\"))
        ).stream().map(MovieFile::getId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(collect)) {
            return;
        }
        movieFileService.update(new LambdaUpdateWrapper<MovieFile>()
                .in(MovieFile::getId, collect)
                .set(MovieFile::getMovieId, movieId)
        );
    }
}
