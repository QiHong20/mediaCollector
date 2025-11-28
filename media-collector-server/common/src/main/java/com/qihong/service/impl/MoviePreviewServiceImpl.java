package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.common.task.FfmpegTask;
import com.qihong.model.entity.*;
import com.qihong.model.enums.*;
import com.qihong.model.mapper.MoviePreviewMapper;
import com.qihong.model.vo.CreateMoviePreviewRequestVO;
import com.qihong.model.vo.DeleteMoviePreviewRequestVO;
import com.qihong.model.vo.MoviePreviewVO;
import com.qihong.service.*;
import com.qihong.utils.FileUtils;
import com.qihong.utils.UuidUtils;
import com.qihong.utils.ValidateUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @author qihong
 */
@Service
public class MoviePreviewServiceImpl extends ServiceImpl<MoviePreviewMapper, MoviePreview> implements IMoviePreviewService {

    @Autowired
    private IMoviePreviewService moviePreviewService;

    @Autowired
    private ITvEpisodeService tvEpisodeService;

    @Autowired
    private IMovieFileService movieFileService;


    @Autowired
    private IVideoInfoService videoInfoService;

    @Autowired
    private IAudioInfoService audioInfoService;
    @Value("${server.port}")
    private Integer serverPort;

    @Autowired
    private IMovieService movieService;

    @Autowired
    private FfmpegService ffmpegService;

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private IUserFavoriteService userFavoriteService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private IConfigService configService;


    @Value("${preview.image.height}")
    private Integer previewImageHeight;


    @Value("${preview.gif.duration}")
    private Double previewGifDuration;


    @Value("${preview.gif.part.count}")
    private Integer previewGifPartCount;


    @Override
    public List<MoviePreview> selectByMovieId(Integer movieId) {
        return moviePreviewService.list(new QueryWrapper<MoviePreview>().eq("movie_id", movieId));
    }

    @Override
    public long countByMovieFileId(Integer movieFileId) {
        return moviePreviewService.count(new QueryWrapper<MoviePreview>().eq("movie_file_id", movieFileId));
    }

    @Override
    public List<MoviePreview> selectByTvId(Integer tvId) {
        return moviePreviewService.list(new QueryWrapper<MoviePreview>().eq("tv_id", tvId));
    }

    @Override
    public boolean saveBatch(Collection<MoviePreview> entityList, int batchSize) {
        getBaseMapper().insertBatchSomeColumn(entityList);
        return true;
    }

    @Override
    public MoviePreview getByUuidOrGifUuid(String uuid) {
        MoviePreview byUuid = getByUuid(uuid);
        if (byUuid != null) {
            byUuid.setMoviePreviewType(MoviePreviewTypeEnum.IMAGE);
            return byUuid;
        }
        byUuid = getByGifUuid(uuid);
        if (byUuid != null) {
            byUuid.setMoviePreviewType(MoviePreviewTypeEnum.VIDEO);
            return byUuid;
        }

        return null;
    }

    @Override
    @Transactional
    public void init(Integer movieId, Integer movieFileId) {
        List<MoviePreview> moviePreviewList = moviePreviewService.selectByMovieFileIdAndRole(movieFileId, MoviePreviewRoleEnum.PREVIEW);
        if (moviePreviewService.countByMovieFileId(movieFileId) > 0) {
            return;
        }
        if (CollectionUtils.isEmpty(moviePreviewList)) {
            //预览图记录
            MoviePreview moviePreview = new MoviePreview();
            if (movieId != null) {
                moviePreview.setMovieId(movieId);
            }

            moviePreview.setSource(MoviePreviewSourceEnum.SYSTEM.getType());
            moviePreview.setMovieFileId(movieFileId);
            moviePreview.setRole(MoviePreviewRoleEnum.PREVIEW.getType());
            moviePreviewService.save(moviePreview);

            Resource resource = Resource.newResource(ResourceSourceTypeEnum.MOVIE_PREVIEW, moviePreview.getUuid(), null);
            resourceService.save(resource);

            Resource gifResource = Resource.newResource(ResourceSourceTypeEnum.MOVIE_PREVIEW, moviePreview.getGifUuid(), null);
            resourceService.save(gifResource);

        }

        VideoInfo videoInfo = videoInfoService.getByMovieFileId(movieFileId);
        if (videoInfo == null) {
            log.error("异常，未找到videoInfo ");
            return;
        }
        List<MoviePreview> list = new ArrayList<>();
        List<Resource> resourceList = new ArrayList<>();

        double unit = (videoInfo.getDurationInSeconds().intValue() / (double) 10);
        for (int i = 0; i < 9; i++) {

            Double startSecond = unit * (i + 1);
            String stringUuid = UuidUtils.getStringUuid();
            String gifUuid = UuidUtils.getStringUuid();

            MoviePreview moviePreview = new MoviePreview();
            moviePreview.setMovieId(movieId);
            moviePreview.setSource(MoviePreviewSourceEnum.SYSTEM.getType());
            moviePreview.setMovieFileId(movieFileId);
            moviePreview.setWidth(videoInfo.getWidth());
            moviePreview.setHeight(videoInfo.getHeight());
            moviePreview.setRole(MoviePreviewRoleEnum.PART.getType());
            moviePreview.setStartTime(startSecond);
            moviePreview.setDuration(10d);
            moviePreview.setUuid(stringUuid);
            moviePreview.setGifUuid(gifUuid);
            list.add(moviePreview);
            resourceList.add(Resource.newResource(ResourceSourceTypeEnum.MOVIE_PREVIEW, moviePreview.getUuid(), null));
            resourceList.add(Resource.newResource(ResourceSourceTypeEnum.MOVIE_PREVIEW, moviePreview.getGifUuid(), null));
        }
        moviePreviewService.saveBatch(list);
        resourceService.saveBatch(resourceList);
    }

