package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.dataformat.xml.ser.ToXmlGenerator;
import com.google.common.collect.Lists;
import com.qihong.common.task.FfmpegTask;
import com.qihong.interceptor.LogInterceptor;
import com.qihong.model.entity.*;
import com.qihong.model.entity.Collections;
import com.qihong.model.enums.*;
import com.qihong.model.enums.orderType.MovieOrderTypeEnum;
import com.qihong.model.mapper.MovieMapper;
import com.qihong.model.vo.*;
import com.qihong.model.vo.nfoxml.*;
import com.qihong.model.vo.search.douban.DoubanMovieSearchVo;
import com.qihong.model.vo.search.javlibrary.XXXSearchVo;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.model.vo.search.tmdb.TmdbMovieDetailVo;
import com.qihong.service.*;
import com.qihong.service.api.DmmApi;
import com.qihong.service.api.Fc2ContentsMarketApi;
import com.qihong.utils.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileOutputStream;
import java.io.RandomAccessFile;
import java.io.Serializable;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author qihong
 */
@Service
@Slf4j
public class MovieServiceImpl extends ServiceImpl<MovieMapper, Movie> implements IMovieService {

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

    /**
     * 保存一个电影相关信息
     */
    @Override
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

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void newMovieFile(Integer libraryId, File file) {
//        videoFile.getDirectory().waitFileAddEnd();
        //是否主文件模式（一个文件夹一部影片，此时该文件夹内的所有照片都是该影片的海报等影片）

        //TODO 是否需要检测单文件夹模式
        //查找该文件所属影片
        MovieFile movieFileBelong = getMovieFileBelonged(file);
        if (movieFileBelong != null) {
            setMovieFileBelonged(file, movieFileBelong.getMovieId());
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

    @Override
    public long countByFullPath(String filePath) {
        QueryWrapper<Movie> wrapper = new QueryWrapper<>();
        wrapper.eq("file_path", filePath);
        return this.count(wrapper);
    }

    @Override
    public void loadFromNfo(Integer movieId, Integer movieFileId) {
//        try {
//            XmlMapper xmlMapper = new XmlMapper();
//            xmlMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
//            Movie parseMovie = xmlMapper.readValue(file, Movie.class);
//
//            log.info(JsonUtils.toJson(parseMovie));
//        } catch (IOException e) {
//            log.error("error is ", e);
//        }
    }

    //    @Override
//    @Transactional
//    public void updateByXXXSearchVo(Movie movie, XXXSearchVo XXXSearchVo) {
//
//        movie = movieService.getAllById(movie.getId());
//        File nfoFile = new File(new File(movie.getFilePath()).getParentFile(), FileUtils.getPrefixName(movie.getFileName()) + ".nfo");
//        //生成nfo
//        try (FileOutputStream nfoOutputStream = new FileOutputStream(nfoFile)) {
//            String nfoContent = movieService.generateNfoText(movie.getId());
//            IOUtils.write(nfoContent, nfoOutputStream, "UTF-8");
//            MovieFile movieFile = new MovieFile();
//            movieFile.setMovieId(movie.getId());
//            movieFile.setType(MovieFileTypeEnum.NFO.getType());
//            movieFile.setFilePath(nfoFile.getAbsolutePath());
//            movieFile.setSource(MovieFileSourceEnum.GENERATE.getType());
//            movieFile.setFileSize(nfoFile.length());
//            movieFileService.clearMovieFile(movie.getId(), MovieFileTypeEnum.NFO);
//            movieFileService.save(movieFile);
//        } catch (Exception e) {
//            log.error("error is ", e);
//        }
//    }


    @Override
    public Movie getById(Serializable id) {
        MovieVO movieVO = new MovieVO();

        movieVO.setId((Integer) id);
        List<Movie> movieList = movieService.selectMovieList(movieVO);

        if (CollectionUtils.isEmpty(movieList)) {
            return null;
        }
        return movieList.get(0);
    }

    @Override
    public Movie getAllById(Integer movieId) {
        return movieService.getAllById(movieId, true);
    }

    @Override
    public Movie getAllById(Integer movieId, Boolean useCache) {
        if (useCache) {
            EntityAllCache entityAllCache = entityAllCacheService.getByTypeAndEntityId(LibraryTypeEnum.MOVIE, movieId);
            if (entityAllCache != null) {
                return JsonUtils.parse(entityAllCache.getData(), Movie.class);
            }
        }


        Movie movie = movieService.getById(movieId);
        if (movie == null) {
            return null;
        }
        List<Runnable> tasks = new ArrayList<>(Lists.newArrayList(
                () -> movie.setMovieFiles(movieFileService.selectByMovieId(movieId)),
                () -> movie.setActor(movieActorService.selectAllByMovieId(movieId)),
                () -> movie.setTags(movieTagService.selectAllByMovieId(movieId)),
                () -> movie.setStudio(movieStudioService.selectAllByMovieId(movieId)),
                () -> movie.setGenres(movieGenreService.selectAllByMovieId(movieId)),
                () -> movie.setCollections(entityCollectionService.selectAllByLibraryIdAndEntityId(movie.getLibraryId(), movieId)),
                () -> movie.setProducer(movieProducerService.selectAllByMovieId(movieId))
        ));
        asyncHandleService.runSameWebTaskSync(tasks);

        asyncHandleService.runMovieSingleQueueTask((o) -> entityAllCacheService.add(movie.getLibraryId(), LibraryTypeEnum.MOVIE, movie.getId(), movie));


        return movie;
    }

    /**
     * 影片整理
     */
    @Override
    @Transactional
    public void fileOrganize(Integer movieId) {
        //确认该文件夹内是否只有该影片，如果是则修改父文件夹，否则新建影片文件夹并将其移动至文件夹内
        //TODO 判断模式
        Movie movie = movieService.getById(movieId);
        String fileName = movie.getTitle();
        log.info("正在重名名电影：{}", fileName);

        //父文件
        File parentFile = new File(movie.getNewParentFilePath());
        if (!StringUtils.startsWithIgnoreCase(parentFile.getAbsolutePath(), movie.getNewParentFilePath().substring(0, 5))) {
            throw new RuntimeException("环境异常，无法整理");
        }
        //预整理
        List<MovieFile> movieFiles = movieFileService.selectByMovieIdAndSource(movieId,
                MovieFileSourceEnum.LOCAL,
                MovieFileSourceEnum.NETWORK,
                MovieFileSourceEnum.UPLOAD
        );

        //预整理
        this.checkPath(fileName, parentFile, movieFiles);
        //整理
        this.moveFile(movieFiles);

        for (MovieFile movieFile : movieFiles) {
            if (Objects.equals(movieFile.getSource(), MovieFileSourceEnum.NETWORK.getType()) && Objects.equals(movieFile.getDownloaded(), 1)) {
                movieFile.setSource(MovieFileSourceEnum.LOCAL.getType());
                movieFileService.updateById(movieFile);
            }
            if (Objects.equals(movieFile.getSource(), MovieFileSourceEnum.UPLOAD.getType())) {
                movieFile.setSource(MovieFileSourceEnum.LOCAL.getType());
                movieFileService.updateById(movieFile);
            }
        }

        movie.setParentFilePath(movie.getNewParentFilePath());
        //保存并清除缓存
        movieService.updateOneAndClearCache(movie);


        List<MovieFile> nfoList = movieFileService.selectByMovieIdAndType(movieId, MovieFileTypeEnum.NFO);


        nfoList.forEach(v -> {
            resourceBackupService.setNeedDelete(v.getUuid(), BackupFileTypeEnum.MOVIE_FILE.getType());
        });
        nfoList.stream().map(MovieFile::getFilePath).map(File::new).forEach(File::delete);
        nfoList.forEach(movieFileService::removeById);
        try {
            movieService.reGenerateNfoFile(movieId);
        } catch (Exception e) {
            log.error("error is ", e);
        }
    }


    private void moveFile(List<MovieFile> movieFiles) {
        //处理需要删除的
        for (MovieFile movieFile : movieFiles) {
            if (!movieFile.getNeedDelete()) {
                continue;
            }
            if (movieFile.getSourceTypeEnum() == MovieFileSourceEnum.NETWORK) {
                movieFileService.removeById(movieFile);
            } else if (movieFile.getSourceTypeEnum() == MovieFileSourceEnum.LOCAL) {
                resourceBackupService.setNeedDelete(movieFile.getUuid(), BackupFileTypeEnum.MOVIE_FILE.getType());
                new File(movieFile.getOldFilePath()).delete();
                movieFileService.removeById(movieFile);
            }
        }

        //先重命名临时名
        for (MovieFile movieFile : movieFiles) {
            if (movieFile.getNeedDelete()) {
                continue;
            }
            if (movieFile.getSourceTypeEnum() == MovieFileSourceEnum.NETWORK) {
                continue;
            }
            if (movieFile.getSourceTypeEnum() == MovieFileSourceEnum.UPLOAD) {
                continue;
            }
            this.handleMoveTempFile(movieFile);
        }
        for (MovieFile movieFile : movieFiles) {
            if (movieFile.getNeedDelete()) {
                continue;
            }
            if (movieFile.getSourceTypeEnum() == MovieFileSourceEnum.NETWORK) {
                movieFileService.handleMoveNetworkFile(movieFile);
            } else if (movieFile.getSourceTypeEnum() == MovieFileSourceEnum.LOCAL) {
                movieFileService.handleMoveLocalFile(movieFile);
            } else if (movieFile.getSourceTypeEnum() == MovieFileSourceEnum.UPLOAD) {
                movieFileService.handleMoveUploadFile(movieFile);
            }
        }
        movieFiles.stream()
                .filter(v -> !v.getNeedDelete())
                .map(MovieFile::getOldFilePath)
                .filter(Objects::nonNull)
                .map(File::new)
                .map(File::getParentFile)
                .forEach(FileUtils::tryDeleteEmptyDirectory);
    }

    private void handleMoveTempFile(MovieFile movieFile) {
        File oldFile = new File(movieFile.getOldFilePath());
        //如果文件不存在并且已上传百度云，则跳过
        if (!oldFile.exists() && resourceBackupService.isBackup(movieFile.getUuid(), BackupFileTypeEnum.MOVIE_FILE.getType())) {
            return;
        }

        File newFile = new File(movieFile.getTempFilePath());
        FileUtils.mkdirParentFile(newFile);
        boolean flag = oldFile.renameTo(newFile);
        if (!flag) {
            log.error("移动文件发生异常{} to{}", oldFile.getAbsolutePath(), newFile.getAbsolutePath());
        }


    }

    private void checkPath(String fileName, File parentFile, List<MovieFile> movieFiles) {
        Map<MovieFileTypeEnum, Integer> movieFileTypeToAmount = new HashMap<>();
        movieFiles.sort(Comparator.comparing(MovieFile::getSort));
        //网络下载的文件映射，用于剔除过期的多余的文件
        Map<MovieFileTypeEnum, MovieFile> networkLeastFileMap = new HashMap<>();
        for (MovieFile movieFile : movieFiles) {
            if (Objects.equals(movieFile.getSource(), MovieFileSourceEnum.NETWORK.getType())) {
                if (!Objects.equals(movieFile.getDownloaded(), 1)) {
                    throw new RuntimeException("存在文件未下载成功");
                }
            } else {
                movieFile.setOldFilePath(movieFile.getFilePath());
                movieFile.setTempFilePath(new File(parentFile, UuidUtils.getStringUuid()).getAbsolutePath());
            }

            //如果是网络下载的
            if (StringUtils.isNotEmpty(movieFile.getUrl())) {
                MovieFile m = networkLeastFileMap.get(movieFile.getMovieFileTypeEnum());
                if (m == null) {
                    networkLeastFileMap.put(movieFile.getMovieFileTypeEnum(), movieFile);
                } else {
                    if (m.getId() < movieFile.getId()) {
                        networkLeastFileMap.put(movieFile.getMovieFileTypeEnum(), movieFile);
                        m.setNeedDelete(true);
                    } else {
                        movieFile.setNeedDelete(true);
                    }
                }
            }


            Integer index = movieFileTypeToAmount.computeIfAbsent(movieFile.getMovieFileTypeEnum(), v -> 0);
            int sort = ++index;
            movieFileTypeToAmount.put(movieFile.getMovieFileTypeEnum(), sort);
            movieFile.setSort(sort);
            String newFileName = movieFileService.getNewMovieFileName(movieFile, fileName, sort);
            //新位置
            File newFile = new File(parentFile, FileUtils.getCanSaveFileName(newFileName));
            movieFile.setFilePath(newFile.getAbsolutePath());
            movieFile.setParentFilePath(newFile.getParentFile().getAbsolutePath());
            movieFile.setFileName(newFile.getName());
//            movieFile.setNeedUploadBd(1);
            movieFileService.updateById(movieFile);

            resourceBackupService.setNeedMove(movieFile.getUuid(), BackupFileTypeEnum.MOVIE_FILE.getType());
        }
        Set<String> oldFilePathList = movieFiles.stream()
                .filter(v -> !v.getNeedDelete())
                .map(MovieFile::getOldFilePath)
                .filter(StringUtils::isNotEmpty).collect(Collectors.toSet());
        //检测
        for (MovieFile movieFile : movieFiles) {
            if (movieFile.getNeedDelete()) {
                continue;
            }
            //已上传百度云则跳过检测
            if (resourceBackupService.isBackup(movieFile.getUuid(), BackupFileTypeEnum.MOVIE_FILE.getType())) {
                continue;
            }

            if (Objects.equals(movieFile.getSource(), MovieFileSourceEnum.LOCAL.getType())) {
                if (!new File(movieFile.getOldFilePath()).exists()) {
                    log.error("移动失败，源文件缺失：{}", movieFile.getOldFilePath());
                    throw new RuntimeException("移动失败，源文件缺失");
                }
            }

            //检测
            if (new File(movieFile.getFilePath()).exists() && !oldFilePathList.contains(movieFile.getFilePath())) {
                log.error("移动失败，目标地址已存在文件：{}", movieFile.getFilePath());
                throw new RuntimeException("移动失败，目标地址已存在文件");
            }
        }


    }


    @Override
    public void sortVideo(List<MovieFileSortRequestVO> movieFileSortRequestList) {
        for (MovieFileSortRequestVO movieFileSortRequestVO : movieFileSortRequestList) {
            LambdaUpdateWrapper<MovieFile> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(MovieFile::getId, movieFileSortRequestVO.getId());
            updateWrapper.set(MovieFile::getSort, movieFileSortRequestVO.getSort());
            movieFileService.update(updateWrapper);
        }
    }

    @Override
    @Transactional
    public Movie copyMovie(Integer movieId) {
        Movie movie = movieService.getById(movieId);
        Movie newMovie = BeanUtils.copy(movie, Movie.class);
        newMovie.setId(null);
        movieService.save(newMovie);
        //拷贝其他信息
        List<MovieActor> movieActorList = movieActorService.selectAllByMovieId(movieId);
        for (MovieActor movieActor : movieActorList) {
            movieActor.setId(null);
            movieActor.setMovieId(newMovie.getId());
            movieActorService.save(movieActor);
        }
        List<MovieProducer> movieProducerList = movieProducerService.selectAllByMovieId(movieId);
        for (MovieProducer movieProducer : movieProducerList) {
            movieProducer.setId(null);
            movieProducer.setMovieId(newMovie.getId());
            movieProducerService.save(movieProducer);
        }
        List<MovieGenre> movieGenreList = movieGenreService.selectAllByMovieId(movieId);
        for (MovieGenre movieGenre : movieGenreList) {
            movieGenre.setId(null);
            movieGenre.setMovieId(newMovie.getId());
            movieGenreService.save(movieGenre);
        }
        List<MovieStudio> movieStudioList = movieStudioService.selectAllByMovieId(movieId);
        for (MovieStudio movieStudio : movieStudioList) {
            movieStudio.setId(null);
            movieStudio.setMovieId(newMovie.getId());
            movieStudioService.save(movieStudio);
        }
        List<MovieTag> movieTagList = movieTagService.selectAllByMovieId(movieId);
        for (MovieTag movieTag : movieTagList) {
            movieTag.setId(null);
            movieTag.setMovieId(newMovie.getId());
            movieTagService.save(movieTag);
        }


        return newMovie;
    }

    @Override
    @Transactional
    public void merge(MovieMergeRequestVO movieMergeRequestVO) {

        for (Integer movieId : movieMergeRequestVO.getMovieList()) {
            if (Objects.equals(movieId, movieMergeRequestVO.getMainMovieId())) {
                continue;
            }
            //修改
            movieFileService.update(new LambdaUpdateWrapper<MovieFile>().eq(MovieFile::getMovieId, movieId).set(MovieFile::getMovieId, movieMergeRequestVO.getMainMovieId()));
            subtitleInfoService.update(new LambdaUpdateWrapper<SubtitleInfo>().eq(SubtitleInfo::getMovieId, movieId).set(SubtitleInfo::getMovieId, movieMergeRequestVO.getMainMovieId()));
            audioInfoService.update(new LambdaUpdateWrapper<AudioInfo>().eq(AudioInfo::getMovieId, movieId).set(AudioInfo::getMovieId, movieMergeRequestVO.getMainMovieId()));
            videoInfoService.update(new LambdaUpdateWrapper<VideoInfo>().eq(VideoInfo::getMovieId, movieId).set(VideoInfo::getMovieId, movieMergeRequestVO.getMainMovieId()));
            moviePreviewService.update(new LambdaUpdateWrapper<MoviePreview>().eq(MoviePreview::getMovieId, movieId).set(MoviePreview::getMovieId, movieMergeRequestVO.getMainMovieId()));
            movieService.removeOne(movieId, false);
        }
    }

    /**
     * 获取相同目录的文件
     */
    private List<MovieFile> selectSameDirectory(List<MovieFile> movieFileList, MovieFile movieFile) {
        return movieFileList.stream().filter(v -> StringUtils.equals(v.getParentFilePath(), movieFile.getParentFilePath())).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void detach(Integer movieId) {
        List<MovieFile> movieFileList = movieFileService.selectByMovieIdAndType(movieId, MovieFileTypeEnum.VIDEO);
        List<MovieFile> movieFileOtherList = movieFileService.selectByMovieIdAndNeType(movieId, MovieFileTypeEnum.VIDEO);
        boolean isFirst = true;
        for (MovieFile movieFile : movieFileList) {
            if (isFirst) {
                isFirst = false;
                //判断是否在同一目录
                movieFileOtherList.removeAll(selectSameDirectory(movieFileOtherList, movieFile));
                continue;
            }
            Movie newMovie = movieService.copyMovie(movieId);
            movieFile.setMovieId(newMovie.getId());
            newMovie.setNeedAnalysisSimilarity(1);
            movieFileService.updateById(movieFile);
            //判断是否在同一目录
            List<MovieFile> sameDirectory = selectSameDirectory(movieFileOtherList, movieFile);

            movieFileOtherList.removeAll(sameDirectory);
            for (MovieFile file : sameDirectory) {
                file.setMovieId(newMovie.getId());
                if (Objects.equals(file.getType(), 0)) {
                    newMovie.setOriginalFilePath(file.getOriginFilePath());
                    newMovie.setOriginalFileName(file.getOriginFileName());
                    newMovie.setTitle(file.getOriginFileName());
                }
                movieFileService.updateById(file);
            }
            movieService.updateOneAndClearCache(newMovie);
            movieFileService.update(new LambdaUpdateWrapper<MovieFile>()
                    .eq(MovieFile::getId, movieFile.getId())
                    .set(MovieFile::getMovieId, newMovie.getId()));
            subtitleInfoService.update(new LambdaUpdateWrapper<SubtitleInfo>()
                    .eq(SubtitleInfo::getMovieFileId, movieFile.getId())
                    .set(SubtitleInfo::getMovieId, newMovie.getId()));
            audioInfoService.update(new LambdaUpdateWrapper<AudioInfo>()
                    .eq(AudioInfo::getMovieFileId, movieFile.getId())
                    .set(AudioInfo::getMovieId, newMovie.getId()));
            videoInfoService.update(new LambdaUpdateWrapper<VideoInfo>()
                    .eq(VideoInfo::getMovieFileId, movieFile.getId())
                    .set(VideoInfo::getMovieId, newMovie.getId()));

            moviePreviewService.update(new LambdaUpdateWrapper<MoviePreview>()
                    .eq(MoviePreview::getMovieFileId, movieFile.getId())
                    .set(MoviePreview::getMovieId, newMovie.getId()));

        }

        //修改

    }

    @Override
    @Transactional
    public void removeOne(Integer movieId) {
        movieService.removeOne(movieId, true);
    }

    @Override
    @Transactional
    public void removeOne(Integer movieId, Boolean clearMovieFile) {
        Movie movie = movieService.getById(movieId);
        movieService.removeById(movieId);
        if (clearMovieFile) {
            List<MovieFile> movieFileList = movieFileService.selectByMovieId(movieId);
            movieFileList.forEach(v -> {
                resourceBackupService.setNeedDelete(v.getUuid(), BackupFileTypeEnum.MOVIE_FILE.getType());
            });
            movieFileService.remove(new QueryWrapper<MovieFile>().eq("movie_id", movieId).eq("type", MovieFileTypeEnum.VIDEO.getType()));
            movieFileService.update(new LambdaUpdateWrapper<MovieFile>().eq(MovieFile::getMovieId, movieId).set(MovieFile::getMovieId, null));
            subtitleInfoService.remove(new QueryWrapper<SubtitleInfo>().eq("movie_id", movieId));
            audioInfoService.remove(new QueryWrapper<AudioInfo>().eq("movie_id", movieId));
            videoInfoService.remove(new QueryWrapper<VideoInfo>().eq("movie_id", movieId));
            moviePreviewService.remove(new QueryWrapper<MoviePreview>().eq("movie_id", movieId));
        }
        movieActorService.remove(new QueryWrapper<MovieActor>().eq("movie_id", movieId));
        List<EntityCollection> entityCollectionList = entityCollectionService.selectByLibraryIdAndEntityId(movie.getLibraryId(), movieId);
        entityCollectionService.remove(new QueryWrapper<EntityCollection>().eq("movie_id", movieId));
        entityCollectionList.stream().map(EntityCollection::getCollectionId).forEach(collectionsService::refreshEntityAmount);
        movieProducerService.remove(new QueryWrapper<MovieProducer>().eq("movie_id", movieId));
        movieGenreService.remove(new QueryWrapper<MovieGenre>().eq("movie_id", movieId));
        movieStudioService.remove(new QueryWrapper<MovieStudio>().eq("movie_id", movieId));
        movieTagService.remove(new QueryWrapper<MovieTag>().eq("movie_id", movieId));
        entityAllCacheService.remove(LibraryTypeEnum.MOVIE, movieId);
        entitySimilarityService.removeByLibraryIdAndSimilarityTypeAndCompareAOrB(movie.getLibraryId(), EntitySimilarityTypeEnum.NAME, movieId);
        entitySimilarityService.removeByLibraryIdAndSimilarityTypeAndCompareAOrB(movie.getLibraryId(), EntitySimilarityTypeEnum.PROPERTY, movieId);
    }

    @Override
    public List<Movie> selectMovieList(MovieVO movieVo) {
        QueryWrapper<Movie> wrapper = this.getWrapper(movieVo);
        return this.baseMapper.selectMovieList(wrapper, movieVo);
    }

    @Override
    public Page<Movie> selectMoviePage(Page<Movie> page, MovieVO movieVo) {
        QueryWrapper<Movie> wrapper = this.getWrapper(movieVo);
        return this.baseMapper.selectMovieList(page, wrapper, movieVo);
    }

    private String toSqlInList(List<String> list) {

        String join = StringUtils.join(list.stream().map(v -> "'" + v + "'").toList(), ",");


        join = "(" + join + ")";

        join = join.replaceAll("\\\\", "\\\\\\\\");
        return join;
    }

    @NotNull
    private QueryWrapper<Movie> getWrapper(MovieVO movieVo) {
        QueryWrapper<Movie> wrapper = new QueryWrapper<>();


//        合集显示模式 1 资料库中隐藏合集 2 资料库中显示合集,但不显示合集中的项 3 资料库中合集和项都显示
        if (Objects.equals(movieVo.getQueryMode(), 2)) {
            List<EntityCollection> entityCollectionList = entityCollectionService.selectByLibraryId(movieVo.getLibraryId());
            List<Integer> list = entityCollectionList.stream().map(EntityCollection::getEntityId).toList();
            movieVo.setNotIdList(list);
        }


        if (movieVo.getUserId() != null) {
            wrapper.and(v -> v.or(vv -> vv.eq("`user_entity`.user_id", movieVo.getUserId()))
                    .or(vv -> vv.isNull("`user_entity`.user_id"))
            );
        }
        wrapper.notIn(!CollectionUtils.isEmpty(movieVo.getNotIdList()), "`movie`.id", movieVo.getNotIdList());
        wrapper.eq(!StringUtils.isEmpty(movieVo.getNewParentFilePath()), "`movie`.new_parent_file_path", movieVo.getNewParentFilePath());
        wrapper.likeRight(!StringUtils.isEmpty(movieVo.getNewParentFilePathRecursive()), "`movie`.new_parent_file_path", movieVo.getNewParentFilePathRecursive());
        wrapper.eq(movieVo.getId() != null, "`movie`.id", movieVo.getId());
//            wrapper.eq("`movie_actor`.`name`", movieVo.getActorName());
        wrapper.exists(!StringUtils.isEmpty(movieVo.getActorName()), "select * from movie_actor left join actor on movie_actor.actor_id=actor.id where actor.name={0} and movie_actor.MOVIE_ID=movie.id", movieVo.getActorName());
//            wrapper.eq("`movie_actor`.`name`", movieVo.getActorName());
        if (movieVo.getActorId() != null) {
            wrapper.and(v -> v.or(vv -> vv.exists(String.format("select * from movie_actor  where movie_actor.actor_id = %s and movie_actor.movie_id=movie.id ", movieVo.getActorId())))
                    .or(vv -> vv.exists(String.format("select * from movie_producer  where movie_producer.producer_id = %s and movie_producer.movie_id=movie.id ", movieVo.getActorId()))));

        }
//        wrapper.exists(movieVo.getActorId() != null, "select * from movie_actor  where movie_actor.actor_id={0} and movie_actor.MOVIE_ID=movie.id", movieVo.getActorId());

        wrapper.exists(!StringUtils.isEmpty(movieVo.getGenreName()), "select * from movie_genre left join genre on movie_genre.genre_id=genre.id where genre.genre={0} and movie_genre.MOVIE_ID=movie.id", movieVo.getGenreName());
//            wrapper.eq("`movie_genre`.`genre`", movieVo.getGenreName());
        wrapper.exists(movieVo.getGenreId() != null, "select * from movie_genre left join genre on movie_genre.genre_id=genre.id where genre.id={0} and movie_genre.MOVIE_ID=movie.id", movieVo.getGenreId());
//            wrapper.eq("`movie_genre`.`genre`", movieVo.getGenreName());
        if (!CollectionUtils.isEmpty(movieVo.getParentFilePathList())) {
            wrapper.exists("select * from movie_file where movie_file.parent_file_path  in " + toSqlInList(movieVo.getParentFilePathList()) + " and movie_file.movie_id=movie.id");
        }

        if (!StringUtils.isEmpty(movieVo.getChildOfPath())) {
            String parentPath = movieVo.getChildOfPath().replaceAll("\\\\", "\\\\\\\\\\\\\\\\");
            wrapper.exists("select * from movie_file where movie_file.parent_file_path  like  '" + parentPath + "%' and movie_file.movie_id=movie.id");
        }

        for (Integer actorId : movieVo.getActorIdList()) {
            wrapper.and(v -> v.or(vv -> vv.exists(String.format("select * from movie_actor  where movie_actor.actor_id = %s and movie_actor.movie_id=movie.id ", actorId)))
                    .or(vv -> vv.exists(String.format("select * from movie_producer  where movie_producer.producer_id = %s and movie_producer.movie_id=movie.id ", actorId))));
        }


        for (String actor : movieVo.getActorList()) {
            wrapper.and(v -> v.or(
                            vv -> vv.exists("select * from movie_actor left join actor on movie_actor.actor_id=actor.id  where actor.name = {0} and movie_actor.movie_id=movie.id ", actor)
                    )
                    .or(
                            vv -> vv.exists("select * from movie_producer left join actor on movie_producer.producer_id=actor.id  where actor.name = {0} and movie_producer.movie_id=movie.id ", actor)
                    ));
        }


        wrapper.notExists(!CollectionUtils.isEmpty(movieVo.getNotActorIdList()), String.format("select * from movie_actor left join actor  on movie_actor.actor_id=actor.id where actor.id  in (%s) and movie_actor.MOVIE_ID=movie.id ",
                StringUtils.join(movieVo.getNotActorIdList(), ","))
        );


        wrapper.exists(!CollectionUtils.isEmpty(movieVo.getTagIdList()), String.format("select * from movie_tag left join tag  on movie_tag.tag_id=tag.id where tag.id in (%s) and movie_tag.MOVIE_ID=movie.id group by movie_tag.movie_id having count(1)=%s",
                StringUtils.join(movieVo.getTagIdList(), ","),
                CollectionUtils.size(movieVo.getTagIdList()))
        );


        wrapper.notExists(!CollectionUtils.isEmpty(movieVo.getNotTagIdList()), String.format("select * from movie_tag left join tag  on movie_tag.tag_id=tag.id where tag.id  in (%s) and movie_tag.MOVIE_ID=movie.id ",
                StringUtils.join(movieVo.getNotTagIdList(), ","))
        );


        wrapper.exists(!CollectionUtils.isEmpty(movieVo.getGenreIdList()), String.format("select * from movie_genre left join genre on movie_genre.genre_id=genre.id where genre.id in (%s) and movie_genre.MOVIE_ID=movie.id group by movie_genre.movie_id having count(1)=%s",
                StringUtils.join(movieVo.getGenreIdList(), ","),
                CollectionUtils.size(movieVo.getGenreIdList()))
        );


        wrapper.notExists(!CollectionUtils.isEmpty(movieVo.getNotGenreIdList()), String.format("select * from movie_genre left join genre on movie_genre.genre_id=genre.id where genre.id  in (%s) and movie_genre.MOVIE_ID=movie.id",
                StringUtils.join(movieVo.getNotGenreIdList(), ","))
        );

        wrapper.eq(movieVo.getLibraryId() != null, "`movie`.`library_id`", movieVo.getLibraryId());

        wrapper.in(!CollectionUtils.isEmpty(movieVo.getMovieIdList()), "`movie`.`id`", movieVo.getMovieIdList());

        wrapper.ne(movieVo.getExclude() != null, "`movie`.`id`", movieVo.getExclude());

        wrapper.like(!StringUtils.isEmpty(movieVo.getTitle()), "`movie`.title", movieVo.getTitle());

        wrapper.ne(movieVo.getNotId() != null, "`movie`.`id`", movieVo.getNotId());
        wrapper.and(!StringUtils.isEmpty(movieVo.getKeyword()), v ->
                v.or(vv -> vv.like("lower(`movie`.title)", movieVo.getKeyword().toLowerCase()))
                        .or(vv -> vv.like("lower(`movie`.original_title)", movieVo.getKeyword().toLowerCase()))
        );
        if (!StringUtils.isEmpty(movieVo.getOrderType())) {
            MovieOrderTypeEnum orderTypeEnum = movieVo.getOrderTypeEnum();
            if (movieVo.getAsc()) {

//                wrapper.orderByAsc(orderTypeEnum.sql);
                wrapper.last(" order by " + orderTypeEnum.sql + " asc");
            } else {
//                wrapper.orderByDesc(orderTypeEnum.sql);
                wrapper.last(" order by " + orderTypeEnum.sql + " desc");
            }
        } /*else {
            wrapper.orderByDesc("`movie`.year", "`movie`.premiered");
        }*/
        if (movieVo.getContinueMode() != null && movieVo.getContinueMode()) {
            wrapper.eq("`user_entity`.viewed", -1);
            wrapper.orderByDesc("`user_entity`.last_view_time");
        }
        if (movieVo.getUnViewedMode() != null && movieVo.getUnViewedMode()) {
            wrapper.isNull("`user_entity`.last_view_time").isNull("`user_entity`.viewed");
        }

        if (StringUtils.isNotEmpty(movieVo.getQueryProperty1())) {
            switch (movieVo.getQueryProperty1()) {
                case "all" -> {
                    //donothing
                }
                case "hdr" -> {
                    //donothing
                }
                //未播放
                case "unViewed" -> wrapper.and(v -> v
                        .or(vv -> vv.exists("select * from user_entity  where  user_entity.entity_id=movie.id and user_entity.library_id=movie.library_id and user_entity.viewed=0"))
                        .or(vv -> vv.notExists("select * from user_entity  where  user_entity.entity_id=movie.id and user_entity.library_id=movie.library_id"))
                );

                //播放中
                case "viewing" ->
                        wrapper.exists("select * from user_entity  where  user_entity.entity_id=movie.id and user_entity.library_id=movie.library_id and user_entity.viewed=-1");
                //未匹配
                case "notMatched" -> wrapper.ne("matched", 1);
                //重复
                case "repeat" -> {
                    //donothing
                }
            }

        }

        String queryProperty2Property = movieVo.getQueryProperty2();
        String queryProperty2Value = movieVo.getQueryProperty2Value();
        if (StringUtils.isNotEmpty(queryProperty2Property) && StringUtils.isNotEmpty(queryProperty2Value)) {
            this.queryByProperty2(wrapper, queryProperty2Property, queryProperty2Value);

        }
        if (CollectionUtils.isNotEmpty(movieVo.getQueryProperty2List())) {
            for (PropertyValueVO propertyValueVO : movieVo.getQueryProperty2List()) {
                this.queryByProperty2(wrapper, propertyValueVO.getProperty(), propertyValueVO.getValue());
            }
        }
        return wrapper;
    }

    private void queryByProperty2(QueryWrapper<Movie> wrapper, String queryProperty2Property, String queryProperty2Value) {
        switch (queryProperty2Property) {
            case "genre" ->
                    wrapper.exists("select * from movie_genre  where movie_genre.genre_id={0} and movie_genre.movie_id=movie.id", queryProperty2Value);
            case "tag" ->
                    wrapper.exists("select * from movie_tag  where movie_tag.tag_id={0} and movie_tag.movie_id=movie.id", queryProperty2Value);
            case "studio" ->
                    wrapper.exists("select * from movie_studio  where movie_studio.studio_id={0} and movie_studio.movie_id=movie.id", queryProperty2Value);
            case "country" -> wrapper.eq("original_language", queryProperty2Value);
            case "year" -> wrapper.eq("year", queryProperty2Value);
            case "years" -> wrapper.like("year", StringUtils.remove(queryProperty2Value, "0s"));
            case "mpaa" -> wrapper.eq("mpaa", queryProperty2Value);
            case "filePath" -> {
                String filePath = queryProperty2Value;
                String parentPath = filePath.replaceAll("\\\\", "\\\\\\\\\\\\\\\\");
                wrapper.exists("select * from movie_file where movie_file.parent_file_path  like  '" + parentPath + "%' and movie_file.movie_id=movie.id");
            }
            case "collection" ->
                    wrapper.exists("select * from movie_collection where movie_collection.collection_id={0} and movie_collection.entity_id=movie.id ", queryProperty2Value);
            case "director" ->
                    wrapper.exists("select * from movie_producer where movie_producer.producer_id={0} and movie_producer.movie_id=movie.id and movie_producer.role='director'", queryProperty2Value);
            case "writer" ->
                    wrapper.exists("select * from movie_producer where movie_producer.producer_id={0} and movie_producer.movie_id=movie.id and movie_producer.role='writer'", queryProperty2Value);
            case "actor" ->
                    wrapper.exists("select * from movie_actor where movie_actor.actor_id={0} and movie_actor.movie_id=movie.id ", queryProperty2Value);
            case "producer" ->
                    wrapper.exists("select * from movie_producer where movie_producer.producer_id={0} and movie_producer.movie_id=movie.id and movie_producer.role='producer'", queryProperty2Value);
        }
    }


    @Override
    public String generateNfoText(Integer movieId) {
        try {
            HttpServletRequest request = SpringContextUtils.getRequest();
            boolean isWebdav;
            if (request != null) {
                if (StringUtils.contains(request.getRequestURI(), "webdav")) {
                    isWebdav = true;
                } else {
                    isWebdav = false;
                }
            } else {
                isWebdav = false;
            }


            Movie movie = movieService.getAllById(movieId);

            List<MovieFile> movieFileList = movieFileService.selectByMovieIdAndType(movieId, MovieFileTypeEnum.VIDEO);
            MovieFile movieFile = movieFileList.get(0);
            MovieNfoXmlVO movieNfoXmlVO = MovieNfoXmlVO.from(movie);
            //TODO 获取国家名字
            String chinese = BaseDataService.getChinese(movie.getOriginalLanguage());
            if (StringUtils.isNotEmpty(chinese)) {
                movieNfoXmlVO.setCountry(List.of(chinese));
            }

            movieNfoXmlVO.setTags(movie.getTags().stream().map(v -> BeanUtils.copy(v, MovieTagXmlVO.class)).collect(Collectors.toList()));
            movieNfoXmlVO.setGenre(movie.getGenres().stream().map(v -> BeanUtils.copy(v, MovieGenreXmlVO.class)).collect(Collectors.toList()));
            movieNfoXmlVO.setStudio(movie.getStudio().stream().map(v -> BeanUtils.copy(v, MovieStudioXmlVO.class)).collect(Collectors.toList()));

            movieNfoXmlVO.setDirectors(movie.getProducer().stream()
                    .filter(v -> RoleUtils.isDirector(v.getRole()))
                    .map(v -> {
                        DirectorXmlVO directorXmlVO = new DirectorXmlVO();
                        directorXmlVO.setTmdbid(v.getTmdbId() != null ? v.getTmdbId().toString() : null);
                        directorXmlVO.setValue(v.getName());
                        return directorXmlVO;
                    }).toList());
            movieNfoXmlVO.setCredits(movie.getProducer().stream()
                    .filter(v -> RoleUtils.isWriter(v.getRole()))
                    .map(v -> {
                        CreditsXmlVO creditsXmlVO = new CreditsXmlVO();
                        creditsXmlVO.setTmdbid(v.getTmdbId() != null ? v.getTmdbId().toString() : null);
                        creditsXmlVO.setValue(v.getName());
                        return creditsXmlVO;

                    })
                    .toList());

            List<UniqueidXmlVO> uniqueidXmlVOList = new ArrayList<>();
            if (movie.getTmdbId() != null) {
                UniqueidXmlVO tmdb = new UniqueidXmlVO();
                tmdb.setType("tmdb");
                tmdb.setIsDefault(true);
                tmdb.setValue(movie.getTmdbId().toString());
                uniqueidXmlVOList.add(tmdb);
            }
            if (StringUtils.isNotEmpty(movie.getVideoId())) {
                UniqueidXmlVO tmdb = new UniqueidXmlVO();
                tmdb.setType("jav");
                tmdb.setIsDefault(true);
                tmdb.setValue(movie.getVideoId());
                uniqueidXmlVOList.add(tmdb);
            }
            if (StringUtils.isNotEmpty(movie.getImdbId())) {
                UniqueidXmlVO imdb = new UniqueidXmlVO();
                imdb.setType("imdb");
                imdb.setValue(movie.getImdbId());
                uniqueidXmlVOList.add(imdb);
            }
            if (CollectionUtils.isEmpty(uniqueidXmlVOList)) {
                UniqueidXmlVO imdb = new UniqueidXmlVO();
                imdb.setType("unknown");
                imdb.setValue(movie.getId().toString());
                uniqueidXmlVOList.add(imdb);
            }
            movieNfoXmlVO.setUniqueidXmlVO(uniqueidXmlVOList);
            movieNfoXmlVO.setActor(movie.getActor().stream().map(v -> {
                MovieActorXmlVO movieActorXmlVO = BeanUtils.copy(v, MovieActorXmlVO.class);
                movieActorXmlVO.setTmdbid(v.getTmdbId() != null ? v.getTmdbId().toString() : null);
                ThumbXmlVO thumb = new ThumbXmlVO();

                if (isWebdav&&StringUtils.isNotEmpty(v.getThumbResourceUuid())) {
                    String preview = getHead(request) + "/.actors/" + URLUtils.encode(v.getName()) + ".webp";
//                        thumb.setPreview(preview);
                    thumb.setValue(preview);
                    movieActorXmlVO.setThumb(thumb);
                }
                return movieActorXmlVO;
            }).collect(Collectors.toList()));
//            movieNfoXmlVO.setProducer(movie.getProducer().stream().map(v -> {
//                MovieProducerXmlVO copy = BeanUtils.copy(v, MovieProducerXmlVO.class);
//                copy.setTmdbid(v.getTmdbId() != null ? v.getTmdbId().toString() : null);
//                //TODO 判断入口
//                ThumbXmlVO thumb = new ThumbXmlVO();
//                if (isWebdav) {
//
//                    String preview = getHead(request) + "/.actors/" + URLUtils.encode(v.getName()) + ".webp";
////                        thumb.setPreview(preview);
//                    thumb.setValue(preview);
//                    copy.setThumb(thumb);
//                }
//
//                return copy;
//            }).collect(Collectors.toList()));
            FileInfoXmlVO fileInfoXmlVO = new FileInfoXmlVO();
            fileInfoXmlVO.setAudio(audioInfoService.selectByMovieFileId(movieFile.getId()).stream().map(AudioInfoXmlVO::from).toList());
            fileInfoXmlVO.setVideo(VideoInfoXmlVO.from(videoInfoService.getByMovieFileId(movieFile.getId())));
            fileInfoXmlVO.setSubtitle(subtitleInfoService.selectByMovieId(movieId).stream().map(SubtitleInfoXmlVO::from).toList());
            movieNfoXmlVO.setFileInfoXmlVO(java.util.Collections.singletonList(fileInfoXmlVO));
            movieNfoXmlVO.setPlot(StringUtils.isNotEmpty(movie.getPlot()) ? movie.getPlot() : movie.getOutline());
            movieNfoXmlVO.setDateAdded(DateUtils.format(movie.getCreateTime()));
            List<ThumbXmlVO> thumbXmlVOList = new ArrayList<>();

            int posterIndex = 0;
            for (int i = 0; i < movie.getMovieFiles().size(); i++) {
                MovieFile file = movie.getMovieFiles().get(i);
                file.setMovie(movie);
                if (file.getMovieFileTypeEnum() == MovieFileTypeEnum.POSTER) {
                    if (isWebdav) {
                        ThumbXmlVO thumbXmlPoster = new ThumbXmlVO();
                        thumbXmlPoster.setAspect("poster");
                        String thirdFileName = file.getThirdFileName(posterIndex++);
                        String preview = getHead(request) + "/" + thirdFileName;
                        thumbXmlPoster.setValue(preview);
                        thumbXmlVOList.add(thumbXmlPoster);
                    }
                }
            }


// TODO logo           ThumbXmlVO thumbXmlClearLog = new ThumbXmlVO();
//            thumbXmlClearLog.setAspect("poster");
//            thumbXmlClearLog.setValue("poster.webp");
//            thumbXmlClearLog.setPreview("poster.webp");
//            thumbXmlVOList.add(thumbXmlClearLog);
            movieNfoXmlVO.setThumbXmlVO(thumbXmlVOList);
            FanartThumbXmlVO fanartThumbXmlVO = new FanartThumbXmlVO();
            ArrayList<String> fanartList = new ArrayList<>();
            int backgroundIndex = 0;
            int jacketImageIndex = 0;
            if (isWebdav) {
                for (int i = 0; i < movie.getMovieFiles().size(); i++) {
                    MovieFile file = movie.getMovieFiles().get(i);
                    file.setMovie(movie);

                    if (file.getMovieFileTypeEnum() == MovieFileTypeEnum.BACKGROUND) {
                        String thirdFileName = file.getThirdFileName(backgroundIndex++);
                        String preview = getHead(request) + "/" + thirdFileName;
                        fanartList.add(preview);
                    } else if (file.getMovieFileTypeEnum() == MovieFileTypeEnum.JACKET_IMG) {
                        String thirdFileName = file.getThirdFileName(jacketImageIndex++);
                        String preview = getHead(request) + "/" + thirdFileName;
                        fanartList.add(preview);
                    }
                }
            }
            fanartThumbXmlVO.setThumb(fanartList);
            movieNfoXmlVO.setFanartThumbXmlVOS(fanartThumbXmlVO);
            XmlMapper xmlMapper = new XmlMapper();
            xmlMapper.configure(ToXmlGenerator.Feature.WRITE_XML_DECLARATION, true);
            return xmlMapper.writerWithDefaultPrettyPrinter().writeValueAsString(movieNfoXmlVO);
        } catch (Exception e) {
            log.error("error is ", e);
            throw new RuntimeException(e);
        }
    }

    public static  String getHead(HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        String head = StringUtils.substring(requestURI, 0, StringUtils.lastIndexOf(requestURI, "/"));
        head = request.getScheme() + "://" + request.getRemoteAddr() + ":" + request.getLocalPort() + head;
        return head;
    }

    @Override
    public List<Movie> selectNotMatchedList() {
        return movieService.list(new QueryWrapper<Movie>().eq("matched", 0));
    }

    @Override
    public void init(Integer movieId) {

    }

    @Override
    public FfmpegTask convertVideoAddMetadata(Integer movieFileId) {

        MovieFile movieFile = movieFileService.getById(movieFileId);

        Movie movie = movieService.getAllById(movieFile.getMovieId());
        String filePath = movieFile.getFilePath();
        File file = new File(movieFile.getFilePath());

        if (!StringUtils.endsWithIgnoreCase(filePath, ".mp4")) {
            throw new RuntimeException("只能转换mp4文件");

        }
        File sourceVideoFile = new File(filePath);
        if (!sourceVideoFile.exists()) {
            log.error("未找到文件：{}", sourceVideoFile.getAbsolutePath());
            throw new RuntimeException("未找到文件");
        }

        String tempChar = "-" + System.currentTimeMillis();
        String tail;
        if (file.getName().endsWith(".mkv")) {
            tail = tempChar + ".mkv";
        } else {
            tail = tempChar;
        }
        File destFile = new File(sourceVideoFile.getParentFile(), FileUtils.getPrefixName(sourceVideoFile.getName()) + tail);
        String actors = movie.getActor().stream().map(MovieActor::getName).collect(Collectors.joining("/"));
        String year = movie.getYear();
        String title = movie.getTitle();
        String genres = movie.getGenres().stream().map(MovieGenre::getGenre).collect(Collectors.joining("/"));
        String comment = movie.getOutline();
        String ffmpeg = ffmpegService.getFfmpegPath();
        ProcessBuilder pb = new ProcessBuilder(ffmpeg
                , "-i", movieFile.getFilePath()
                , "-c", "copy"
                , "-f", "mp4"
                , "-metadata", "title=" + title
                , "-metadata", "artist=" + actors
//                    , "-metadata", "Various Artists=123/234/345"
//                    , "-metadata", "artist1=11"
//                    , "-metadata", "artist2=22"
//                    , "-metadata", "artist 1=33"
//                    , "-metadata", "artist 2=44"
                , "-metadata", "date=" + year
                , "-metadata", "genre=" + genres
                , "-metadata", "comment=" + comment
//                    , "-metadata", "creation_time="+year+"-01-01"
                , "-y", destFile.getAbsolutePath());

        VideoInfo videoInfo = videoInfoService.getByMovieFileId(movieFileId);

        return new FfmpegTask(
                "修改metadata",
                pb,
                videoInfo.getDurationInSeconds().doubleValue()
        ).errorHandle((o) -> {
            if (destFile.exists()) {
                destFile.delete();
            }
        }).successHandle((o) -> {
            //删除源文件
            String sourceVideoFileAbsolutePath = sourceVideoFile.getAbsolutePath();
            File backFile = new File(sourceVideoFile.getAbsoluteFile() + ".backup");
            if (!backFile.exists()) {
                boolean flag = sourceVideoFile.renameTo(backFile);
                if (!flag) {
                    log.error("重命名失败{}", sourceVideoFileAbsolutePath);
                    return;
                }
            } else {
                sourceVideoFile.delete();
            }
            //dest文件重命名成原文件名
            boolean flag = destFile.renameTo(new File(sourceVideoFileAbsolutePath));
            if (!flag) {
                log.error("重命名失败2{}", sourceVideoFileAbsolutePath);
            } else {
                asyncHandleService.updateFileInfo(movieFileId);
            }
        });


    }

    @Override
    @Transactional
    public void edit(MovieUpdateRequestVO movieUpdateRequestVO) {
        if (CollectionUtils.size(movieUpdateRequestVO.getIdList()) == 1) {
            Movie movie = BeanUtils.copy(movieUpdateRequestVO, Movie.class);
            Integer movieId = movieUpdateRequestVO.getIdList().get(0);
            movie.setId(movieId);
            movie.setTitle(movieUpdateRequestVO.getTitle());
            movie.setOriginalTitle(movieUpdateRequestVO.getOriginalTitle());
            movie.setPlot(movieUpdateRequestVO.getPlot());
            movie.setOutline(movieUpdateRequestVO.getOutline());
            movie.setNewParentFilePath(movieUpdateRequestVO.getNewParentFilePath());
            movieService.updateOneAndClearCache(movie);

            Movie movieDb = movieService.getById(movieId);


            List<Integer> oldTagIdList = movieTagService.selectAllByMovieId(movieId).stream().map(MovieTag::getTagId).toList();
            List<Integer> newTagIdList = movieUpdateRequestVO.getTagList().stream().map(Tag::from).peek(tagService::checkDb).map(Tag::getId).toList();
            RetainAllUtils.CompareOldNewList<Integer> tagCompareOldNewList = RetainAllUtils.compareForDeleteAndAdd(oldTagIdList, newTagIdList);
            movieTagService.removeByMovieIdAndInTagIdList(movieId, tagCompareOldNewList.getNeedDeleteList());
            movieTagService.bindWithTagId(movieId, tagCompareOldNewList.getNeedAddList(), null, false);

            List<Integer> oldGenreIdList = movieGenreService.selectAllByMovieId(movieId).stream().map(MovieGenre::getGenreId).toList();
            List<Integer> newGenreIdList = movieUpdateRequestVO.getGenreList().stream().map(Genre::from).peek(genreService::checkDb).map(Genre::getId).toList();
            RetainAllUtils.CompareOldNewList<Integer> genreCompareOldNewList = RetainAllUtils.compareForDeleteAndAdd(oldGenreIdList, newGenreIdList);
            movieGenreService.removeByMovieIdAndInGenreIdList(movieId, genreCompareOldNewList.getNeedDeleteList());
            movieGenreService.bindWithGenreId(movieId, genreCompareOldNewList.getNeedAddList(), null, false);


            List<Integer> oldStudioIdList = movieStudioService.selectAllByMovieId(movieId).stream().map(MovieStudio::getStudioId).toList();
            List<Integer> newStudioIdList = movieUpdateRequestVO.getStudioList().stream().map(Studio::from).peek(studioService::checkDb).map(Studio::getId).toList();
            RetainAllUtils.CompareOldNewList<Integer> studioCompareOldNewList = RetainAllUtils.compareForDeleteAndAdd(oldStudioIdList, newStudioIdList);
            movieStudioService.removeByMovieIdAndInStudioIdList(movieId, studioCompareOldNewList.getNeedDeleteList());
            movieStudioService.bindWithStudioId(movieId, studioCompareOldNewList.getNeedAddList(), null, false);

// TODO 角色           List<Integer> oldProducerIdList = movieProducerService.selectAllByMovieId(movieId).stream().map(MovieProducer::getProducerId).toList();
//            List<Integer> newProducerIdList = movieUpdateRequestVO.getProducerList().stream().map(Actor::from).peek(actorService::checkDb).map(Actor::getId).toList();
//            RetainAllUtils.CompareOldNewList<Integer> producerCompareOldNewList = RetainAllUtils.compareForDeleteAndAdd(oldProducerIdList, newProducerIdList);
//            movieProducerService.removeByMovieIdAndInProducerIdList(movieId, producerCompareOldNewList.getNeedDeleteList());
//            movieProducerService.bindWithProducerId(movieId, producerCompareOldNewList.getNeedAddList(), null, false);


            entityCollectionService.removeByLibraryIdEntityIdAndType(movieDb.getLibraryId(), movieId, CollectionTypeEnum.CUSTOMER);
            List<Collections> collectList = movieUpdateRequestVO.getCollectionList().stream().map(v -> Collections.from(v, movieDb.getLibraryId())).peek(collectionsService::checkDb).collect(Collectors.toList());

            entityCollectionService.bind(movieDb.getLibraryId(), movieId, collectList, CollectionTypeEnum.CUSTOMER);
        } else {
            //多个影片时，先获取公共的，然后把公共的清除，然后再根据传回来的修改

            List<Movie> movieList = movieUpdateRequestVO.getIdList().stream().map(movieService::getAllById).toList();

            Collection<MovieTag> movieRetainTagList = RetainItem.getRetainCollection(movieList.stream().map(Movie::getTags).collect(Collectors.toList()));
            List<Integer> movieRetainTagIdList = movieRetainTagList.stream().map(MovieTag::getTagId).collect(Collectors.toList());
            List<Integer> newTagList = movieUpdateRequestVO.getTagList().stream().map(Tag::from).peek(tagService::checkDb).map(Tag::getId).collect(Collectors.toList());
            RetainAllUtils.CompareOldNewList<Integer> tagRetainResult = RetainAllUtils.compareForDeleteAndAdd(movieRetainTagIdList, newTagList);


            Collection<MovieGenre> movieRetainGenreList = RetainItem.getRetainCollection(movieList.stream().map(Movie::getGenres).collect(Collectors.toList()));
            List<Integer> movieRetainGenreIdList = movieRetainGenreList.stream().map(MovieGenre::getGenreId).collect(Collectors.toList());
            List<Integer> newGenreList = movieUpdateRequestVO.getGenreList().stream().map(Genre::from).peek(genreService::checkDb).map(Genre::getId).collect(Collectors.toList());
            RetainAllUtils.CompareOldNewList<Integer> genreRetainResult = RetainAllUtils.compareForDeleteAndAdd(movieRetainGenreIdList, newGenreList);

            Collection<MovieStudio> movieRetainStudioList = RetainItem.getRetainCollection(movieList.stream().map(Movie::getStudio).collect(Collectors.toList()));
            List<Integer> movieRetainStudioIdList = movieRetainStudioList.stream().map(MovieStudio::getStudioId).collect(Collectors.toList());
            List<Integer> newStudioList = movieUpdateRequestVO.getStudioList().stream().map(Studio::from).peek(studioService::checkDb).map(Studio::getId).collect(Collectors.toList());
            RetainAllUtils.CompareOldNewList<Integer> studioRetainResult = RetainAllUtils.compareForDeleteAndAdd(movieRetainStudioIdList, newStudioList);

//            Collection<MovieProducer> movieRetainProducerList = RetainItem.getRetainCollection(movieList.stream().map(Movie::getProducer).collect(Collectors.toList()));
//            List<Integer> movieRetainProducerIdList = movieRetainProducerList.stream().map(MovieProducer::getProducerId).collect(Collectors.toList());
//            List<Integer> newProducerList = movieUpdateRequestVO.getProducerList().stream().map(Actor::from).peek(actorService::checkDb).map(Actor::getId).collect(Collectors.toList());
//            RetainAllUtils.CompareOldNewList<Integer> producerRetainResult = RetainAllUtils.compareForDeleteAndAdd(movieRetainProducerIdList, newProducerList);


            Collection<EntityCollection> entityCollections = RetainItem.getRetainCollection(movieList.stream().map(Movie::getCollections).collect(Collectors.toList()));

            List<MovieTag> needSaveTagList = new ArrayList<>();
            List<MovieGenre> needSaveGenreList = new ArrayList<>();
            List<MovieStudio> needSaveStudioList = new ArrayList<>();
            List<EntityCollection> needSaveCollectionList = new ArrayList<>();
            int count = 1;
            List<Integer> movieIds = movieList.stream().map(Movie::getId).collect(Collectors.toList());
            movieTagService.removeByMovieIdsAndInTagIdList(movieIds, tagRetainResult.getNeedDeleteList());
            movieGenreService.removeByMovieIdsAndInGenreIdList(movieIds, genreRetainResult.getNeedDeleteList());
            movieStudioService.removeByMovieIdsAndInStudioIdList(movieIds, studioRetainResult.getNeedDeleteList());
            List<EntityCollection> entityCollectionList = entityCollectionService.selectByLibraryIdAndEntityIds(movieList.get(0).getLibraryId(), movieIds);
            Set<Integer> needRefreshAmountCollectionId = new HashSet<>(entityCollectionList.stream().map(EntityCollection::getCollectionId).toList());
            entityCollectionService.removeByLibraryIdAndEntityIdsAndTypeAndInCollectionIdList(movieList.get(0).getLibraryId(), movieIds, EntityCollectionTypeEnum.CUSTOMER, entityCollections.stream().map(EntityCollection::getCollectionId).collect(Collectors.toList()));
            for (Movie movie : movieList) {
//                log.info("保存标签");
//                movieTagService.removeByMovieIdAndInTagIdList(movie.getId(), tagRetainResult.getNeedDeleteList());
                needSaveTagList.addAll(movieTagService.bindWithTagId(movie.getId(), tagRetainResult.getNeedAddList(), null, false, false));
//                log.info("保存类别");
//                movieGenreService.removeByMovieIdAndInGenreIdList(movie.getId(), genreRetainResult.getNeedDeleteList());
                needSaveGenreList.addAll(movieGenreService.bindWithGenreId(movie.getId(), genreRetainResult.getNeedAddList(), null, false, false));
//                log.info("保存制作商");
//                movieStudioService.removeByMovieIdAndInStudioIdList(movie.getId(), studioRetainResult.getNeedDeleteList());
                needSaveStudioList.addAll(movieStudioService.bindWithStudioId(movie.getId(), studioRetainResult.getNeedAddList(), null, false, false));
// TODO 角色               //保存producer
//                movieProducerService.removeByMovieIdAndInProducerIdList(movie.getId(), producerRetainResult.getNeedDeleteList());
//                movieProducerService.bindWithProducerId(movie.getId(), producerRetainResult.getNeedAddList(), null, false);
//                log.info("保存收藏集");


//                movieCollectionService.removeByLibraryIdAndEntityIdsAndTypeAndInCollectionIdList(movie.getLibraryId(),movie.getId(), CollectionTypeEnum.CUSTOMER, movieCollections.stream().map(MovieCollection::getCollectionId).collect(Collectors.toList()));
                EntityCollectionBindReturnVO bind = entityCollectionService.bind(movie.getLibraryId(), movie.getId(), movieUpdateRequestVO.getCollectionList().stream().map(v -> Collections.from(v, movie.getLibraryId())).peek(collectionsService::checkDb).collect(Collectors.toList()), false, CollectionTypeEnum.CUSTOMER, false);
                needSaveCollectionList.addAll(bind.getSaveList());
                needRefreshAmountCollectionId.addAll(bind.getCollectionId());
                log.info("处理第{}个,共{}个", count++, movieIds.size());
            }
            if (CollectionUtils.isNotEmpty(needSaveTagList)) {
                movieTagService.saveBatch(needSaveTagList);
            }
            if (CollectionUtils.isNotEmpty(needSaveGenreList)) {
                movieGenreService.saveBatch(needSaveGenreList);
            }
            if (CollectionUtils.isNotEmpty(needSaveStudioList)) {
                movieStudioService.saveBatch(needSaveStudioList);
            }
            if (CollectionUtils.isNotEmpty(needSaveCollectionList)) {
                entityCollectionService.saveBatch(needSaveCollectionList);
            }


            needRefreshAmountCollectionId.forEach(collectionsService::refreshEntityAmount);

            if (!StringUtils.isEmpty(movieUpdateRequestVO.getNewParentFilePath())) {
                LambdaUpdateWrapper<Movie> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.set(Movie::getNewParentFilePath, StringUtils.trim(movieUpdateRequestVO.getNewParentFilePath()));
                updateWrapper.in(Movie::getId, movieUpdateRequestVO.getIdList());
                movieService.update(updateWrapper);
            }

            entityAllCacheService.remove(LibraryTypeEnum.MOVIE, movieUpdateRequestVO.getIdList());
        }
    }

    @Override
    public void checkAndRecoveryData(Integer movieId) {
        List<MovieFile> movieFiles = movieFileService.selectByMovieId(movieId);
        for (MovieFile movieFile : movieFiles) {
            if (movieFile.getSourceTypeEnum() == MovieFileSourceEnum.LOCAL) {
                boolean isExist;
                File target = new File(movieFile.getFilePath());
                isExist = target.exists();
                File tmpFile = new File(movieFile.getFilePath() + ".tmp");
                try {
                    if (!isExist) {
                        //恢复数据
                        Long fileSize = movieFile.getFileSize();
                        long index = 0;
                        tmpFile.getParentFile().mkdirs();
                        if (!tmpFile.exists()) {
                            tmpFile.createNewFile();
                        }
                        try (RandomAccessFile randomAccess = new RandomAccessFile(tmpFile, "rw")) {
                            randomAccess.setLength(fileSize);
                            while (true) {
                                long to = Math.min(index + 32 * 1024 * 1024L, fileSize - 1);
                                byte[] bytes = movieFileService.readByteRange(movieFile, index, to);

                                randomAccess.seek(index);
                                randomAccess.write(bytes);
                                index = to;
                                if (to >= fileSize - 1) {
                                    break;
                                }
                            }

                        }

                        tmpFile.renameTo(target);
                    }
                } catch (Exception e) {
                    if (!isExist) {
                        tmpFile.delete();
                    }
                    log.error("error is ", e);
                }
            }

        }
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

    private boolean checkNewMovie(File videoFile) {
        String filePath = videoFile.getAbsolutePath();
        if (!videoFile.exists()) {
            return true;
        }
        long count = movieFileService.countByFilePath(filePath);
        //已扫描过则退出
        return count > 0;
    }

    /**
     * 获取特征值
     */
    @Override
    @Transactional
    public FeatureVO getFeature(Integer movieA) {

        Movie movie = movieService.getOne(new LambdaQueryWrapper<Movie>().eq(Movie::getId, movieA).select(Movie::getId, Movie::getTitle, Movie::getLibraryId));

        FeatureVO featureVO = new FeatureVO();
        featureVO.setTitle(movie.getTitle());
        EntitySimilarityFeature entitySimilarityFeature = entitySimilarityFeatureService.getByLibraryIdAndEntityId(movie.getLibraryId(), movie.getId());
        if (entitySimilarityFeature != null) {
            featureVO.setFeatureList(JsonUtils.parse(entitySimilarityFeature.getFeatureData(), new TypeReference<List<String>>() {
            }));
            return featureVO;
        }

        movie = movieService.getAllById(movieA);
        // 添加指标
        List<String> genreAList = movie.getGenres().stream().map(MovieGenre::getGenre).toList();
        Set<String> featureA = new HashSet<>(genreAList);

        List<String> tagList = movie.getTags().stream().map(MovieTag::getTag).toList();
        featureA.addAll(tagList);

        List<String> actorList = movie.getActor().stream().map(MovieActor::getName).limit(3).toList();
        featureA.addAll(actorList);

        List<String> studioList = movie.getStudio().stream().map(MovieStudio::getStudio).limit(3).toList();
        featureA.addAll(studioList);

        List<String> featureList = featureA.stream().toList();
        entitySimilarityFeature = new EntitySimilarityFeature();
        entitySimilarityFeature.setEntityId(movieA);
        entitySimilarityFeature.setLibraryId(movie.getLibraryId());
        entitySimilarityFeature.setFeatureData(JsonUtils.toJson(featureList));
        entitySimilarityFeatureService.save(entitySimilarityFeature);
        featureVO.setFeatureList(featureList);
        return featureVO;
    }

    @Override
    @Transactional
    public void markNeedAnalysisSimilarity(Integer movieId) {

        Movie movieDb = movieService.getById(movieId);
        LambdaUpdateWrapper<Movie> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(Movie::getNeedAnalysisSimilarity, 1);
        updateWrapper.eq(Movie::getId, movieId);
        movieService.update(updateWrapper);
        entitySimilarityFeatureService.removeByLibraryIdAndEntityId(movieDb.getLibraryId(), movieId);

    }


    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void computeSimilarity(Integer libraryId) {
        Library library = libraryService.getById(libraryId);
        List<Movie> movieList = movieService.list(new QueryWrapper<Movie>()
                .eq("need_analysis_similarity", 1)
                .eq("library_id", libraryId));


        for (Movie compareA : movieList) {
            log.info("正在分析：library_id：{}，id:{}", libraryId, compareA.getId());
            entitySimilarityService.removeByLibraryIdAndSimilarityTypeAndCompareAOrB(library.getId(), EntitySimilarityTypeEnum.NAME, compareA.getId());
            entitySimilarityService.removeByLibraryIdAndSimilarityTypeAndCompareAOrB(library.getId(), EntitySimilarityTypeEnum.PROPERTY, compareA.getId());
            movieService.computeSimilarity(library, compareA);
            compareA.setNeedAnalysisSimilarity(0);
            movieService.updateById(compareA);
            log.info("分析结束：library_id：{}，id:{}", libraryId, compareA);

        }
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void computeSimilarity(Library library, Movie compareAMovie) {
        Integer compareA = compareAMovie.getId();
        List<Integer> compareBList = movieService.list(new QueryWrapper<Movie>()
                .eq("library_id", compareAMovie.getLibraryId())).stream().map(Movie::getId).toList();
        entitySimilarityService.computeSimilarity(library, compareA, compareBList, movieService::getFeature);
    }

    @Override
    @Transactional
    public void reGenerateNfoFile(Integer movieId) {
        List<MovieFile> nfoList = movieFileService.selectByMovieIdAndType(movieId, MovieFileTypeEnum.NFO);

        Movie movie = movieService.getById(movieId);

        File movieNfoFile;
        if (!CollectionUtils.isEmpty(nfoList)) {
            movieNfoFile = new File(nfoList.get(0).getFilePath());
        } else {
            List<MovieFile> movieFiles = movieFileService.selectByMovieIdAndType(movieId, MovieFileTypeEnum.VIDEO);
            if (CollectionUtils.isEmpty(movieFiles)) {
                return;
            }
            File parentFile = new File(movieFiles.get(0).getFilePath()).getParentFile();
            movieNfoFile = new File(parentFile, FileUtils.getCanSaveFileName(movie.getTitle()) + ".nfo");

        }
        FileUtils.mkdirParentFile(movieNfoFile);

        try (FileOutputStream fileOutputStream = new FileOutputStream(movieNfoFile)) {
            IOUtils.write(movieService.generateNfoText(movieId), fileOutputStream, "utf-8");
        } catch (Exception e) {
            log.error("error is ", e);
        }
        movieFileCreatorService.newLocalMovieFile(movie.getId(), movieNfoFile, movie.getLibraryId());
    }

    /**
     * @param movieId 电影id
     * @param width   -1 表示原始宽度
     * @param quality 0-1 质量
     */
    @Override
    public ResponseEntity<byte[]> getPosterResponse(Integer movieId, Integer width, Double quality) {
        MovieFile movieFile = movieFileService.getByMovieIdAndType(movieId, MovieFileTypeEnum.POSTER);
        if (movieFile != null) {
            return resourceService.getImageByteData(movieFile.getUuid(), width, quality);
        }
        Movie movie = movieService.getById(movieId);
        MoviePreview moviePreview;
        if (movie.getPosterPreviewId() != null) {
            moviePreview = moviePreviewService.getById(movie.getPosterPreviewId());
        } else {
            moviePreview = moviePreviewService.getByMovieIdAndRole(movieId, MoviePreviewRoleEnum.PART);

        }


        if (moviePreview != null) {
            ResponseEntity<byte[]> response = resourceService.getImageByteData(moviePreview.getUuid(), width, quality);

            if (!response.hasBody()) {
                moviePreview = moviePreviewService.getByMovieIdAndRole(movieId, MoviePreviewRoleEnum.PREVIEW);
                if (moviePreview != null) {
                    response = resourceService.getImageByteData(moviePreview.getUuid(), width, quality);
                }
            }
            return response;
        }
        return ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<byte[]> getPreviewResponse(Integer movieId, Integer width, Double quality) {
        MoviePreview moviePreview = moviePreviewService.getByMovieIdAndRole(movieId, MoviePreviewRoleEnum.PREVIEW);
        if (moviePreview != null) {
            return moviePreviewService.getVideoPreviewResponse(moviePreview.getId());
        }
        return ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<byte[]> getPreviewSecondResponse(Integer movieId, Integer second, Integer width, Double quality) {

        MovieFile movieFile = movieFileService.getByMovieIdAndType(movieId, MovieFileTypeEnum.VIDEO);
        String cacheId = DigestUtils.md5Hex(LogInterceptor.getUrl() + "?" + LogInterceptor.getQuery());
        byte[] result = commonFileCacheService.getBytes(cacheId, key -> {

            String filePath = movieFile.getFilePath();
            if (!FileUtils.isExist(movieFile.getFilePath())) {
                filePath = "http://127.0.0.1:9099/api/movie/stream/play/" + movieFile.getId();
            }
            File tempFile = FileUtils.createTempFile(UuidUtils.getStringUuid(), ".webp");
            tempFile.deleteOnExit();
            CountDownLatch cdl = new CountDownLatch(1);

            FfmpegTask ffmpegTask = ffmpegService.generateVideoImage(filePath, second, tempFile);
            ffmpegTask.successHandle((o) -> {
                cdl.countDown();
            });
            asyncHandleService.runFastFfmpegTask(ffmpegTask);
            try {
                cdl.await(20, TimeUnit.SECONDS);
                return FileUtils.toBytes(tempFile);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

        });


        if (result == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("image/webp"))
                .cacheControl(CacheControl.maxAge(60, TimeUnit.DAYS))
                .body(result);


    }

    @Override
    public ResponseEntity<byte[]> getPreviewMp4Response(Integer movieId, Integer width, Double quality) {
        MoviePreview moviePreview = moviePreviewService.getByMovieIdAndRole(movieId, MoviePreviewRoleEnum.PREVIEW);
        if (moviePreview != null) {
            return moviePreviewService.getVideoPreviewMp4Response(moviePreview.getId(), moviePreview.getDuration());
        }
        return ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<byte[]> getBackgroundResponse(Integer movieId, Integer width, Double quality) {
        MovieFile movieFile = movieFileService.getByMovieIdAndType(movieId, MovieFileTypeEnum.BACKGROUND);
        if (movieFile != null) {
            return resourceService.getImageByteData(movieFile.getUuid(), width, quality);
        }
        movieFile = movieFileService.getByMovieIdAndType(movieId, MovieFileTypeEnum.JACKET_IMG);
        if (movieFile != null) {
            return resourceService.getImageByteData(movieFile.getUuid(), width, quality);
        }
        MoviePreview moviePreview = moviePreviewService.getByMovieIdAndRole(movieId, MoviePreviewRoleEnum.PART);
        if (moviePreview != null) {
            ResponseEntity<byte[]> response = moviePreviewService.getThumbResponse(moviePreview.getId(), width, quality);
            return response;
        }
        return ResponseEntity.notFound().build();
    }

    @Override
    public void refreshRate(Integer movieId) {
        Movie movie = movieService.getById(movieId);
        log.info("正在更新影片{}的评分", movie.getTitle());
        this.updateTmdbRate(movie);
        this.updateImdbRate(movie);
        this.updateDoubanRate(movie);
        this.updateDmmRate(movie);
        this.updateFc2Rate(movie);
        movie.setRateRefreshLastTime(new Date());
        movieService.updateOneAndClearCache(movie);
    }

    @Override
    public void configPoster(MovieConfigPosterRequestVO movieChangLibraryVO) {
        Movie movie = movieService.getById(movieChangLibraryVO.getMovieId());
        movie.setPosterPreviewId(movieChangLibraryVO.getMoviePreviewId());
        movieService.updateById(movie);
        movieService.refreshPoster(movie.getId());
    }

    @Override
    public void refreshPoster(Integer movieId) {
        Movie movie = movieService.getById(movieId);
        Movie movieUpdate = new Movie();
        movieUpdate.setPosterVersion(movie.getPosterVersion() + 1);
        movieUpdate.setId(movieId);
        movieService.updateById(movieUpdate);
        asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("movie", movieId), 1000);
    }

    @Override
    @Transactional
    public void updateOneAndClearCache(Movie movie) {
        movieService.updateById(movie);
        movieService.clearCache(movie.getId());
    }

    @Override
    @Transactional
    public void clearCache(Integer movieId) {
        entityAllCacheService.remove(LibraryTypeEnum.MOVIE, movieId);
    }

    @Override
    @Transactional
    public void batchRename(List<BatchRenameRequestVO.RenameEntityVO> renameData) {
        for (BatchRenameRequestVO.RenameEntityVO item : renameData) {
            Movie movie = new Movie();
            movie.setId(item.getId());
            movie.setTitle(item.getTitle());
            movieService.updateOneAndClearCache(movie);

        }
        for (BatchRenameRequestVO.RenameEntityVO item : renameData) {
            asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("movie", item.getId()), 1000);

        }
    }

    @Override
    public List<Movie> queryRepeatMovie(Integer libraryId) {
        List<String> matchIdList = this.getBaseMapper().queryRepeatMovie(libraryId);

        if (CollectionUtils.isEmpty(matchIdList)) {
            return new ArrayList<>();
        }
        return movieService.list(new QueryWrapper<Movie>().eq("library_id", libraryId).in("matched_id", matchIdList));
    }

    @Override
    public List<Movie> queryRepeatNameMovie(Integer libraryId) {
        List<String> titleList = this.getBaseMapper().queryRepeatNameMovie(libraryId);

        if (CollectionUtils.isEmpty(titleList)) {
            return new ArrayList<>();
        }
        return movieService.list(new QueryWrapper<Movie>().eq("library_id", libraryId).in("title", titleList));
    }

    @Override
    public List<String> getYearList(Integer libraryId) {
        return this.getBaseMapper().getYearList(libraryId);
    }

    @Override
    public List<String> getYearsList(Integer libraryId) {
        return this.getBaseMapper().getYearsList(libraryId);

    }

    @Override
    public List<String> getMpaaList(Integer libraryId) {
        return this.getBaseMapper().getMpaaList(libraryId);
    }

    @Override
    public List<String> getCountryList(Integer libraryId) {
        return this.getBaseMapper().getCountryList(libraryId);
    }

    @Override
    public List<ResolutionVO> getResolutionList(Integer libraryId) {
        return this.getBaseMapper().getResolutionList(libraryId);
    }

    @Override
    public List<Movie> selectByLibraryId(Integer libraryId) {
        return this.movieService.list(new QueryWrapper<Movie>().eq("library_id", libraryId));
    }

    @Override
    public Movie getByLibraryIdAndTitle(Integer libraryId, String title) {
        return this.movieService.getOne(new QueryWrapper<Movie>().eq("library_id", libraryId)
                .eq("title", title)
                .last("limit 1")
        );
    }

    @Override
    public void refreshBackground(Integer movieId) {
        Movie movie = movieService.getById(movieId);
        Movie movieUpdate = new Movie();
        movieUpdate.setBackgroundVersion(movie.getBackgroundVersion() + 1);
        movieUpdate.setId(movieId);
        movieService.updateById(movieUpdate);
        asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("movie", movieId), 1000);
    }

    @Override
    @Transactional
    public void changeLibrary(MovieChangLibraryVO movieChangLibraryVO) {
        Library library = libraryService.getById(movieChangLibraryVO.getLibraryId());
        Movie movie = movieService.getById(movieChangLibraryVO.getMovieId());
        ValidateUtils.assertTrue(library.getTypeEnum() == LibraryTypeEnum.MOVIE, "错误的库");

        baiduyunLogService.update(new LambdaUpdateWrapper<BaiduyunLog>().eq(BaiduyunLog::getEntityId, movieChangLibraryVO.getMovieId())
                .set(BaiduyunLog::getLibraryId, movieChangLibraryVO.getLibraryId())
        );
        entitySimilarityService.removeByLibraryIdAndSimilarityTypeAndCompareAOrB(library.getId(), EntitySimilarityTypeEnum.NAME, movieChangLibraryVO.getMovieId());
        entitySimilarityService.removeByLibraryIdAndSimilarityTypeAndCompareAOrB(library.getId(), EntitySimilarityTypeEnum.PROPERTY, movieChangLibraryVO.getMovieId());
        entitySimilarityFeatureService.removeByLibraryIdAndEntityId(movie.getLibraryId(), movieChangLibraryVO.getMovieId());

        movie.setLibraryId(movieChangLibraryVO.getLibraryId());
        movie.setNeedAnalysisSimilarity(1);

        movieService.updateOneAndClearCache(movie);
        movieFileService.update(new LambdaUpdateWrapper<MovieFile>().eq(MovieFile::getMovieId, movieChangLibraryVO.getMovieId())
                .set(MovieFile::getLibraryId, movieChangLibraryVO.getLibraryId()));

        entityCollectionService.update(new LambdaUpdateWrapper<EntityCollection>().eq(EntityCollection::getEntityId, movieChangLibraryVO.getMovieId())
                .set(EntityCollection::getLibraryId, movieChangLibraryVO.getLibraryId()));

        userEntityService.update(new LambdaUpdateWrapper<UserEntity>().eq(UserEntity::getEntityId, movieChangLibraryVO.getMovieId())
                .set(UserEntity::getLibraryId, movieChangLibraryVO.getLibraryId()));

        userFavoriteService.update(new LambdaUpdateWrapper<UserFavorite>().eq(UserFavorite::getEntityId, movieChangLibraryVO.getMovieId())
                .set(UserFavorite::getLibraryId, movieChangLibraryVO.getLibraryId()));
        viewLogService.update(new LambdaUpdateWrapper<ViewLog>().eq(ViewLog::getMovieId, movieChangLibraryVO.getMovieId())
                .set(ViewLog::getLibraryId, movieChangLibraryVO.getLibraryId()));
    }

    private void updateFc2Rate(Movie movie) {
        try {
            if (StringUtils.isEmpty(movie.getFc2Id())) {
                return;
            }
            String[] split = movie.getFc2Id().split("-");


            XXXSearchVo detail = fc2ContentsMarketApi.getDetail(split[split.length - 1]);
            movie.setFc2Rate(detail.getRate());
        } catch (Exception e) {
            log.error("error is", e);
        }

    }

    private void updateDmmRate(Movie movie) {
        try {
            if (StringUtils.isEmpty(movie.getDmmId())) {
                return;
            }

            for (DmmApi dmmApi : dmmApiList) {
                if (movie.getScraperTypeEnum() == dmmApi.getScraperType()) {
                    XXXSearchVo detail = dmmApi.getDetail(movie.getDmmId());
                    movie.setDmmRate(detail.getRate());
                }
            }
        } catch (Exception e) {
            log.error("error is", e);
        }
    }

    private void updateTmdbRate(Movie movie) {
        try {
            if (movie.getTmdbId() == null) {
                return;
            }

            TmdbMovieDetailVo movieDetail = tmdbBaseApi.getMovieDetail(movie.getTmdbId());
            movie.setTmdbRate(movieDetail.getVoteAverage());
            movie.setTmdbRateCount(movieDetail.getVoteCount());
        } catch (Exception e) {
            log.error("error is", e);
        }
    }

    private void updateDoubanRate(Movie movie) {
        try {
            if (movie.getDoubanId() == null && movie.getImdbId() == null) {
                return;
            }
            if (movie.getDoubanId() == null) {
                //获取豆瓣id
                SearchPage<DoubanMovieSearchVo> doubanMovieSearchVoSearchPage = doubanApi.searchMovie(movie.getImdbId(), 1);
                if (CollectionUtils.isEmpty(doubanMovieSearchVoSearchPage.getResults()) || CollectionUtils.size(doubanMovieSearchVoSearchPage.getResults()) != 1) {
                    return;
                }

                movie.setDoubanId(Integer.parseInt(doubanMovieSearchVoSearchPage.getResults().get(0).getId()));

            }
            if (movie.getDoubanId() == null) {
                return;
            }
            DoubanDetailVO doubanDetailVO = doubanApi.getMovieDetail(movie.getDoubanId());
            movie.setDoubanRate(doubanDetailVO.getAggregateRating().getRatingValue());
            movie.setDoubanRateCount(doubanDetailVO.getAggregateRating().getRatingCount());
        } catch (Exception e) {
            log.error("error is", e);
        }

    }

    private void updateImdbRate(Movie movie) {
        try {
            if (movie.getImdbId() == null) {
                return;
            }

            ImdbApi.ImdbDetailVO movieDetail = imdbApi.getMovieDetail(movie.getImdbId());
            movie.setImdbRate(movieDetail.getRate());
            movie.setImdbRateCount(movieDetail.getRateCount());
        } catch (Exception e) {
            log.error("error is", e);
        }
    }
}
