package com.qihong.controller;

import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.MoviePreview;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.model.enums.MoviePreviewRoleEnum;
import com.qihong.model.enums.MoviePreviewSourceEnum;
import com.qihong.model.vo.*;
import com.qihong.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 电影预览 图片
 */
@RestController
@RequestMapping("/movie/preview")
@Slf4j
public class MoviePreviewController extends BaseController {

    @Autowired
    private IMovieService movieService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private IVideoInfoService videoInfoService;

    @Autowired
    private IMoviePreviewService moviePreviewService;

    @Autowired
    private IUserFavoriteService userFavoriteService;


    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private IConfigService configService;


    /**
     * 获取预览列表
     *
     * @param movieId 电影id
     */
    @RequestMapping("{movieId}/list")
    public Result<List<MoviePreviewListResponseVO>> moviePreviewList(@PathVariable("movieId") Integer movieId) {

        List<MovieFile> movieFileList = movieFileService.selectByMovieIdAndType(movieId, MovieFileTypeEnum.VIDEO);
        List<MoviePreviewListResponseVO> list = new ArrayList<>();

        for (MovieFile movieFile : movieFileList) {

            MoviePreviewVO moviePreview = new MoviePreviewVO();
            moviePreview.setMovieFileId(movieFile.getId());
            moviePreview.setRole(MoviePreviewRoleEnum.PART.getType());
            moviePreview.setUserId(this.getUserId());


            List<MoviePreview> moviePreviews = moviePreviewService.selectList(moviePreview);
            if (CollectionUtils.isEmpty(moviePreviews)) {
                moviePreviewService.init(movieId, movieFile.getId());
                moviePreviews = moviePreviewService.selectByMovieFileIdAndRole(movieFile.getId(), MoviePreviewRoleEnum.PART);
            }
            movieFile.setVideoInfo(videoInfoService.getByMovieFileId(movieFile.getId()));
            MoviePreviewListResponseVO moviePreviewListResponseVO = MoviePreviewListResponseVO.from(movieFile);

            moviePreviewListResponseVO.setList(moviePreviews.stream().map(MoviePreviewListResponseVO.MoviePreviewItemVO::from).toList());
            list.add(moviePreviewListResponseVO);
        }
        return success(list);
    }


    /**
     * 创建预览点
     */
    @RequestMapping("create")
    public Result<Void> create(@RequestBody @Validated CreateMoviePreviewRequestVO createMoviePreviewRequestVO) {
        createMoviePreviewRequestVO.setUserId(this.getUserId());
        moviePreviewService.create(createMoviePreviewRequestVO);
        return success();
    }

    /**
     * 删除预览点
     */
    @RequestMapping("delete")
    public Result<Void> create(@RequestBody @Validated DeleteMoviePreviewRequestVO deleteMoviePreviewRequestVO) {
        deleteMoviePreviewRequestVO.setUserId(this.getUserId());
        moviePreviewService.delete(deleteMoviePreviewRequestVO);
        return success();
    }

    /**
     * 获取预览列表
     *
     * @param movieId 电影id
     */
    @RequestMapping("{movieId}/other/list")
    public Result<List<MoviePreviewListResponseVO>> movieOtherList(@PathVariable("movieId") Integer movieId) {

        List<MovieFile> movieFileList = movieFileService.selectByMovieIdAndType(movieId, MovieFileTypeEnum.VIDEO_OTHER);
        List<MoviePreviewListResponseVO> list = new ArrayList<>();

        for (MovieFile movieFile : movieFileList) {
            List<MoviePreview> moviePreviews = moviePreviewService.selectByMovieFileIdAndRole(movieFile.getId(), MoviePreviewRoleEnum.PART);
            if (CollectionUtils.isEmpty(moviePreviews)) {
                moviePreviewService.init(movieId, movieFile.getId());
                moviePreviews = moviePreviewService.selectByMovieFileIdAndRole(movieFile.getId(), MoviePreviewRoleEnum.PART);
            }
            movieFile.setVideoInfo(videoInfoService.getByMovieFileId(movieFile.getId()));
            MoviePreviewListResponseVO moviePreviewListResponseVO = MoviePreviewListResponseVO.from(movieFile);

            moviePreviewListResponseVO.setList(moviePreviews.stream().map(MoviePreviewListResponseVO.MoviePreviewItemVO::from).toList());
            list.add(moviePreviewListResponseVO);
        }
        return success(list);
    }

