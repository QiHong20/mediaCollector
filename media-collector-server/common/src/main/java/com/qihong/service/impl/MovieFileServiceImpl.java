package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.common.task.FfmpegTask;
import com.qihong.common.task.executor.AbstractTaskManager;
import com.qihong.common.task.executor.BaseTask;
import com.qihong.common.task.executor.DataUpdateTaskManager;
import com.qihong.exception.ServiceException;
import com.qihong.interceptor.LogInterceptor;
import com.qihong.model.entity.*;
import com.qihong.model.enums.*;
import com.qihong.model.mapper.MovieFileMapper;
import com.qihong.model.vo.*;
import com.qihong.service.*;
import com.qihong.utils.*;
import com.qihong.websocket.WebsocketService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author qihong
 */
@Service
@Slf4j
public class MovieFileServiceImpl extends ServiceImpl<MovieFileMapper, MovieFile> implements IMovieFileService {

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private ICartoonService cartoonService;

    @Autowired
    private CommonFileCacheService commonFileCacheService;

    @Autowired
    private CartoonPageFileCacheService cartoonPageFileCacheService;

    @Autowired
    private BaiDuYunService baiDuYunService;
    @Autowired
    private IResourceBackupService resourceBackupService;

    @Autowired
    private ILibraryService libraryService;

    @Autowired
    private WebsocketService websocketService;

    @Autowired
    private IMovieService movieService;

    @Autowired
    private ITvService tvService;

    @Autowired
    private ITvSeasonService tvSeasonService;

    @Autowired
    private ITvEpisodeService tvEpisodeService;

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private ISubtitleInfoService subtitleInfoService;

    @Autowired
    private IVideoInfoService videoInfoService;

    @Autowired
    private IMoviePreviewService moviePreviewService;

    @Autowired
    private IMovieGenreService movieGenreService;

    @Autowired
    private IBaiduDeleteFileTaskService baiduDeleteFileTaskService;

    @Autowired
    private IGenreService genreService;

    @Autowired
    private FfmpegService ffmpegService;
    @Autowired
    private IAudioInfoService audioInfoService;

    @Autowired
    private TmdbMovieScraperService tmdbMovieScraperService;

    @Autowired
    private GetChuScraperService getChuScraperService;

    @Autowired
    private DmmAllScraperService dmmAllScraperService;

    @Autowired
    private DataUpdateTaskManager dataUpdateTaskManager;

    @Override
    @Transactional
    public void clearMovieFile(Integer movieId, MovieFileTypeEnum movieFileTypeEnum) {
        movieFileService.remove(new QueryWrapper<MovieFile>().eq("movie_id", movieId).eq("type", movieFileTypeEnum.getType()));
    }

    @Override
    @Transactional
    public void clearTvFile(Integer tvId, MovieFileTypeEnum movieFileTypeEnum) {
        movieFileService.remove(new QueryWrapper<MovieFile>().eq("tv_id", tvId).eq("type", movieFileTypeEnum.getType()));
    }

    @Override
    public void clearMovieFile(Integer movieId, MovieFileSourceEnum sourceEnum) {
        movieFileService.remove(new QueryWrapper<MovieFile>().eq("movie_id", movieId).eq("source", sourceEnum.getType()));
    }

    @Override
    public void clearMovieFile(Integer movieId, MovieFileTypeEnum movieFileTypeEnum, MovieFileSourceEnum sourceEnum) {
        movieFileService.remove(new QueryWrapper<MovieFile>().eq("movie_id", movieId).eq("type", movieFileTypeEnum.getType()).eq("source", sourceEnum.getType()));
    }

    @Override
    public void clearTvFile(Integer tvId, MovieFileSourceEnum sourceEnum) {
        movieFileService.remove(new QueryWrapper<MovieFile>().eq("tv_id", tvId).eq("source", sourceEnum.getType()));
    }


    @Override
    public List<MovieFile> selectByMovieIdAndType(Integer movieId, MovieFileTypeEnum... fileType) {
        List<Integer> collect = Arrays.stream(fileType).map(MovieFileTypeEnum::getType).collect(Collectors.toList());
        return movieFileService.list(new QueryWrapper<MovieFile>().eq("movie_id", movieId)
                .in("type", collect).orderByAsc("sort"));
    }

    @Override
    public long countByMovieIdAndType(Integer movieId, MovieFileTypeEnum... fileType) {
        List<Integer> collect = Arrays.stream(fileType).map(MovieFileTypeEnum::getType).collect(Collectors.toList());
        return movieFileService.count(new QueryWrapper<MovieFile>().eq("movie_id", movieId).in("type", collect).orderByDesc("create_time"));
    }

    @Override
    public long countNetworkFileByMovieIdAndTypeAndUrl(Integer movieId, MovieFileTypeEnum movieFileTypeEnum, String url) {
        return movieFileService.count(new QueryWrapper<MovieFile>().eq("movie_id", movieId).eq("url", url).eq("type", movieFileTypeEnum.getType()).orderByDesc("create_time"));
    }

    @Override
    public List<MovieFile> selectByTvSeasonIdAndType(Integer tvSeasonId, MovieFileTypeEnum... movieFileType) {
        List<Integer> collect = Arrays.stream(movieFileType).map(MovieFileTypeEnum::getType).collect(Collectors.toList());
        return movieFileService.list(new QueryWrapper<MovieFile>().eq("tv_season_id", tvSeasonId).in("type", collect).orderByAsc("sort"));
    }

    @Override
    public List<MovieFile> selectTvSeasonFileByTvSeasonIdAndType(Integer tvSeasonId, MovieFileTypeEnum... movieFileType) {
        List<Integer> collect = Arrays.stream(movieFileType).map(MovieFileTypeEnum::getType).collect(Collectors.toList());
        return movieFileService.list(new QueryWrapper<MovieFile>().eq("tv_season_id", tvSeasonId).isNull("tv_episode_id").in("type", collect).orderByAsc("sort"));
    }

    @Override
    public List<MovieFile> selectByTvIdAndType(Integer tvId, MovieFileTypeEnum... movieFileType) {
        List<Integer> collect = Arrays.stream(movieFileType).map(MovieFileTypeEnum::getType).collect(Collectors.toList());
        return movieFileService.list(new QueryWrapper<MovieFile>().eq("tv_id", tvId).in("type", collect).orderByAsc("sort"));
    }

    @Override
    public long countByTvEpisodeId(Integer tvEpisodeId) {
        return movieFileService.count(new QueryWrapper<MovieFile>().eq("tv_episode_id", tvEpisodeId));
    }

    @Override
    public List<MovieFile> selectByTvEpisodeId(Integer tvEpisodeId) {
        return movieFileService.list(new QueryWrapper<MovieFile>().eq("tv_episode_id", tvEpisodeId));
    }


    @Override
    public List<MovieFile> selectTvFileByTvIdAndType(Integer tvId, MovieFileTypeEnum... movieFileType) {
        List<Integer> collect = Arrays.stream(movieFileType).map(MovieFileTypeEnum::getType).collect(Collectors.toList());
        return movieFileService.list(new QueryWrapper<MovieFile>().eq("tv_id", tvId).isNull("tv_season_id").isNull("tv_episode_id").in("type", collect).orderByAsc("sort"));
    }

    @Override
    public List<MovieFile> selectByTvEpisodeIdAndType(Integer tvEpisodeId, MovieFileTypeEnum... fileType) {
        List<Integer> collect = Arrays.stream(fileType).map(MovieFileTypeEnum::getType).collect(Collectors.toList());
        return movieFileService.list(new QueryWrapper<MovieFile>().eq("tv_episode_id", tvEpisodeId).in("type", collect).orderByAsc("sort"));
    }

    @Override
    public List<MovieFile> selectByMovieIdAndNeType(Integer movieId, MovieFileTypeEnum... fileType) {
        List<Integer> collect = Arrays.stream(fileType).map(MovieFileTypeEnum::getType).collect(Collectors.toList());
        return movieFileService.list(new QueryWrapper<MovieFile>().eq("movie_id", movieId).notIn("type", collect).orderByAsc("sort"));
    }

    @Override
    public MovieFile getByMovieIdAndType(Integer movieId, MovieFileTypeEnum fileType) {
        List<MovieFile> movieFiles = movieFileService.selectByMovieIdAndType(movieId, fileType);
        if (CollectionUtils.isEmpty(movieFiles)) {
            return null;
        } else {
            return movieFiles.get(0);
        }
    }

