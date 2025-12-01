package com.qihong.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.qihong.annotations.ModifyData;
import com.qihong.exception.ServiceException;
import com.qihong.model.entity.*;
import com.qihong.model.enums.BackupFileTypeEnum;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.model.enums.UserEntityTypeEnum;
import com.qihong.model.vo.*;
import com.qihong.service.*;
import com.qihong.service.impl.MovieFileCreatorService;
import com.qihong.utils.FileUtils;
import com.qihong.utils.SimilarityUtils;
import com.qihong.utils.ValidateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/movie/file")
@Slf4j
public class MovieFileController extends BaseController {

    @Autowired
    private IMovieService movieService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private MovieFileCreatorService movieFileCreatorService;

    @Autowired
    private IUserEntityService userEntityService;

    @Autowired
    private ITvEpisodeService tvEpisodeService;

    @Autowired
    private IResourceBackupService resourceBackupService;

    @Autowired
    private ITvService tvService;

    @Autowired
    private IConfigService configService;

    @Autowired
    private IVideoInfoService videoInfoService;

    @Autowired
    private IAudioInfoService audioInfoService;

    @Autowired
    private ISubtitleInfoService subtitleInfoService;

    @Autowired
    private MovieController movieController;

    @Autowired
    private TvEpisodeController tvEpisodeController;

    @Autowired
    private CartoonController cartoonController;

    /**
     * 绑定
     */
    @PostMapping("bind")
    @ModifyData
    public Result<Void> bind(@RequestBody @Validated MovieFileBindRequestVO movieFileBindRequestVO) {
        MovieFile movieFile = movieFileService.getById(movieFileBindRequestVO.getMovieFileId());
        if (movieFile == null) {
            return success();
        }
        movieFileService.bind(movieFileBindRequestVO);
        return success();
    }

    /**
     * 解绑
     */
    @ModifyData
    @PostMapping("unbind/{id}")
    public Result<Void> unbind(@PathVariable("id") Integer movieFileId) {

        MovieFile movieFile = movieFileService.getById(movieFileId);

        if (movieFile == null) {
            return success();
        }
        movieFileService.unbind(movieFileId);
        movieService.clearCache(movieFile.getMovieId());
        return success();
    }