    /**
     * 获取预览列表
     *
     * @param movieId 电影id
     */
    @RequestMapping("{movieId}/interview/list")
    public Result<List<MoviePreviewListResponseVO>> movieInterviewList(@PathVariable("movieId") Integer movieId) {

        List<MovieFile> movieFileList = movieFileService.selectByMovieIdAndType(movieId, MovieFileTypeEnum.VIDEO_INTERVIEW);
        List<MoviePreviewListResponseVO> list = new ArrayList<>();

        for (MovieFile movieFile : movieFileList) {
            List<MoviePreview> moviePreviews = moviePreviewService.selectByMovieFileIdAndRole(movieFile.getId(), MoviePreviewRoleEnum.PART);
            if (CollectionUtils.isEmpty(moviePreviews)) {
                moviePreviewService.init(movieId, movieFile.getId());
                moviePreviews = moviePreviewService.selectByMovieFileIdAndRole(movieFile.getId(), MoviePreviewRoleEnum.PART);
            }
            movieFile.setVideoInfo(videoInfoService.getByMovieFileId(movieFile.getId()));
            MoviePreviewListResponseVO moviePreviewListResponseVO = MoviePreviewListResponseVO.from(movieFile);

            moviePreviewListResponseVO.setList(moviePreviews.stream().map(MoviePreviewListResponseVO.MoviePreviewItemVO::from).toList());
            list.add(moviePreviewListResponseVO);
        }
        return success(list);
    }

    /**
     * 获取预览列表
     *
     * @param movieFileId 视频文件id
     */
    @RequestMapping("movieFile/{movieFileId}/list")
    public Result<List<MoviePreviewListResponseVO>> movieFilePreviewList(@PathVariable("movieFileId") Integer movieFileId) {

        MovieFile movieFile = movieFileService.getById(movieFileId);
        if (movieFile == null) {
            return success(new ArrayList<>());
        }
        List<MoviePreviewListResponseVO> list = new ArrayList<>();

        List<MoviePreview> moviePreviews = moviePreviewService.selectByMovieFileIdAndRole(movieFile.getId(), MoviePreviewRoleEnum.PART);
        if (CollectionUtils.isEmpty(moviePreviews)) {
            moviePreviewService.init(movieFile.getId());
            moviePreviews = moviePreviewService.selectByMovieFileIdAndRole(movieFile.getId(), MoviePreviewRoleEnum.PART);
        }
        movieFile.setVideoInfo(videoInfoService.getByMovieFileId(movieFile.getId()));
        MoviePreviewListResponseVO moviePreviewListResponseVO = MoviePreviewListResponseVO.from(movieFile);

        moviePreviewListResponseVO.setList(moviePreviews.stream().map(MoviePreviewListResponseVO.MoviePreviewItemVO::from).toList());
        list.add(moviePreviewListResponseVO);


        return success(list);
    }


    /**
     * 收藏列表
     */
    @PostMapping("favorite/list")
    public Result<PageResultVO<FavoritePreviewItemVO>> favoritePageList(@RequestBody @Validated FavoritePreviewRequestVO favoritePageRequestVO) {
        List<MoviePreview> userfavoritelist = moviePreviewService.selectByLibraryIdAndSource(favoritePageRequestVO.getLibraryId(), MoviePreviewSourceEnum.CUSTOMER);
        return success(new PageResultVO<>(userfavoritelist.stream().map(FavoritePreviewItemVO::from).toList()));
    }

}
