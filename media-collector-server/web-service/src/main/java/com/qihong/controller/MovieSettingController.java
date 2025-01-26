package com.qihong.controller;

import com.qihong.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/movie/setting")
@Slf4j
public class MovieSettingController extends BaseController {

    @Autowired
    private IMovieService movieService;

    @Autowired
    private IMovieActorService movieActorService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private IVideoInfoService videoInfoService;

    @Autowired
    private IAudioInfoService audioInfoService;

    @Autowired
    private ISubtitleInfoService subtitleInfoService;

//    /**
//     * 单个修改
//     */
//    @PostMapping("single")
//    public Result<Void> moreActorMovie(@RequestBody SingleMovieSettingVO singleMovieSettingVO) {
//        movieService.setMovieInfo(singleMovieSettingVO);
//        return Result.success();
//    }


//    /**
//     * 批量修改
//     */
//    @PostMapping("batch")
//    public Result<Void> moreActorMovie(@PathVariable Integer movieId) {
//        List<MovieFile> movieFileList = movieFileService.selectByMovieIdAndType(movieId, MovieFileTypeEnum.VIDEO);
//        movieService.convertVideoAddMetadata(movieFileList.get(0).getId());
//        return Result.success();
//    }


}