    @Override
    public MovieFile getByMovieIdAndTypeAndHasUrl(Integer movieId, MovieFileTypeEnum movieFileTypeEnum) {
        List<MovieFile> movieFiles = movieFileService.list(new QueryWrapper<MovieFile>().eq("movie_id", movieId).eq("type", movieFileTypeEnum.getType()).isNotNull("url").orderByDesc("id"));
        if (CollectionUtils.isEmpty(movieFiles)) {
            return null;
        } else {
            return movieFiles.get(0);
        }
    }

    @Override
    public boolean updateById(MovieFile entity) {
        if (entity.getMovieId() != null) {
            movieService.clearCache(entity.getMovieId());
        }
        return super.updateById(entity);
    }

    @Override
    @Transactional
    public void bind(MovieFileBindRequestVO movieFileBindRequestVO) {
        MovieFile movieFile = movieFileService.getById(movieFileBindRequestVO.getMovieFileId());
        movieFile.setMovieId(movieFileBindRequestVO.getMovieId());
        movieFile.setTvEpisodeId(movieFileBindRequestVO.getTvEpisodeId());
        movieFileService.updateById(movieFile);

        if (movieFile.getMovieFileType() == MovieFileTypeEnum.SUBTITLE) {
            SubtitleInfo subtitleInfo = new SubtitleInfo();
            subtitleInfo.setFormat(".srt");
            subtitleInfo.setMovieId(movieFileBindRequestVO.getMovieId());
            subtitleInfo.setTvEpisodeId(movieFileBindRequestVO.getTvEpisodeId());
            subtitleInfo.setSource(SubtitleSourceEnum.EXTERNAL.getType());
            //TODO 获取具体的语言
            subtitleInfo.setLanguage("zh");
            subtitleInfo.setMovieFileId(movieFile.getId());
            subtitleInfoService.save(subtitleInfo);
        }
        movieService.clearCache(movieFile.getMovieId());
    }

    @Override
    public List<MovieFile> queryRepeatMovie(Integer libraryId) {
        List<String> md5List = this.getBaseMapper().queryRepeatMovie(libraryId);

        if (CollectionUtils.isEmpty(md5List)) {
            return new ArrayList<>();
        }
        return movieFileService.list(new QueryWrapper<MovieFile>().in("md5", md5List));
    }