    /**
     * 上传
     */
    @ModifyData
    @PostMapping("upload")
    public Result<Void> upload(@RequestParam("file") MultipartFile file, Integer movieId, Integer tvId, Integer tvSeasonId, Integer tvEpisodeId, String fileName) {
        if (movieId != null) {

            Movie movie = movieService.getById(movieId);
            File destFile = new File(movie.getParentFilePath(), fileName);


            if (destFile.exists()) {
                destFile = new File(movie.getParentFilePath(), "upload-" + fileName);
            }
            FileUtils.mkdirDirectory(destFile);
            try {
                file.transferTo(destFile);
                MovieFile movieFile = movieFileCreatorService.newLocalMovieFile(movieId, destFile, movie.getLibraryId());
                movieFile.setMovieId(movieId);
                movieFileService.updateById(movieFile);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else if (tvId != null) {
            Tv tv = tvService.getById(tvId);
            File destFile = new File(tv.getParentFilePath(), fileName);


            if (destFile.exists()) {
                destFile = new File(tv.getParentFilePath(), "upload-" + fileName);
            }
            FileUtils.mkdirDirectory(destFile);
            try {
                file.transferTo(destFile);
                MovieFile movieFile = movieFileCreatorService.newLocalTvFile(tv.getLibraryId(), destFile);
                movieFile.setTvId(tvId);
                movieFileService.updateById(movieFile);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }


        return success();
    }


    /**
     * 同级目录下其他文件
     */
    @PostMapping("directory/{type}/{id}")
    public Result<List<MovieFileShowVO>> directoryOther(@PathVariable("type") String type, @PathVariable("id") Integer id) {
        switch (type) {
            case "movie" -> {
                Movie movie = movieService.getById(id);
                List<MovieFile> movieFileList = movieFileService.selectByLibraryIdAndParentFilePath(movie.getLibraryId(), movie.getParentFilePath());

                List<MovieFile> movieFiles = movieFileService.selectByMovieId(id);

                List<MovieFile> finalMovieFileList = movieFileList;
                movieFileList.addAll(movieFiles.stream().filter(v -> {
                    for (MovieFile movieFile : finalMovieFileList) {
                        if (Objects.equals(v.getId(), movieFile.getId())) {
                            return false;
                        }
                    }
                    return true;
                }).toList());
                movieFileList = movieFileList.stream()
                        .peek(v -> {
                            if (StringUtils.isEmpty(v.getFilePath())) {
                                v.setSimilarity(0.0);
                                return;
                            }
                            double similarity = SimilarityUtils.similarity(new File(v.getFilePath()).getName(), movie.getTitle());
                            if (v.getMovieId() == null) {
                                similarity += 1;
                            }
                            v.setSimilarity(similarity);
                        }).collect(Collectors.toList());
                movieFileList.sort(Comparator.comparing(MovieFile::getSimilarity).reversed());

                List<String> uuIdlist = movieFileList.stream().map(MovieFile::getUuid).toList();


                List<ResourceBackup> list = resourceBackupService.list(new QueryWrapper<ResourceBackup>().in("uuid", uuIdlist).eq("file_type", BackupFileTypeEnum.MOVIE_FILE.getType()));


                return success(movieFileList.stream().map(MovieFileShowVO::from)
                        .peek(v -> {
                            v.setIsBackup(false);
                            list.stream().filter(vv -> StringUtils.equalsIgnoreCase(vv.getUuid(), v.getUuid())).findFirst().ifPresent(vv -> {
//                                if (Objects.equals(vv.getUploadStatus(), BackupStatusEnum.BACKUP_SUCCESS.getType())) {
                                if (vv.isBackuped()) {
                                    v.setIsBackup(true);
                                }
                            });
                        })
                        .toList());
            }
            case "tvEpisode" -> {
                TvEpisode tvEpisode = tvEpisodeService.getById(id);
                List<MovieFile> movieFileList = movieFileService.selectByLibraryIdAndParentFilePath(tvEpisode.getLibraryId(), tvEpisode.getParentFilePath());

                List<MovieFile> movieFiles = movieFileService.selectByTvEpisodeId(id);

                List<MovieFile> finalMovieFileList = movieFileList;
                movieFileList.addAll(movieFiles.stream().filter(v -> {
                    for (MovieFile movieFile : finalMovieFileList) {
                        if (Objects.equals(v.getId(), movieFile.getId())) {
                            return false;
                        }
                    }
                    return true;
                }).toList());
                movieFileList = movieFileList.stream()
                        .peek(v -> {
                            if (StringUtils.isEmpty(v.getFilePath())) {
                                v.setSimilarity(0.0);
                                return;
                            }
                            double similarity = SimilarityUtils.similarity(new File(v.getFilePath()).getName(), tvEpisode.getTitle());
                            if (v.getMovieId() == null) {
                                similarity += 1;
                            }
                            v.setSimilarity(similarity);
                        }).collect(Collectors.toList());
                movieFileList.sort(Comparator.comparing(MovieFile::getSimilarity).reversed());
                List<String> uuIdlist = movieFileList.stream().map(MovieFile::getUuid).toList();
                List<ResourceBackup> list = resourceBackupService.list(new QueryWrapper<ResourceBackup>().in("uuid", uuIdlist).eq("file_type", BackupFileTypeEnum.MOVIE_FILE.getType()));

                return success(movieFileList.stream().map(MovieFileShowVO::from).peek(v -> {
                    v.setIsBackup(false);
                    list.stream().filter(vv -> StringUtils.equalsIgnoreCase(vv.getUuid(), v.getUuid())).findFirst().ifPresent(vv -> {
                        if (vv.isBackuped()) {
                            v.setIsBackup(true);
                        }
                    });
                }).toList());
            }
            default -> throw new RuntimeException("未知的类型");
        }

    }

    /**
     * 电视剧的所有文件
     */
    @PostMapping("tv/{id}")
    public Result<List<MovieFileShowVO>> tvFile(@PathVariable("id") Integer tvId) {
        Movie movie = movieService.getById(tvId);

        List<MovieFile> movieFileList = movieFileService.selectByTvId(tvId);
        movieFileList = movieFileList.stream()
                .peek(v -> {
                    if (StringUtils.isEmpty(v.getFilePath())) {
                        v.setSimilarity(0.0);
                        return;
                    }
                    double similarity = SimilarityUtils.similarity(new File(v.getFilePath()).getName(), movie.getTitle());
                    if (v.getMovieId() == null) {
                        similarity += 1;
                    }
                    v.setSimilarity(similarity);
                }).collect(Collectors.toList());
        movieFileList.sort(Comparator.comparing(MovieFile::getSimilarity).reversed());
        return success(movieFileList.stream().map(MovieFileShowVO::from).toList());
    }


    @PostMapping("parent/info/{movieFileId}")
    public Result<?> movieFileParentInfo(@PathVariable Integer movieFileId) {
        MovieFile movieFile = movieFileService.getById(movieFileId);
        if (movieFile.getMovieId() != null) {
            MovieInfoRequestVO movieInfoRequestVO = new MovieInfoRequestVO();
            movieInfoRequestVO.setNeedInfo(true);
            movieInfoRequestVO.setMovieFileId(movieFileId);
            movieInfoRequestVO.setNeedPreview(true);
            return movieController.info(movieFile.getMovieId(), movieInfoRequestVO);
        } else if (movieFile.getTvId() != null) {
            TvEpisodeInfoRequestVO tvEpisodeInfoRequestVO = new TvEpisodeInfoRequestVO();
            tvEpisodeInfoRequestVO.setNeedInfo(true);
            tvEpisodeInfoRequestVO.setNeedPreview(true);
            return tvEpisodeController.info(movieFile.getTvEpisodeId(), tvEpisodeInfoRequestVO);
        } else if (movieFile.getCartoonId() != null) {
            CartoonInfoRequestVO cartoonInfoRequestVO = new CartoonInfoRequestVO();
            cartoonInfoRequestVO.setNeedInfo(true);
            cartoonInfoRequestVO.setNeedPreview(true);
            return cartoonController.info(movieFile.getCartoonId(), cartoonInfoRequestVO);
        }
        throw new ServiceException("未知的文件");
    }

    /**
     * 获取影片文件 video audio subtitle信息
     *
     * @param movieId 影片id
     */
    @PostMapping("info/movie/{movieId}")
    public Result<List<MovieFileInfoResponseVO>> movieFileInfo(@PathVariable Integer movieId) {
        List<MovieFile> movieFileList = movieFileService.selectByMovieId(movieId);

        for (MovieFile movieFile : movieFileList) {
            switch (movieFile.getMovieFileTypeEnum()) {
                case VIDEO -> {
                    movieFile.setVideoInfo(videoInfoService.getByMovieFileId(movieFile.getId()));
                    movieFile.setAudioInfoList(audioInfoService.selectByMovieFileId(movieFile.getId()));
                    movieFile.setSubtitleInfoList(subtitleInfoService.selectByMovieFileId(movieFile.getId()));
                }
                case SUBTITLE ->
                        movieFile.setSubtitleInfoList(subtitleInfoService.selectByMovieFileId(movieFile.getId()));
            }
        }
        return Result.success(movieFileList.stream().map(MovieFileInfoResponseVO::from).collect(Collectors.toList()));
    }

    /**
     * 获取影片文件 video audio subtitle信息
     *
     * @param tvId 电视剧id
     */
    @PostMapping("info/tv/{tvId}")
    public Result<List<MovieFileInfoResponseVO>> tvFileInfo(@PathVariable Integer tvId) {
        List<MovieFile> movieFileList = movieFileService.selectByTvId(tvId);

        for (MovieFile movieFile : movieFileList) {
            switch (movieFile.getMovieFileTypeEnum()) {
                case VIDEO -> {
                    movieFile.setVideoInfo(videoInfoService.getByMovieFileId(movieFile.getId()));
                    movieFile.setAudioInfoList(audioInfoService.selectByMovieFileId(movieFile.getId()));
                    movieFile.setSubtitleInfoList(subtitleInfoService.selectByMovieFileId(movieFile.getId()));
                }
                case SUBTITLE ->
                        movieFile.setSubtitleInfoList(subtitleInfoService.selectByMovieFileId(movieFile.getId()));
            }
        }
        return Result.success(movieFileList.stream().map(MovieFileInfoResponseVO::from).collect(Collectors.toList()));
    }

    /**
     * 获取影片文件 video audio subtitle信息
     *
     * @param tvSeasonId 电视剧id
     */
    @PostMapping("info/tvSeason/{tvSeasonId}")
    public Result<List<MovieFileInfoResponseVO>> tvSeasonFileInfo(@PathVariable Integer tvSeasonId) {
        List<MovieFile> movieFileList = movieFileService.selectByTvSeasonId(tvSeasonId);

        for (MovieFile movieFile : movieFileList) {
            switch (movieFile.getMovieFileTypeEnum()) {
                case VIDEO -> {
                    movieFile.setVideoInfo(videoInfoService.getByMovieFileId(movieFile.getId()));
                    movieFile.setAudioInfoList(audioInfoService.selectByMovieFileId(movieFile.getId()));
                    movieFile.setSubtitleInfoList(subtitleInfoService.selectByMovieFileId(movieFile.getId()));
                }
                case SUBTITLE ->
                        movieFile.setSubtitleInfoList(subtitleInfoService.selectByMovieFileId(movieFile.getId()));
            }
        }
        return Result.success(movieFileList.stream().map(MovieFileInfoResponseVO::from).collect(Collectors.toList()));
    }


    /**
     * 获取影片文件 video audio subtitle信息
     *
     * @param movieFileId 影片文件id
     */
    @PostMapping("info/movie/file/{movieFileId}")
    public Result<List<MovieFileInfoResponseVO>> videoInfo(@PathVariable Integer movieFileId) {
        MovieFile movieFile = movieFileService.getById(movieFileId);

        movieFile.setVideoInfo(videoInfoService.getByMovieFileId(movieFile.getId()));
        movieFile.setAudioInfoList(audioInfoService.selectByMovieFileId(movieFile.getId()));
        movieFile.setSubtitleInfoList(subtitleInfoService.selectByMovieFileId(movieFile.getId()));

        return Result.success(Collections.singletonList(MovieFileInfoResponseVO.from(movieFile)));
    }

    /**
     * 修改影片文件类型
     *
     * @param movieFileId 影片id
     * @param type        指定类型
     */
    @PostMapping("{movieFileId}/type/to/{type}")
    public Result<Void> fileInfo(@PathVariable Integer movieFileId, @PathVariable Integer type) {

        MovieFile movieFile = movieFileService.getById(movieFileId);
        ValidateUtils.notNull(movieFile, "未知的文件");

        MovieFileTypeEnum parse = MovieFileTypeEnum.parse(type);
        ValidateUtils.notNull(parse, "未知的文件leix");
        movieFile.setType(type);


        movieFileService.updateById(movieFile);

        return success();
    }

    /**
     * 添加字幕
     */
    @ModifyData
    @PostMapping("addSubtitle")
    public Result<Integer> addSubtitle(@RequestBody @Validated MovieFileAddSubtitleRequestVO movieFileAddSubtitleRequestVO) {

        if (!FileUtils.isSubtitle(new File(movieFileAddSubtitleRequestVO.getFileName()))) {
            throw new RuntimeException("不是字幕文件");
        }

        MovieFile movieFile = movieFileService.addSubtitle(movieFileAddSubtitleRequestVO);
        SubtitleInfo subtitleInfo = subtitleInfoService.getByMovieFileId(movieFile.getId());
        return success(subtitleInfo.getId());
    }

    /**
     * 删除字幕
     */
    @ModifyData
    @PostMapping("deleteSubtitle")
    public Result<Void> deleteSubtitle(@RequestBody @Validated MovieFileDeleteSubtitleRequestVO movieFileDeleteSubtitleRequestVO) {
        movieFileService.deleteSubtitle(movieFileDeleteSubtitleRequestVO);
        return success();
    }

    /**
     * 最近播放数据（用于直接跳转播放
     */
    @PostMapping("lastPlayInfo/{movieFileId}")
    public Result<LastPlayInfoResponseVO> lastPlayInfo(@PathVariable Integer movieFileId) {
        MovieFile movieFile = movieFileService.getById(movieFileId);
        UserEntity userEntity = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(movieFile.getLibraryId(), UserEntityTypeEnum.MOVIE_FILE, movieFile.getId(), this.getUserId());
        LastPlayInfoResponseVO lastPlayInfoResponseVO = new LastPlayInfoResponseVO();
        lastPlayInfoResponseVO.setMovieFileId(movieFile.getId());
        VideoInfo videoInfo = videoInfoService.getByMovieFileId(movieFile.getId());
        if (videoInfo == null) {
            movieFileService.updateFileInfo(movieFileId);
            videoInfo = videoInfoService.getByMovieFileId(movieFile.getId());
        }


        lastPlayInfoResponseVO.setWidth(videoInfo.getWidth());
        lastPlayInfoResponseVO.setHeight(videoInfo.getHeight());
        lastPlayInfoResponseVO.setDuration(videoInfo.getDurationInSeconds());
        lastPlayInfoResponseVO.setTime(userEntity.getLastViewPoint());
        return success(lastPlayInfoResponseVO);
    }
}