    @Override
    @Transactional
    public void init(Integer movieFileId) {
        MovieFile movieFile = movieFileService.getById(movieFileId);

        if (movieFile.getMovieId() != null) {

            moviePreviewService.init(movieFile.getMovieId(), movieFileId);
        } else {
            moviePreviewService.init(null, movieFileId);

        }


    }


    @Override
    public List<MoviePreview> selectByMovieFileIdAndRole(Integer movieFileId, MoviePreviewRoleEnum role) {
        QueryWrapper<MoviePreview> moviePreviewQueryWrapper = new QueryWrapper<>();
        moviePreviewQueryWrapper.eq("movie_file_id", movieFileId);
        moviePreviewQueryWrapper.eq("role", role.getType());
        moviePreviewQueryWrapper.orderByAsc("start_time");
        return moviePreviewService.list(moviePreviewQueryWrapper);
    }

    @Override
    public List<MoviePreview> selectList(MoviePreviewVO moviePreviewVO) {
        QueryWrapper<MoviePreview> moviePreviewQueryWrapper = new QueryWrapper<>();
        moviePreviewQueryWrapper.eq(moviePreviewVO.getMovieFileId() != null, "movie_file_id", moviePreviewVO.getMovieFileId());
        moviePreviewQueryWrapper.eq(moviePreviewVO.getRole() != null, "role", moviePreviewVO.getRole());
        moviePreviewQueryWrapper.eq(moviePreviewVO.getRoleType() != null, "role", moviePreviewVO.getRoleType().getType());
        moviePreviewQueryWrapper.orderByAsc("start_time");
        return this.getBaseMapper().selectPreviewList(moviePreviewQueryWrapper, moviePreviewVO);
    }




    @Override
    public List<MoviePreview> selectByMovieFileIdAndRoleAndSource(Integer movieFileId, MoviePreviewRoleEnum role, MoviePreviewSourceEnum sourceEnum) {
        QueryWrapper<MoviePreview> moviePreviewQueryWrapper = new QueryWrapper<>();
        moviePreviewQueryWrapper.eq("movie_file_id", movieFileId);
        moviePreviewQueryWrapper.eq("role", role.getType());
        moviePreviewQueryWrapper.eq("source", sourceEnum.getType());
        moviePreviewQueryWrapper.orderByAsc("start_time");
        return moviePreviewService.list(moviePreviewQueryWrapper);
    }

    @Override
    public List<MoviePreview> selectByLibraryIdAndSource(Integer libraryId, MoviePreviewSourceEnum moviePreviewSourceEnum) {
        QueryWrapper<MoviePreview> wrapper = new QueryWrapper<>();
        wrapper.eq(moviePreviewSourceEnum != null, "`movie_preview`.source", moviePreviewSourceEnum != null ? moviePreviewSourceEnum.getType() : null);
        wrapper.eq(libraryId != null, "`movie_file`.library_id", libraryId);
        return this.getBaseMapper().selectListJoinLibrary(wrapper);

    }