    /**
     * @param movieFileId 电影文件id
     * @param width       -1 表示原始宽度
     * @param quality     0-1 质量
     */
    @Override
    public ResponseEntity<byte[]> getPosterResponse(Integer movieFileId, Integer width, Double quality) {

        MoviePreview moviePreview = moviePreviewService.getByMovieFileIdAndRole(movieFileId, MoviePreviewRoleEnum.PART);
        if (moviePreview != null) {
            return resourceService.getImageByteData(moviePreview.getUuid(), width, quality);
//            if (!response.hasBody()) {
//                moviePreview = moviePreviewService.getByMovieFileIdAndRole(movieFileId, MoviePreviewRoleEnum.PART);
//                if (moviePreview != null) {
//                    response = resourceService.getImageByteData(moviePreview.getUuid(), width, quality);
//                }
//            }
        }
        return ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<byte[]> getPreviewResponse(Integer movieFileId, Integer width, Double quality) {
        MoviePreview moviePreview = moviePreviewService.getByMovieFileIdAndRole(movieFileId, MoviePreviewRoleEnum.PREVIEW);
        if (moviePreview != null) {
            return moviePreviewService.getVideoPreviewResponse(moviePreview.getId());
        }
        return ResponseEntity.notFound().build();
    }

    @Override
    public MovieFile getByMovieIdAndFileName(Integer movieId, String fileName) {
        return movieFileService.getOne(new QueryWrapper<MovieFile>().eq("movie_id", movieId).eq("file_name", fileName));
    }

    @Override
    public ResponseEntity<byte[]> getPreviewSecondResponse(Integer movieFileId, Integer seconds, Integer width, Double quality) {

        MovieFile movieFile = movieFileService.getById(movieFileId);
        String cacheId = DigestUtils.md5Hex(LogInterceptor.getUrl() + "?" + LogInterceptor.getQuery());
        byte[] result = commonFileCacheService.getBytes(cacheId, key -> {

            String filePath = movieFile.getFilePath();
            if (!FileUtils.isExist(movieFile.getFilePath())) {
                filePath = "http://127.0.0.1:9099/api/movie/stream/play/" + movieFile.getId();
            }
            File tempFile = FileUtils.createTempFile(UuidUtils.getStringUuid(), ".webp");
            tempFile.deleteOnExit();
            CountDownLatch cdl = new CountDownLatch(1);

            FfmpegTask ffmpegTask = ffmpegService.generateVideoImage(filePath, seconds, tempFile);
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
        return ResponseEntity.ok().contentType(MediaType.parseMediaType("image/webp")).cacheControl(CacheControl.maxAge(60, TimeUnit.DAYS)).body(result);


    }

    @Override
    @Transactional
    public void unbind(Integer movieFileId) {
        MovieFile movieFile = movieFileService.getById(movieFileId);
        if (movieFile.getMovieFileType() == MovieFileTypeEnum.SUBTITLE) {
            List<SubtitleInfo> subtitleInfos = subtitleInfoService.selectByMovieFileId(movieFileId);
            subtitleInfos.forEach(subtitleInfoService::removeById);


            if (movieFile.getSourceTypeEnum() == MovieFileSourceEnum.UPLOAD) {
                movieFileService.removeById(movieFile);
                resourceService.removeByUuid(movieFile.getUuid());
            }

        }


        LambdaUpdateWrapper<MovieFile> wrapper = new LambdaUpdateWrapper<>();
        wrapper.set(MovieFile::getMovieId, null);
        wrapper.set(MovieFile::getTvEpisodeId, null);
        wrapper.eq(MovieFile::getId, movieFileId);
        movieFileService.update(wrapper);
    }

    @Override
    @Transactional
    public MovieFile addSubtitle(MovieFileAddSubtitleRequestVO movieFileAddSubtitleRequestVO) {
        MovieFile movieFile = movieFileService.getById(movieFileAddSubtitleRequestVO.getMovieFileId());
        ValidateUtils.notNull(movieFile, "未找到");
        MovieFile subtitleFile = movieFileService.newUploadMovieFile(movieFile.getLibraryId(), movieFileAddSubtitleRequestVO.getFileName(), Base64.decodeBase64(movieFileAddSubtitleRequestVO.getFileData()));
        MovieFileBindRequestVO movieFileBindRequestVO = new MovieFileBindRequestVO();
        movieFileBindRequestVO.setMovieId(movieFile.getMovieId());
        movieFileBindRequestVO.setMovieFileId(subtitleFile.getId());
        movieFileService.bind(movieFileBindRequestVO);

        return subtitleFile;
    }

    @Override
    @Transactional
    public void deleteSubtitle(MovieFileDeleteSubtitleRequestVO movieFileDeleteSubtitleRequestVO) {
        MovieFile movieFile = movieFileService.getById(movieFileDeleteSubtitleRequestVO.getMovieFileId());
        ValidateUtils.notNull(movieFile, "未找到");


        SubtitleInfo subtitleInfo = subtitleInfoService.getById(movieFileDeleteSubtitleRequestVO.getSubtitleInfoId());
        ValidateUtils.notNull(movieFile, "未找到字幕");

        MovieFile subtitleFile = movieFileService.getById(subtitleInfo.getMovieFileId());

        ValidateUtils.assertTrue(subtitleFile.getSourceTypeEnum() == MovieFileSourceEnum.UPLOAD, "只能删除手动上传的字幕");

        //解绑
        movieFileService.unbind(subtitleFile.getId());
        //删除
        movieFileService.removeById(subtitleFile);
    }

    @Override
    public MovieFile getByTvIdAndType(Integer tvId, MovieFileTypeEnum fileType) {
        List<MovieFile> movieFiles = movieFileService.selectByTvIdAndType(tvId, fileType);
        if (CollectionUtils.isEmpty(movieFiles)) {
            return null;
        } else {
            return movieFiles.get(0);
        }
    }

    @Override
    public List<MovieFile> selectByOnlyTvIdAndType(Integer tvId, MovieFileTypeEnum... movieFileTypeEnum) {
        List<Integer> collect = Arrays.stream(movieFileTypeEnum).map(MovieFileTypeEnum::getType).collect(Collectors.toList());
        List<MovieFile> movieFiles = movieFileService.list(new QueryWrapper<MovieFile>()
                .eq("tv_id", tvId)
                .isNull("tv_season_id")
                .isNull("tv_episode_id")
                .in("type", collect)
                .orderByAsc("sort"));
        return movieFiles;
    }

    @Override
    public List<MovieFile> selectByOnlyTvIdAndSeasonId(Integer tvId, Integer tvSeasonId) {
        List<MovieFile> movieFiles = movieFileService.list(new QueryWrapper<MovieFile>()
                .eq("tv_id", tvId)
                .eq("tv_season_id", tvSeasonId)
                .isNull("tv_episode_id")
                .orderByAsc("sort"));
        return movieFiles;
    }

    @Override
    public List<MovieFile> selectByOnlyTvIdAndSeasonIdAndType(Integer tvId, Integer tvSeasonId, MovieFileTypeEnum... movieFileTypeEnum) {
        List<Integer> collect = Arrays.stream(movieFileTypeEnum).map(MovieFileTypeEnum::getType).collect(Collectors.toList());
        List<MovieFile> movieFiles = movieFileService.list(new QueryWrapper<MovieFile>()
                .eq("tv_id", tvId)
                .eq("tv_season_id", tvSeasonId)
                .isNull("tv_episode_id")
                .in("type", collect)
                .orderByAsc("sort"));
        return movieFiles;
    }

    @Override
    public void removeByCartoonId(Integer cartoonId) {
        List<MovieFile> cartoonPageList = movieFileService.selectByCartoonId(cartoonId);
        resourceBackupService.setNeedDeleteBatch(cartoonPageList.stream().map(MovieFile::getUuid).collect(Collectors.toList()), BackupFileTypeEnum.CARTOON_PAGE.getType());
        movieFileService.remove(new QueryWrapper<MovieFile>().eq("cartoon_id", cartoonId));
    }
        @Override
    public MovieFile getByCartoonIdAndFileName(Integer cartoonId, String fileName) {
        return movieFileService.getOne(new QueryWrapper<MovieFile>().eq("cartoon_id", cartoonId).eq("file_name", fileName));
    }

    @Override
    public MovieFile saveLocalPage(Integer cartoonId, File cartoonFile, Integer libraryId) {
        MovieFile cartoonPage = new MovieFile();
        cartoonPage.setCartoonId(cartoonId);
        cartoonPage.setLibraryId(libraryId);
        cartoonPage.setSource(CartoonPageSourceEnum.LOCAL.getType());
        cartoonPage.setFilePath(cartoonFile.getAbsolutePath());
        cartoonPage.setFileName(new File(cartoonFile.getAbsolutePath()).getName());
        cartoonPage.setParentFilePath(cartoonFile.getParentFile().getAbsolutePath());
        cartoonPage.setFileSize(cartoonFile.length());
        //获取图片的顺序，通过文件名中获取数字
        movieFileService.save(cartoonPage);
        Integer id = cartoonPage.getId();
        asyncHandleService.waitTimeAsyncHandle((o) -> getDataUpdateTaskManager().addTask(movieFileService.updateCartoonPageInfo(id)), 10000);
        return cartoonPage;


    }

    @Override
    public AbstractTaskManager getDataUpdateTaskManager() {
        return dataUpdateTaskManager;
    }

    @Override
    public BaseTask updateCartoonPageInfo(Integer id) {
        return new BaseTask() {
            @Override
            public Object task() throws InterruptedException {
                MovieFile cartoonPage = movieFileService.getById(id);

                File imageFile = new File(cartoonPage.getFilePath());
                if (!imageFile.exists()) {
                    return null;
                }
                if (cartoonPage.getWidth() != null) {
                    return cartoonPage;
                }
                ImageMetaInfo imageMetaInfoByFfmpeg = ImageUtils.getImageMetaInfoByFfmpeg(imageFile);
                cartoonPage.setHeight(imageMetaInfoByFfmpeg.getHeight());
                cartoonPage.setWidth(imageMetaInfoByFfmpeg.getWidth());
                cartoonPage.setFileSize(imageMetaInfoByFfmpeg.getFileSize());
                movieFileService.updateById(cartoonPage);
                return cartoonPage;

            }

            @Override
            public String getTaskName() {
                return "更新漫画页数据";
            }

        };
    }

    @Override
    public List<MovieFile> selectByOnlyTvId(Integer tvId) {
        List<MovieFile> movieFiles = movieFileService.list(new QueryWrapper<MovieFile>()
                .eq("tv_id", tvId)
                .isNull("tv_season_id")
                .isNull("tv_episode_id")
                .orderByAsc("sort"));
        return movieFiles;
    }

    @Override
    public MovieFile getByOnlyTvIdAndType(Integer tvId, MovieFileTypeEnum... movieFileTypeEnum) {
        List<Integer> collect = Arrays.stream(movieFileTypeEnum).map(MovieFileTypeEnum::getType).collect(Collectors.toList());
        List<MovieFile> movieFiles = movieFileService.list(new QueryWrapper<MovieFile>()
                .eq("tv_id", tvId)
                .isNull("tv_season_id")
                .isNull("tv_episode_id")
                .in("type", collect)
                .orderByAsc("sort"));
        if (CollectionUtils.isEmpty(movieFiles)) {
            return null;
        } else {
            return movieFiles.get(0);
        }
    }

    @Override
    public MovieFile getByTvSeasonIdAndType(Integer tvSeasonId, MovieFileTypeEnum typeEnum) {
        List<MovieFile> movieFiles = movieFileService.selectByTvSeasonIdAndType(tvSeasonId, typeEnum);
        if (CollectionUtils.isEmpty(movieFiles)) {
            return null;
        } else {
            return movieFiles.get(0);
        }
    }

    @Override
    public MovieFile getByTvEpisodeIdAndType(Integer tvEpisodeId, MovieFileTypeEnum typeEnum) {
        List<MovieFile> movieFiles = movieFileService.selectByTvEpisodeIdAndType(tvEpisodeId, typeEnum);
        if (CollectionUtils.isEmpty(movieFiles)) {
            return null;
        } else {
            return movieFiles.get(0);
        }
    }

    @Override
    public MovieFile getByMovieIdAndTypeAndSource(Integer movieId, MovieFileTypeEnum fileType, MovieFileSourceEnum sourceEnum) {
        return movieFileService.getOne(new QueryWrapper<MovieFile>().eq("movie_id", movieId).eq("type", fileType.getType()).eq("source", sourceEnum.getType()).orderByAsc("sort")

        );
    }

    @Override
    public List<MovieFile> selectByMovieId(Integer movieId) {
        return movieFileService.list(new QueryWrapper<MovieFile>()
                .eq("movie_id", movieId)
                .orderByAsc("sort")
        );
    }

    @Override
    public List<MovieFile> selectByTvId(Integer tvId) {
        return movieFileService.list(new QueryWrapper<MovieFile>().eq("tv_id", tvId));
    }

    @Override
    public List<MovieFile> selectByTvSeasonId(Integer tvSeasonId) {
        return movieFileService.list(new QueryWrapper<MovieFile>().eq("tv_season_id", tvSeasonId));
    }

    @Override
    public List<MovieFile> selectByMovieIdAndSource(Integer movieId, MovieFileSourceEnum... sourceEnum) {
        return movieFileService.list(new QueryWrapper<MovieFile>().eq("movie_id", movieId).in("source", Arrays.stream(sourceEnum).map(MovieFileSourceEnum::getType).toList()));
    }

    @Override
    public List<MovieFile> selectByLibraryIdAndParentFilePath(Integer libraryId, String parentFilePath) {
        return movieFileService.list(new QueryWrapper<MovieFile>().eq("library_id", libraryId).eq("parent_file_path", parentFilePath));
    }

    @Override
    public long countByFilePath(String filePath) {
        return movieFileService.count(new QueryWrapper<MovieFile>().eq("file_path", filePath));
    }

    @Override
    public List<MovieFile> selectByMd5(String md5) {
        return movieFileService.list(new QueryWrapper<MovieFile>().eq("md5", md5));
    }

    @Override
    public MovieFile getByFilePath(String filePath) {
        try {
            return movieFileService.getOne(new QueryWrapper<MovieFile>().eq("file_path", filePath));
        } catch (Exception e) {
            log.error("{}", filePath);
            throw e;
        }
    }

    @Override
    public void updateMovieAllFileInfo(Integer movieId) {
        List<MovieFile> movieFileList = movieFileService.selectByMovieId(movieId);
        movieFileList.stream().map(MovieFile::getId).forEach(movieFileService::updateFileInfo);
    }


    @Override
    @Transactional
    public MovieFile newLocalMovieFile(Integer movieId, File file, Integer libraryId) {
        try {
            if (movieFileService.countByFilePath(file.getAbsolutePath()) > 0) {
                return null;
            }
            MovieFile movieFile = MovieFile.from(file);
            movieFile.setMovieId(movieId);
            movieFile.setLibraryId(libraryId);
            movieFileService.save(movieFile);
            resourceService.newResource(ResourceSourceTypeEnum.MOVIE_FILE, movieFile.getUuid(), file);

            return movieFile;
        } catch (Exception e) {
            log.error("error is ", e);
            return null;
        }
    }

    @Override
    public List<MovieFile> selectList(MovieFileVO movieFileVO) {
        QueryWrapper<MovieFile> queryWrapper = new QueryWrapper<>();
        queryWrapper.in(!CollectionUtils.isEmpty(movieFileVO.getIdList()), "`cartoon_page`.id", movieFileVO.getIdList());
        queryWrapper.eq(movieFileVO.getLibraryId() != null, "`cartoon_page`.library_id", movieFileVO.getLibraryId());
        queryWrapper.eq(movieFileVO.getCartoonId() != null, "`cartoon_page`.cartoon_id", movieFileVO.getCartoonId());
//        if (SubjectUtils.getUser() != null) {
//            wrapper.select("cartoon_page.*", "( SELECT count(1) FROM user_favorite WHERE user_favorite.entity_id = cartoon_page.id AND user_favorite.type=3 and user_favorite.user_id=" + SubjectUtils.getUser().getId() + ") as is_favorite");
//        }

        queryWrapper.orderByAsc("file_name");
        List<MovieFile> list = this.getBaseMapper().selectMovieFileList(queryWrapper, movieFileVO);
        int max = list.stream().map(MovieFile::getFileName).mapToInt(StringUtils::length).max().orElse(20);
        //        list.sort(Comparator.comparingLong(a -> getInteger(a.getFileName())));
        list.sort(Comparator.comparing(a -> StringUtils.leftPad(getNumber(a.getFileName()), max, "0")));
        return list;
    }
    public static String getNumber(String text) {
        String regex = "\\d+";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(text);

        String number = null;
        while (matcher.find()) {
            number = matcher.group();
        }

        if (StringUtils.isEmpty(number)) {
            return "";
        }

        return number;

    }

    @Override
    public List<MovieFile> selectByCartoonId(Integer cartoonId) {
        return movieFileService.list(new QueryWrapper<MovieFile>().eq("cartoon_id", cartoonId));
    }

    @Override
    public File getFileByUuid(String uuid) {
        return cartoonPageFileCacheService.getFileWithTempFile(uuid, uuidKey -> {
            MovieFile cartoonPage = movieFileService.getByUuid(uuid);
            if (cartoonPage == null
                    || (Objects.equals(cartoonPage.getSource(), CartoonPageSourceEnum.NETWORK.getType()) && !Objects.equals(cartoonPage.getDownloaded(), DownloadedEnum.DONE.getType()))) {
                return null;
            }

            byte[] binaryData = null;

            if (cartoonPage.getSourceTypeEnum() == MovieFileSourceEnum.PART) {
                Cartoon cartoon = cartoonService.getById(cartoonPage.getCartoonId());
                PdfUtils.PdfDataVO.PdfImageInfoVO pdfPos = cartoonPage.getPdfPosVO();

                File file = new File(cartoon.getFilePath());
                if (file.exists()) {

                    binaryData = PdfUtils.getPdfImageDataOfPage(file, pdfPos.getPage(), pdfPos.getName());
                } else {
                    File cartoonFile = baiDuYunService.getFile(cartoon.getId().toString(), BackupFileTypeEnum.CARTOON.getType());
                    binaryData = PdfUtils.getPdfImageDataOfPage(cartoonFile, pdfPos.getPage(), pdfPos.getName());
                }
            } else {
                File file = new File(cartoonPage.getFilePath());
                if (file.exists()) {
                    binaryData = FileUtils.toBytes(file);

                } else if (resourceBackupService.isBackup(cartoonPage.getUuid(), BackupFileTypeEnum.CARTOON_PAGE.getType())) {
                    File fileWithBytes = baiDuYunService.getFile(cartoonPage.getUuid(), BackupFileTypeEnum.CARTOON_PAGE.getType());
                    File tempFile = FileUtils.createTempFile();
                    try (FileInputStream fileInputStream = new FileInputStream(fileWithBytes); FileOutputStream outputStream = new FileOutputStream(tempFile)) {
                        IOUtils.copy(fileInputStream, outputStream);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    return tempFile;
                } else {
                    throw new RuntimeException("未找到该漫画页");
                }
            }

            if (binaryData != null) {
                File tempFile = FileUtils.createTempFile();
                FileUtils.write(binaryData, tempFile);
                return tempFile;

            }
            return null;

        });

    }

    @Override
    public MovieFile getCover(Integer cartoonId) {
        return movieFileService.getOne(new QueryWrapper<MovieFile>()
                .eq("cartoon_id", cartoonId)
                .orderByDesc("is_cover", "sort")
                .last("limit 1")
        );
    }

    @Override
    @Transactional
    public MovieFile newLocalTvFile(Integer libraryId, File file) {
        try {
            if (movieFileService.countByFilePath(file.getAbsolutePath()) > 0) {
                return null;
            }
            MovieFile tvFile = MovieFile.from(file);
            tvFile.setLibraryId(libraryId);
            movieFileService.save(tvFile);
            resourceService.newResource(ResourceSourceTypeEnum.MOVIE_FILE, tvFile.getUuid(), file);

            return tvFile;
        } catch (Exception e) {
            log.error("error is ", e);
            return null;
        }
    }

    @Override
    @Transactional
    public MovieFile newUploadMovieFile(Integer libraryId, String fileName, byte[] data) {
        try {

            MovieFile movieFile = MovieFile.from(fileName, data);
            movieFile.setLibraryId(libraryId);
            movieFileService.save(movieFile);
            resourceService.newResource(ResourceSourceTypeEnum.MOVIE_FILE, movieFile.getUuid(), data, FileUtils.getSuffixName(fileName));

            return movieFile;
        } catch (Exception e) {
            log.error("error is ", e);
            return null;
        }
    }

    @Override
    public void newWaitDownloadMovieFile(Movie movie, MovieFileTypeEnum movieFileTypeEnum, String url) {
        if (StringUtils.isEmpty(url)) {
            return;
        }
        MovieFile movieFile = new MovieFile();
        movieFile.setSource(MovieFileSourceEnum.NETWORK.getType());
        movieFile.setType(movieFileTypeEnum.getType());
        movieFile.setUrl(url);
        movieFile.setMovieId(movie.getId());
        movieFile.setLibraryId(movie.getLibraryId());
        movieFileService.save(movieFile);
    }

    @Override
    public void newWaitDownloadTvFile(Tv tv, MovieFileTypeEnum movieFileTypeEnum, String url) {
        if (StringUtils.isEmpty(url)) {
            return;
        }
        MovieFile movieFile = new MovieFile();
        movieFile.setSource(MovieFileSourceEnum.NETWORK.getType());
        movieFile.setType(movieFileTypeEnum.getType());
        movieFile.setUrl(url);
        movieFile.setTvId(tv.getId());
        movieFile.setLibraryId(tv.getLibraryId());
        movieFileService.save(movieFile);
    }

    @Override
    public void newWaitDownloadTvFile(TvSeason tvSeason, MovieFileTypeEnum movieFileTypeEnum, String url) {
        if (StringUtils.isEmpty(url)) {
            return;
        }
        MovieFile movieFile = new MovieFile();
        movieFile.setSource(MovieFileSourceEnum.NETWORK.getType());
        movieFile.setType(movieFileTypeEnum.getType());
        movieFile.setUrl(url);
        movieFile.setTvId(tvSeason.getTvId());
        movieFile.setTvSeasonId(tvSeason.getId());
        movieFile.setLibraryId(tvSeason.getLibraryId());
        movieFileService.save(movieFile);
    }

    @Override
    public void newWaitDownloadTvFile(TvEpisode tvEpisode, MovieFileTypeEnum movieFileTypeEnum, String url) {
        if (StringUtils.isEmpty(url)) {
            return;
        }
        MovieFile movieFile = new MovieFile();
        movieFile.setSource(MovieFileSourceEnum.NETWORK.getType());
        movieFile.setType(movieFileTypeEnum.getType());
        movieFile.setUrl(url);
        movieFile.setTvId(tvEpisode.getTvId());
        movieFile.setTvSeasonId(tvEpisode.getSeasonId());
        movieFile.setTvEpisodeId(tvEpisode.getId());
        movieFile.setLibraryId(tvEpisode.getLibraryId());
        movieFileService.save(movieFile);
    }

    @Override
    public void uploadBd(Integer movieFileId) {
        uploadBd(movieFileId, null);
    }

    @Override
    public void uploadBd(Integer movieFileId, BaseTask.ProgressHandler progressHandler) {
        try {
            MovieFile movieFile = movieFileService.getById(movieFileId);
            if (movieFile == null || StringUtils.isEmpty(movieFile.getFilePath())) {
                progressHandler.error("未找到该影片");
                return;
            }
            File file = new File(movieFile.getFilePath());
            if (!file.exists() && !resourceBackupService.isBackup(movieFile.getUuid(), BackupFileTypeEnum.MOVIE_FILE.getType())) {
                progressHandler.error("未找到该影片");
                return;
            }
            baiDuYunService.upload(file, movieFile.getUuid(), BackupFileTypeEnum.MOVIE_FILE.getType(), libraryService.getDataPwd(movieFile.getLibraryId()), progressHandler);
            baiDuYunService.moveFile(movieFile.getUuid(), BackupFileTypeEnum.MOVIE_FILE.getType(), file);

        } catch (Exception e) {
            log.error("error is ", e);
        }
    }


    @Override
    @Transactional
    public void checkDownloadFile(Integer movieFileId) {
        MovieFile movieFile = movieFileService.getById(movieFileId);
        if (StringUtils.isEmpty(movieFile.getUrl())) {
            log.error("错误的movieFile,{}", JsonUtils.toJson(movieFile));
            return;
        }
        if (movieFile.getMovieId() != null) {

            Movie movie = movieService.getById(movieFile.getMovieId());
            if (movie == null) {
                return;
            }
            this.downloadMovieFile(movieFile, movie);
        } else if (movieFile.getTvId() != null) {
            Tv tv = tvService.getById(movieFile.getTvId());
            if (tv == null) {
                return;
            }
            this.downloadTvFile(movieFile, tv);
        }

    }

    private void downloadTvFile(MovieFile movieFile, Tv tv) {
        try {
            switch (tv.getScraperTypeEnum()) {
                case TMDB -> {
                    byte[] movieImageData = tmdbMovieScraperService.getPosterImgBytes(movieFile.getUrl(), TmdbImageSizeEnum.original);
                    String suffixName = FileUtils.getSuffixName(movieFile.getUrl());
                    resourceService.newResource(ResourceSourceTypeEnum.MOVIE_FILE, movieFile.getUuid(), movieImageData, suffixName);
                    movieFile.setDownloaded(1);
                    movieFileService.updateById(movieFile);
                }

            }
//            asyncHandleService.runDataUpdateFfmpegTask(o->socketIoService.notifyRefreshInfo("movie",movie.getId()));
        } catch (Exception e) {
            log.error("下载失败：{},error is ", movieFile.getId(), e);
        }
    }

    private void downloadMovieFile(MovieFile movieFile, Movie movie) {
        try {
            switch (movie.getScraperTypeEnum()) {
                case TMDB -> {
                    byte[] movieImageData = tmdbMovieScraperService.getPosterImgBytes(movieFile.getUrl(), TmdbImageSizeEnum.original);
                    String suffixName = FileUtils.getSuffixName(movieFile.getUrl());
                    resourceService.newResource(ResourceSourceTypeEnum.MOVIE_FILE, movieFile.getUuid(), movieImageData, suffixName);
                    movieFile.setDownloaded(DownloadedEnum.DONE.getType());
                    movieFileService.updateById(movieFile);
                }
                //封面通过背景图二分之一的形式
                case JAVMOO, DMM_DVD, DMM_ANIMATE, DMM_RENTAL, DMM, DMM_DIGITAL_ANIMATE, DMM_MonthlyAnimech,
                     DMM_MONO_DOUJIN, DMM_DIGITAL_VIDEO -> {
                    switch (movieFile.getMovieFileType()) {
                        case POSTER -> {
                            //通过截取jacketImg的右边获取
                            MovieFile movieFileFanart = movieFileService.getByMovieIdAndTypeAndSource(movieFile.getMovieId(), MovieFileTypeEnum.JACKET_IMG, MovieFileSourceEnum.NETWORK);
                            if (movieFileFanart == null) {
                                return;
                            } else {
                                if (!Objects.equals(movieFileFanart.getDownloaded(), 1)) {
                                    return;
                                }
                                Resource resource = resourceService.getByUuid(movieFileFanart.getUuid());
                                byte[] movieImageData = ImageUtils.getJacketImgRightPartBytes(Base64.decodeBase64(resource.getData()));
                                movieImageData = ImageUtils.convertWebp(movieImageData);
                                // 对比低画质封面
                                if (StringUtils.contains(movieFileFanart.getUrl(), "pl.jpg")) {
                                    String psUrl = StringUtils.replace(movieFileFanart.getUrl(), "pl.jpg", "ps.jpg");
                                    byte[] psData = HttpClientUtil.getBytes(psUrl);

                                    byte[] right = ImageUtils.convertWebp(ImageUtils.getJacketImgRightPartBytes(Base64.decodeBase64(resource.getData())));
                                    byte[] left = ImageUtils.convertWebp(ImageUtils.getJacketImgLeftPartBytes(Base64.decodeBase64(resource.getData())));
                                    double leftRate = ImageUtils.computeSimilarityByHistogram(left, psData);
                                    double rightRate = ImageUtils.computeSimilarityByHistogram(right, psData);
                                    movieImageData = leftRate > rightRate ? left : right;
                                }


                                String suffixName = FileUtils.getSuffixName(".webp");
                                resourceService.newResource(ResourceSourceTypeEnum.MOVIE_FILE, movieFile.getUuid(), movieImageData, suffixName);
                                movieFile.setDownloaded(DownloadedEnum.DONE.getType());
                                movieFileService.updateById(movieFile);
                            }


                        }
                        case JACKET_IMG -> {
                            byte[] movieImageData = HttpClientUtil.getBytes(movieFile.getUrl());
                            movieImageData = ImageUtils.convertWebp(movieImageData);
                            String suffixName = FileUtils.getSuffixName(".webp");
                            resourceService.newResource(ResourceSourceTypeEnum.MOVIE_FILE, movieFile.getUuid(), movieImageData, suffixName);
                            movieFile.setDownloaded(DownloadedEnum.DONE.getType());
                            movieFileService.updateById(movieFile);

                        }

                    }
                }
                case Getchu -> {
                    byte[] posterImgBytes = getChuScraperService.getPosterImgBytes(movieFile.getUrl());
                    String suffixName = FileUtils.getSuffixName(movieFile.getUrl());
                    resourceService.newResource(ResourceSourceTypeEnum.MOVIE_FILE, movieFile.getUuid(), posterImgBytes, suffixName);
                    movieFile.setDownloaded(DownloadedEnum.DONE.getType());
                    movieFileService.updateById(movieFile);
                }
                case Fc2ContentsMarket -> {
                    byte[] posterImgBytes = getChuScraperService.getPosterImgBytes(movieFile.getUrl());
                    String suffixName = FileUtils.getSuffixName(movieFile.getUrl());
                    resourceService.newResource(ResourceSourceTypeEnum.MOVIE_FILE, movieFile.getUuid(), posterImgBytes, suffixName);
                    movieFile.setDownloaded(DownloadedEnum.DONE.getType());
                    movieFileService.updateById(movieFile);
                }

                case DMM_DOUJIN -> {
                    byte[] posterImgBytes = dmmAllScraperService.getPosterImgBytes(movieFile.getUrl());
                    String suffixName = FileUtils.getSuffixName(movieFile.getUrl());
                    resourceService.newResource(ResourceSourceTypeEnum.MOVIE_FILE, movieFile.getUuid(), posterImgBytes, suffixName);
                    movieFile.setDownloaded(DownloadedEnum.DONE.getType());
                    movieFileService.updateById(movieFile);
                }
                case JAVSOX -> {
                    byte[] movieImageData = HttpClientUtil.getBytes(movieFile.getUrl());
                    String suffixName = FileUtils.getSuffixName(movieFile.getUrl());
                    resourceService.newResource(ResourceSourceTypeEnum.MOVIE_FILE, movieFile.getUuid(), movieImageData, suffixName);
                    movieFile.setDownloaded(DownloadedEnum.DONE.getType());
                    movieFileService.updateById(movieFile);

                }
            }

            switch (movieFile.getMovieFileType()) {
                case POSTER -> movieService.refreshPoster(movie.getId());
                case JACKET_IMG, BACKGROUND -> movieService.refreshBackground(movie.getId());
            }
        } catch (Exception e) {
            log.error("下载失败：{},error is ", movieFile.getId(), e);
        }
    }

    private MovieFile getMovieFile(Integer movieFileId) {
        MovieFile movieFile;
        int count = 0;
        while (true) {

            if (count++ > 30) {
                log.error("movieFileId:{} 未找到，退出获取vas信息", movieFileId);
                return null;
            }
            movieFile = movieFileService.getById(movieFileId);
            if (movieFile != null) {
                return movieFile;
            }
            try {
                Thread.sleep(1000);
            } catch (Exception e) {
            }
        }
    }


    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void updateFileInfo(Integer movieFileId) {
        MovieFile movieFile = getMovieFile(movieFileId);
        switch (movieFile.getMovieFileType()) {
            //图片文件
            case LOGO, POSTER, MOVIE_IMAGE, JACKET_IMG, CLEAR_LOGO, DISC, KEYART, FANART, BANNER, THUMB -> {
                try {
                    ImageMetaInfo imageMetaInfo = ImageUtils.getImageMetaInfo(movieFile.getFilePath());
                    movieFile.setWidth(imageMetaInfo.getWidth());
                    movieFile.setHeight(imageMetaInfo.getHeight());
                    movieFile.setResolution((long) imageMetaInfo.getHeight() * imageMetaInfo.getWidth());
                } catch (Exception e) {
                    log.error("error is ");
                }
            }
            case VIDEO, TRAILER -> updateVASInfo(movieFileId);
            case NFO -> {
                //TODO nfo文件 获取影片信息（append）
            }
            case SUBTITLE -> {
                //TODO 字幕文件 添加至字幕信息表
            }

        }
    }


    private void updateVASInfo(Integer movieFileId) {
        MovieFile movieFile = getMovieFile(movieFileId);

        if (movieFile == null) {
            return;
        }
        log.info("正在获取视频VAS信息：{}", movieFile.getFilePath());
        FfprobeResult videoInfoProbeResult = VideoUtils.getVideoInfoProbeResult(movieFile.getFilePath(), ffmpegService.getFfprobePath());
        videoInfoService.clearByMovieFileId(movieFileId);
        //生成电影视频channel对象
        VideoInfo videoInfo = VideoInfo.create(videoInfoProbeResult, movieFile);
        if (videoInfo == null) {
            log.error("错误的影片：{}", movieFile.getFilePath());
            throw new RuntimeException("错误的影片");
        }
        videoInfoService.save(videoInfo);

        moviePreviewService.init(movieFile.getId());
        //保存genre tag信息
        String genre = videoInfo.getGenre();
        if (!StringUtils.isEmpty(genre)) {
            String[] split = StringUtils.split(genre, "/");
            movieGenreService.bind(movieFile.getMovieId(), Arrays.stream(split).map(Genre::from).peek(genreService::checkDb).collect(Collectors.toList()), null, false);
        }
        //生成电影音频channel对象
        audioInfoService.clear(movieFileId);
        List<AudioInfo> audioInfos = AudioInfo.create(videoInfoProbeResult, movieFile);
        audioInfos.forEach(audioInfoService::save);
        //生成电影字幕channel对象
        log.info("正在清除：{}", movieFileId);
        subtitleInfoService.clear(movieFileId);
        List<SubtitleInfo> subtitleInfos = SubtitleInfo.create(videoInfoProbeResult, movieFile);
        subtitleInfoService.save(subtitleInfos);

        //生成电影文件对象
        movieFile.setWidth(videoInfo.getWidth());
        movieFile.setHeight(videoInfo.getHeight());
        try {
            movieFile.setResolution(((long) videoInfo.getHeight() * videoInfo.getWidth()));
        } catch (Exception e) {

        }
        if (!CollectionUtils.isEmpty(audioInfos)) {
            movieFile.setEncode(videoInfo.getCodec() + " / " + audioInfos.get(0).getCodec());
        }
        movieFile.setRuntime(videoInfo.getDurationInSeconds());
        movieFile.setMd5(FileUtils.quickGenerateUuid(movieFile.getFilePath()));
        movieFileService.updateById(movieFile);
    }

    @Override
    public void removeByMovieIdAndFilePath(Integer movieId, String filePath) {
        movieFileService.remove(new QueryWrapper<MovieFile>().eq("movie_id", movieId).eq("file_path", filePath));
    }

    @Override
    public MovieFile getByUuid(String uuid) {
        return movieFileService.getOne(new QueryWrapper<MovieFile>().eq("uuid", uuid));
    }

    @Override
    public byte[] getBytesByUuid(String uuid) {
        MovieFile movieFile = movieFileService.getByUuid(uuid);

        if (movieFile == null) {
            return null;
        }
        byte[] binaryData;

        if (!StringUtils.isEmpty(movieFile.getFilePath())) {
            binaryData = FileUtils.toBytes(movieFile.getFilePath());

        } else {
            Resource resource = resourceService.getByUuid(uuid);
            if (resource == null) {
                return null;
            }
            binaryData = Base64.decodeBase64(resource.getData());

        }
        return binaryData;
    }

    @Override
    public List<LibraryBaiduUploadCondition> getLibraryBaiduUploadCondition() {
        return getBaseMapper().getLibraryBaiduUploadCondition();
    }

    @Override
    public long getSumFileSizeByLibraryId(Integer libraryId) {
        return this.getBaseMapper().getSumFileSizeByLibraryId(libraryId);
    }

    @Override
    public Long getFileSizeOrUpdateFileSize(MovieFile movieFileItem) {
        if (movieFileItem.getFileSize() != null) {
            return movieFileItem.getFileSize();
        }
        File file = new File(movieFileItem.getFilePath());

        if (!file.exists()) {
            throw new RuntimeException("未找到该文件");
        }

        movieFileItem.setFileSize(file.length());

        LambdaUpdateWrapper<MovieFile> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(MovieFile::getId, movieFileItem.getId());
        wrapper.set(MovieFile::getFileSize, movieFileItem.getFileSize());

        movieFileService.update(wrapper);
        return movieFileItem.getFileSize();
    }

    /**
     * 生成并上传预览集合压缩包
     *
     * @param movieFileId 影片id
     */
    @Override
    public void generateAndUploadPreviewSetZip(Integer movieFileId, BaseTask.ProgressHandler progressHandler) {
        if (progressHandler == null) {
            progressHandler = new BaseTask.ProgressHandler();
        }

        MovieFile movieFile = movieFileService.getById(movieFileId);
        if (!(movieFile.getMovieFileType().isVideoType())) {
            return;
        }
        if (resourceBackupService.isBackup(movieFile.getId().toString(), BackupFileTypeEnum.PREVIEW_SET_ZIP.getType())) {
            return;
        }
        List<MoviePreview> moviePreviewList = moviePreviewService.selectByMovieFileIdAndRoleAndSource(movieFileId, MoviePreviewRoleEnum.PART, MoviePreviewSourceEnum.SYSTEM);
        List<ZipUtils.NodeVO> nodeVOList = new ArrayList<>();
        MoviePreview movieFileIdAndRole = moviePreviewService.getByMovieFileIdAndRole(movieFileId, MoviePreviewRoleEnum.PREVIEW);
        if (movieFileIdAndRole != null) {
            moviePreviewList.add(movieFileIdAndRole);
        }
        progressHandler.progress(0.05D, "查询影片文件");
        int count = 1;
        //预览图片
        for (MoviePreview moviePreview : moviePreviewList) {
            if (moviePreview.getRoleType() == MoviePreviewRoleEnum.PREVIEW) {
                continue;
            }
            Resource resource = resourceService.getByUuid(moviePreview.getUuid());
            if (resource == null || StringUtils.isEmpty(resource.getData())) {
                log.error("生成预览图失败");
                progressHandler.error("生成预览图失败");
                return;
            }

            ZipUtils.NodeVO nodeVO = new ZipUtils.NodeVO();

            byte[] bytes = FileUtils.toBytesFromBase64(resource.getData());
            nodeVO.setData(bytes);
            nodeVO.setFileName(moviePreview.getUuid());
            nodeVOList.add(nodeVO);
            progressHandler.progress((double) count++ / moviePreviewList.size(), "生成预览图");
        }
        // 添加内嵌的字幕文件
        List<SubtitleInfo> subtitleInfoList = subtitleInfoService.selectNestByMovieFileId(movieFileId);
        for (SubtitleInfo subtitleInfo : subtitleInfoList) {
            String format = subtitleInfo.getFormat();
            SubtitleTypeEnum sourceSubtitleType;
            switch (format) {
                case "ass":
                    sourceSubtitleType = SubtitleTypeEnum.ASS;
                    break;
                default:
                case "subrip":
                    sourceSubtitleType = SubtitleTypeEnum.SRT;
                    break;
            }
            String subtitleContent = ffmpegService.extractSubtitle(movieFileId, subtitleInfo.getIndex(), sourceSubtitleType);
            ZipUtils.NodeVO nodeVO = new ZipUtils.NodeVO();
            nodeVO.setData(subtitleContent.getBytes(StandardCharsets.UTF_8));
            nodeVO.setFileName(subtitleInfo.getIndex() + "." + sourceSubtitleType.tail);
            nodeVOList.add(nodeVO);
        }
        byte[] bytes = ZipUtils.simpleCompress(nodeVOList);
        //视频文件数据
        File tempFile = resourceService.getTempFile(movieFile.getLibraryId(), movieFile.getUuid(), ".pszip");
        FileUtils.write(bytes, tempFile);
        //不加密
//        PreUploadResponseVO preUploadResponseVO = baiDuYunService.preCreateFile(tempFile, BaiDuYunService.getBaiduCacheFilePath(tempFile.getName()), (data) -> data);
        baiDuYunService.upload(tempFile, movieFile.getId().toString(), BackupFileTypeEnum.PREVIEW_SET_ZIP.getType(), null, progressHandler);
//        LambdaUpdateWrapper<MovieFile> updateMovieFile = new LambdaUpdateWrapper<>();
//        updateMovieFile.eq(MovieFile::getId, movieFileId);
//        updateMovieFile.set(MovieFile::getBaiduyunPreviewFsId, upload.getBackupFileId());
//        updateMovieFile.set(MovieFile::getBaiduyunPreviewSetPath, upload.getBackupFilePath());
//        movieFileService.update(updateMovieFile);
    }

    /**
     * 生成并上传预览视频集合压缩包
     *
     * @param movieFileId 影片id
     */
    @Override
    public void generateAndUploadPreviewVideoSetZip(Integer movieFileId, BaseTask.ProgressHandler progressHandler) {
        if (progressHandler == null) {
            progressHandler = new BaseTask.ProgressHandler();
        }

        MovieFile movieFile = movieFileService.getById(movieFileId);
        if (!(movieFile.getMovieFileType().isVideoType())) {
            progressHandler.error("文件不存在");
            return;
        }

        if (resourceBackupService.isBackup(movieFile.getId().toString(), BackupFileTypeEnum.PREVIEW_VIDEO_SET_ZIP.getType())) {
            progressHandler.error("文件不存在");
            return;
        }
        List<MoviePreview> moviePreviewList = moviePreviewService.selectByMovieFileIdAndRole(movieFileId, MoviePreviewRoleEnum.PART);
        List<ZipUtils.NodeVO> nodeVOList = new ArrayList<>();
        MoviePreview movieFileIdAndRole = moviePreviewService.getByMovieFileIdAndRole(movieFileId, MoviePreviewRoleEnum.PREVIEW);
        if (movieFileIdAndRole != null) {
            moviePreviewList.add(movieFileIdAndRole);
        }
        progressHandler.progress(0.05d, "查询影片文件");
        int count = 1;
        //预览图片

        for (MoviePreview moviePreview : moviePreviewList) {
            Resource resource = resourceService.getByUuid(moviePreview.getGifUuid());
            if (resource == null || StringUtils.isEmpty(resource.getData())) {
                log.error("生成预览视频失败:{}", movieFile.getFileName());
                progressHandler.error("生成预览视频失败");
                return;
            }

            ZipUtils.NodeVO nodeVO = new ZipUtils.NodeVO();

            byte[] bytes = FileUtils.toBytesFromBase64(resource.getData());
            nodeVO.setData(bytes);
            nodeVO.setFileName(moviePreview.getGifUuid());
            nodeVOList.add(nodeVO);
            progressHandler.progress((double) count / moviePreviewList.size(), "生成预览视频:%s/%s".formatted(count, moviePreviewList.size()));
            count++;
        }
        // 添加内嵌的字幕文件
        byte[] bytes = ZipUtils.simpleCompress(nodeVOList);
        //视频文件数据
        File tempFile = resourceService.getTempFile(movieFile.getLibraryId(), movieFile.getUuid(), ".psvzip");
        FileUtils.write(bytes, tempFile);
        //不加密
//        PreUploadResponseVO preUploadResponseVO = baiDuYunService.preCreateFile(tempFile, BaiDuYunService.getBaiduCacheFilePath(tempFile.getName()), (data) -> data);
        baiDuYunService.upload(tempFile, movieFile.getId().toString(), BackupFileTypeEnum.PREVIEW_VIDEO_SET_ZIP.getType(), null, progressHandler);
//        LambdaUpdateWrapper<MovieFile> updateMovieFile = new LambdaUpdateWrapper<>();
//        updateMovieFile.eq(MovieFile::getId, movieFileId);
//        updateMovieFile.set(MovieFile::getBaiduyunPreviewVideoFsId, upload.getBackupFileId());
//        updateMovieFile.set(MovieFile::getBaiduyunPreviewVideoSetPath, upload.getBackupFilePath());
//        movieFileService.update(updateMovieFile);

    }

    @Override
    public void handleMoveNetworkFile(MovieFile movieFile) {
        if (!Objects.equals(movieFile.getDownloaded(), 1)) {
            return;
        }
        try {
            if (Objects.equals(movieFile.getSource(), MovieFileSourceEnum.NETWORK.getType())) {
                Resource resource = resourceService.getByUuid(movieFile.getUuid());
                byte[] data = Base64.decodeBase64(resource.getData());
                File newFile = new File(movieFile.getFilePath());
                FileUtils.mkdirParentFile(newFile);
                try (FileOutputStream fileInputStream = new FileOutputStream(newFile)) {
                    IOUtils.write(data, fileInputStream);
                } catch (Exception e) {
                    log.error("error is ", e);
                }
                movieFile.setFileSize((long) data.length);
                resource.setFilePath(movieFile.getFilePath());
                resource.setData("");
                resource.setType(ResourceTypeEnum.LOCAL.getType());
                resourceService.updateById(resource);

            }
        } catch (Exception e) {
            log.error("error is ", e);
        }
    }

    @Override
    public void handleMoveUploadFile(MovieFile movieFile) {
        try {
            if (Objects.equals(movieFile.getSource(), MovieFileSourceEnum.UPLOAD.getType())) {
                Resource resource = resourceService.getByUuid(movieFile.getUuid());
                byte[] data = Base64.decodeBase64(resource.getData());
                File newFile = new File(movieFile.getFilePath());
                FileUtils.mkdirParentFile(newFile);
                try (FileOutputStream fileInputStream = new FileOutputStream(newFile)) {
                    IOUtils.write(data, fileInputStream);
                } catch (Exception e) {
                    log.error("error is ", e);
                }
                movieFile.setFileSize((long) data.length);
                resource.setFilePath(movieFile.getFilePath());
                resource.setData("");
                resource.setType(ResourceTypeEnum.LOCAL.getType());
                resourceService.updateById(resource);

            }
        } catch (Exception e) {
            log.error("error is ", e);
        }
    }

    @Override
    public void setNewTvFileName(MovieFile movieFile, File parentFile, Integer index) {
        Tv tv = tvService.getById(movieFile.getTvId());

        String indexStr = index > 1 ? " - " + index : "";

        File tvFile = new File(parentFile, FileUtils.getCanSaveFileName(tv.getTitle()));
        String newFileName = "";
        File movieFilePathFile = tvFile;
        if (movieFile.getTvId() != null) {
            if (movieFile.getTvSeasonId() != null) {
                TvSeason tvSeason = tvSeasonService.getById(movieFile.getTvSeasonId());
                movieFilePathFile = new File(tvFile, FileUtils.getCanSaveFileName("Season " + StringUtils.leftPad(tvSeason.getNumber() + "", 2, "0")));
                if (movieFile.getTvEpisodeId() != null) {
                    //Tv episode 的文件
                    TvEpisode tvEpisode = tvEpisodeService.getById(movieFile.getTvEpisodeId());
                    if (tvEpisode.getNumber() != null) {
                        String eNumber = "S" + StringUtils.leftPad(tvSeason.getNumber() + "", 2, "0") + "E" + StringUtils.leftPad(tvEpisode.getNumber() + "", 2, "0");

                        switch (movieFile.getMovieFileType()) {
                            case VIDEO, MOVIE_IMAGE ->
                                    newFileName = StringUtils.trim(StringUtils.substring(tv.getTitle(), 0, 30)) + " - " + eNumber + " - " + StringUtils.trim(StringUtils.substring(tvEpisode.getTitle(), 0, 30));
                            case BACKGROUND ->
                                    newFileName = StringUtils.trim(StringUtils.substring(tv.getTitle(), 0, 30)) + " - " + eNumber + " - " + StringUtils.trim(StringUtils.substring(tvEpisode.getTitle(), 0, 30)) + " - background";
                            default -> newFileName = FileUtils.getPrefixName(movieFile.getFileName());
                        }
                    } else {
                        newFileName = FileUtils.getPrefixName(movieFile.getFileName());
                    }


                } else {
                    //Tv season 的文件
                    switch (movieFile.getMovieFileType()) {
                        case POSTER -> newFileName = "poster";
                        case BACKGROUND -> newFileName = "background";
                        default -> newFileName = FileUtils.getPrefixName(movieFile.getFileName());
                    }

                }
            } else {
                //TV 的文件
                switch (movieFile.getMovieFileType()) {
                    case POSTER -> newFileName = "poster";
                    case BACKGROUND -> newFileName = "background";
                    default -> newFileName = FileUtils.getPrefixName(movieFile.getFileName());
                }

            }
        } else {
            throw new ServiceException("未找到该电视剧");
        }
        //后缀
        String suffixName = FileUtils.getSuffixName(movieFile.getOldFilePath() != null ? movieFile.getOldFilePath() : movieFile.getFilePath() != null ? movieFile.getFilePath() : movieFile.getUrl());

        newFileName = newFileName + indexStr + suffixName;


        //新位置
        File newFile = new File(movieFilePathFile, FileUtils.getCanSaveFileName(newFileName));

        movieFile.setFilePath(newFile.getAbsolutePath());
        movieFile.setParentFilePath(newFile.getParentFile().getAbsolutePath());
        movieFile.setFileName(newFile.getName());
    }

    @Override
    public String getNewMovieFileName(MovieFile movieFile, String fileName, Integer index) {
        //TODO 添加canSave
        String tail = "";
        String indexStr = index > 1 ? "-" + index : "";
        switch (movieFile.getMovieFileType()) {
//            case POSTER -> tail = "-poster";
//            case JACKET_IMG -> tail = "-jacket";
            case JACKET_IMG -> tail = "-fanart";
//            case BACKGROUND -> tail = "-background";
            case BACKGROUND -> tail = "-fanart";
            case FANART -> tail = "-fanart";
            case BANNER -> tail = "-banner";
            case DISC -> tail = "-disc";
            case KEYART -> tail = "-keyart";
            case THUMB -> tail = "-thumb";
            case CLEAR_LOGO -> tail = "-clearlogo";
            case LOGO -> tail = "-logo";
            case MOVIE_IMAGE -> tail = "-image";
            case VIDEO_OTHER -> tail = "-other";
            case VIDEO_INTERVIEW -> tail = "-interview";
            case SUBTITLE -> {
                SubtitleInfo subtitle = subtitleInfoService.getByMovieFileId(movieFile.getId());
                if (subtitle != null) {
                    tail = "-" + subtitle.getLanguage();
                }
            }
        }

        String suffixName = FileUtils.getSuffixName(movieFile.getOldFilePath() != null ? movieFile.getOldFilePath() : movieFile.getFilePath() != null ? movieFile.getFilePath() : movieFile.getUrl() != null ? movieFile.getUrl() : movieFile.getFileName());

        return StringUtils.trim(StringUtils.substring(fileName, 0, 60)) + tail + indexStr + suffixName;


    }

    @Override
    public List<MovieFile> selectNewFileByTvId(Integer tvId) {
        return movieFileService.list(new QueryWrapper<MovieFile>().eq("tv_id", tvId).eq("is_new", 1));
    }

    @Override
    public void handleMoveLocalFile(MovieFile movieFile) {
        if (StringUtils.equals(movieFile.getFileName(), movieFile.getOldFilePath())) {
            return;
        }
        File newFile = new File(movieFile.getFilePath());
        File oldFile = new File(movieFile.getTempFilePath());
        //如果文件不存在并且已上传百度云，则跳过
        if (!oldFile.exists() && resourceBackupService.isBackup(movieFile.getUuid(), BackupFileTypeEnum.MOVIE_FILE.getType())) {
            return;
        }

        FileUtils.mkdirParentFile(newFile);
        boolean flag = oldFile.renameTo(newFile);
        if (!flag) {
            log.error("移动文件发生异常{} to{}", oldFile.getAbsolutePath(), newFile.getAbsolutePath());
            log.error("移动回原位置{} to{}", oldFile.getAbsolutePath(), movieFile.getOldFilePath());
            if (new File(movieFile.getOldFilePath()).exists()) {
                return;
            }

            oldFile.renameTo(new File(movieFile.getOldFilePath()));
            File toOriginFile = new File(movieFile.getOldFilePath());

            movieFile.setFilePath(toOriginFile.getAbsolutePath());
            movieFile.setParentFilePath(toOriginFile.getParentFile().getAbsolutePath());
            movieFile.setFileName(toOriginFile.getName());
            movieFileService.updateById(movieFile);
        }
    }


    /**
     * ready file byte by byte.
     *
     * @param movieFile MovieFile.
     * @param start     long.
     * @param end       long.
     * @return byte array.
     * @throws IOException exception.
     */
    public byte[] readByteRange(MovieFile movieFile, long start, long end) throws IOException {
        File file = new File(movieFile.getFilePath());
        if (!file.exists() && !resourceBackupService.isBackup(movieFile.getUuid(), BackupFileTypeEnum.MOVIE_FILE.getType())) {
            throw new RuntimeException("未找到该文件");
        }
        if (file.exists()) {
            try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
                raf.seek(start);
                byte[] result = new byte[(int) (end - start) + 1];
                raf.read(result);
                return result;
            }
        } else {
            //从百度云获取
            return baiDuYunService.getFileBytes(movieFile.getUuid(), BackupFileTypeEnum.MOVIE_FILE.getType(), start, end);
        }
    }

    /**
     * 通过输入流一部分一部分读。防止爆内存
     *
     * @param os        输出流.
     * @param movieFile MovieFile.
     * @param start     long.
     * @param end       long.
     * @throws IOException exception.
     */
    public void readByteRange(OutputStream os, MovieFile movieFile, long start, long end) throws IOException {
        File file = new File(movieFile.getFilePath());

        if (!file.exists() && !resourceBackupService.isBackup(movieFile.getUuid(), BackupFileTypeEnum.MOVIE_FILE.getType())) {
            throw new RuntimeException("未找到该文件");
        }
        if (file.exists()) {
            FileUtils.copy(file, os, start, end);
        } else {
            //从百度云获取
//            //全部获取
//            try (InputStream is = baiDuYunService.getFileInputStream(
//                    movieFile.getBdFsId(),
//                    start,
//                    end,
//                    libraryService.getDataDecrypt(movieFile.getLibraryId()))
//            ) {
//                IOUtils.copy(is, os);
//            }

            //获取到多少就写入多少
            baiDuYunService.getFileInputStreamWriteOutputStream(movieFile.getUuid(), BackupFileTypeEnum.MOVIE_FILE.getType(), start, end, os);
        }
    }


}