    @Override
    public List<MoviePreview> selectByMovieIdAndRole(Integer movieId, MoviePreviewRoleEnum role) {
        QueryWrapper<MoviePreview> moviePreviewQueryWrapper = new QueryWrapper<>();
        moviePreviewQueryWrapper.eq("movie_id", movieId);
        moviePreviewQueryWrapper.eq("role", role.getType());
        moviePreviewQueryWrapper.orderByAsc("start_time");
        return moviePreviewService.list(moviePreviewQueryWrapper);
    }

    @Override
    public List<MoviePreview> selectByTvIdAndRole(Integer movieId, MoviePreviewRoleEnum role) {
        QueryWrapper<MoviePreview> moviePreviewQueryWrapper = new QueryWrapper<>();
        moviePreviewQueryWrapper.eq("tv_id", movieId);
        moviePreviewQueryWrapper.eq("role", role.getType());
        moviePreviewQueryWrapper.orderByAsc("start_time");
        return moviePreviewService.list(moviePreviewQueryWrapper);
    }

    private MoviePreview getByUuid(String uuid) {
        return moviePreviewService.getOne(new QueryWrapper<MoviePreview>().eq("uuid", uuid));
    }

    private MoviePreview getByGifUuid(String uuid) {
        return moviePreviewService.getOne(new QueryWrapper<MoviePreview>().eq("gif_uuid", uuid));
    }

    @Override
    public MoviePreview getByMovieIdAndRole(Integer movieId, MoviePreviewRoleEnum previewRoleEnum) {
        return moviePreviewService.getOne(new QueryWrapper<MoviePreview>().eq("movie_id", movieId).eq("role", previewRoleEnum.getType()).last("limit 1"));
    }

    @Override
    public MoviePreview getPosterByMovieId(Integer movieId) {
        return moviePreviewService.getOne(new QueryWrapper<MoviePreview>().eq("movie_id", movieId)
                .orderByDesc("role")
                .last("limit 1"));

    }

    @Override
    public ResponseEntity<byte[]> getThumbResponse(Integer id, Integer width, Double quality) {
        MoviePreview moviePreview = moviePreviewService.getById(id);
        if (moviePreview != null) {
            return resourceService.getImageByteData(moviePreview.getUuid(), width, quality);
        }
        return ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<byte[]> getVideoPreviewResponse(Integer id) {
        MoviePreview moviePreview = moviePreviewService.getById(id);
        if (moviePreview != null) {
            return resourceService.getVideoPreviewByteData(moviePreview.getGifUuid());
        }
        return ResponseEntity.notFound().build();
    }


    @Override
    public ResponseEntity<byte[]> getVideoPreviewMp4Response(Integer id) {
        MoviePreview moviePreview = moviePreviewService.getById(id);
        return moviePreviewService.getVideoPreviewMp4Response(moviePreview.getId(), moviePreview.getDuration());
    }

    @Override
    public ResponseEntity<byte[]> getVideoPreviewGifResponse(Integer id, Integer width) {
        MoviePreview moviePreview = moviePreviewService.getById(id);
        return moviePreviewService.getVideoPreviewGifResponse(moviePreview.getId(), width, moviePreview.getDuration());
    }

    @Override
    @Transactional
    public void create(CreateMoviePreviewRequestVO createMoviePreviewRequestVO) {
        MovieFile movieFile = movieFileService.getById(createMoviePreviewRequestVO.getMovieFileId());
        ValidateUtils.notNull(movieFile, "未找到该影片");
        MoviePreview moviePreview = new MoviePreview();
        moviePreview.setMovieFileId(createMoviePreviewRequestVO.getMovieFileId());
        moviePreview.setDuration(createMoviePreviewRequestVO.getDuration());
        moviePreview.setHeight(movieFile.getHeight());
        moviePreview.setWidth(movieFile.getWidth());
        moviePreview.setRole(MoviePreviewRoleEnum.PART.getType());
        moviePreview.setStartTime(createMoviePreviewRequestVO.getTime());
        moviePreview.setSource(MoviePreviewSourceEnum.CUSTOMER.getType());
        moviePreview.setUserId(createMoviePreviewRequestVO.getUserId());
        moviePreviewService.save(moviePreview);
        Resource resource = Resource.newResource(ResourceSourceTypeEnum.MOVIE_PREVIEW, moviePreview.getUuid(), null);
        resourceService.save(resource);

        Resource gifResource = Resource.newResource(ResourceSourceTypeEnum.MOVIE_PREVIEW, moviePreview.getGifUuid(), null);
        resourceService.save(gifResource);
        // 添加userFavorite关联
        userFavoriteService.newMoviePreview(moviePreview, createMoviePreviewRequestVO.getUserId());

    }

    @Override
    @Transactional
    public void delete(DeleteMoviePreviewRequestVO deleteMoviePreviewRequestVO) {
        MoviePreview moviePreview = moviePreviewService.getById(deleteMoviePreviewRequestVO.getId());
        ValidateUtils.assertTrue(moviePreview.getSourceEnum() == MoviePreviewSourceEnum.CUSTOMER, "只能删除用户添加的");
        moviePreviewService.removeById(moviePreview);
        resourceService.removeByUuid(moviePreview.getUuid());
        resourceService.removeByUuid(moviePreview.getGifUuid());

        //取消所有关联的
        userFavoriteService.removeByTypeAndEntityId(UserFavoriteTypeEnum.PREVIEW, moviePreview.getId());
    }

    @Override
    public ResponseEntity<byte[]> getVideoPreviewMp4Response(Integer id, Double duration) {

        MoviePreview moviePreview = moviePreviewService.getById(id);
        if (moviePreview != null) {
            return resourceService.getVideoPreviewMp4ByteData(moviePreview.getGifUuid(), duration);
        }

        return ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<byte[]> getVideoPreviewGifResponse(Integer id, Integer width, Double duration) {

        MoviePreview moviePreview = moviePreviewService.getById(id);
        if (moviePreview != null) {
            return resourceService.getVideoPreviewGifByteData(moviePreview.getGifUuid(), width, duration);
        }

        return ResponseEntity.notFound().build();
    }

    @Override
    public MoviePreview getByMovieFileIdAndRole(Integer movieFileId, MoviePreviewRoleEnum previewRoleEnum) {
        return moviePreviewService.getOne(new QueryWrapper<MoviePreview>()
                .eq("movie_file_id", movieFileId)
                .eq("role", previewRoleEnum.getType())
                .last("limit 1"));
    }

    @Override
    public FfmpegTask getGeneratePreviewTask(Integer moviePreviewId, MoviePreviewRoleEnum moviePreviewRoleEnum, MoviePreviewTypeEnum moviePreviewType, File destFile) {
        MoviePreview moviePreview = moviePreviewService.getById(moviePreviewId);
        MovieFile movieFile = movieFileService.getById(moviePreview.getMovieFileId());
        VideoInfo videoInfo = videoInfoService.getByMovieFileId(movieFile.getId());

        List<AudioInfo> audioInfoList = audioInfoService.selectByMovieFileId(movieFile.getId());
        Long durationInSeconds = videoInfo.getDurationInSeconds();
        Double startSecond = moviePreview.getStartTime();
        FileUtils.mkdirParentFile(destFile);
        String filePath = movieFile.getFilePath();

        if (!FileUtils.isExist(filePath)) {
            filePath = "http://127.0.0.1:" + this.serverPort + "/api/movie/stream/play/" + movieFile.getId();
        }
        switch (moviePreviewRoleEnum) {
            case PREVIEW -> {
                if (CollectionUtils.isEmpty(audioInfoList)) {
                    switch (moviePreviewType) {
                        case VIDEO -> {
                            return ffmpegService.generateVideoPreviewTotalFragmentWithoutAudio(filePath, -1, previewImageHeight, durationInSeconds, previewGifPartCount, previewGifDuration, 360, 32, destFile);
                        }
                        case IMAGE -> {
                            return ffmpegService.generateVideoImage(filePath, startSecond, destFile);

                        }

                    }

                } else {
                    switch (moviePreviewType) {
                        case VIDEO -> {
                            return ffmpegService.generateVideoPreviewTotalFragment(filePath, -1, previewImageHeight, durationInSeconds, previewGifPartCount, previewGifDuration, 360, 32, destFile);

                        }
                        case IMAGE -> {
                            return ffmpegService.generateVideoImage(filePath, startSecond, destFile);
                        }
                    }
                }

            }
            case PART -> {
                switch (moviePreviewType) {
                    case VIDEO -> {
                        return ffmpegService.generateVideoPreviewFragment(filePath, -1, previewImageHeight, startSecond, previewGifDuration, 360, 32, destFile);
                    }
                    case IMAGE -> {
                        return ffmpegService.generateVideoImage(filePath, startSecond, destFile);
                    }
                }
            }
        }

        throw new RuntimeException("未知的类型");
    }


}
