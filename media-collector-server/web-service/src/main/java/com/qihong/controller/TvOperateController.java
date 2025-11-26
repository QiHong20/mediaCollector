package com.qihong.controller;


import com.qihong.annotations.ModifyData;
import com.qihong.common.task.executor.BaseTask;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.model.vo.Result;
import com.qihong.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/tv/operate")
@Slf4j
public class TvOperateController extends BaseController {

    @Autowired
    private ITvService tvService;

    @Autowired
    private ITvActorService tvActorService;


    @Autowired
    private IVideoInfoService videoInfoService;

    @Autowired
    private IAudioInfoService audioInfoService;

    @Autowired
    private ISubtitleInfoService subtitleInfoService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private GetChuScraperService getChuScraperService;


    /**
     * 文件整理
     */
    @PostMapping("organize/{id}")
    @ModifyData
    public Result<Void> organizeFile(@PathVariable("id") Integer tvId) {
        tvService.fileOrganize(tvId);
        return success();
    }


//    /**
//     * 重新生成nfo
//     */
//    @PostMapping("reGenerateNfo/{tvId}")
//    public Result<Void> reGenerateNfo(@PathVariable Integer tvId) {
//
//        asyncHandleService.runTvSingleQueueTask(o -> tvService.reGenerateNfoFile(tvId));
//
//        return Result.success();
//    }

    /**
     * 重新获取影片评分
     *
     * @param tvId 电视剧id
     */
    @PostMapping("refreshRate/{tvId}")
    @ModifyData
    public Result<Void> refreshRate(@PathVariable Integer tvId) {
        asyncHandleService.runTvSingleQueueTask(o -> {
            tvService.refreshRate(tvId);
            messageService.notifyRefreshInfo("tv", tvId);
        });

        return success();
    }

    /**
     * 刷新影片元数据
     *
     * @param tvId 电视剧id
     */
    @PostMapping("updateVAS/{tvId}")
    @ModifyData
    public Result<Void> updateVAS(@PathVariable Integer tvId) {
        List<MovieFile> movieFileList = movieFileService.selectByTvIdAndType(tvId, MovieFileTypeEnum.VIDEO);
        movieFileList.stream().map(MovieFile::getId).forEach(movieFileService::updateFileInfo);
        return success();
    }


    /**
     * 刷新影片元数据
     *
     * @param tvId 电视剧id
     */
    @PostMapping("scan/{tvId}")
    @ModifyData
    public Result<Void> scan(@PathVariable Integer tvId) {
        tvService.collectTvFile(tvId);
        List<MovieFile> movieFileList = movieFileService.selectNewFileByTvId(tvId);
        for (MovieFile movieFile : movieFileList) {
            asyncHandleService.runDataUpdateFfmpegTask(oo -> tvService.analysisMovieFile(movieFile.getId()));
        }
        return success();
    }


    /**
     * 上传百度云
     */
    @PostMapping("uploadBd/{tvId}")
    @ModifyData
    public Result<Void> uploadBd(@PathVariable Integer tvId) {
        List<MovieFile> tvFiles = movieFileService.selectByTvId(tvId);
        tvFiles.forEach(tvFile -> {
            BaseTask.ProgressHandler defaultProgressHandler = new BaseTask.ProgressHandler();
            BaseTask.ProgressHandler finalBaseTaskProgressHandler = defaultProgressHandler;
            asyncHandleService.runBaiduUploadBigTask(o -> {
                movieFileService.uploadBd(tvFile.getId(), finalBaseTaskProgressHandler);
            }, tvFile.getFileName(), defaultProgressHandler);
            defaultProgressHandler = new BaseTask.ProgressHandler();
            BaseTask.ProgressHandler finalBaseTaskProgressHandler1 = defaultProgressHandler;
            asyncHandleService.runBaiduUploadBigTask(o -> {
                movieFileService.generateAndUploadPreviewSetZip(tvFile.getId(), finalBaseTaskProgressHandler1);
            }, tvFile.getFileName(), defaultProgressHandler);
            defaultProgressHandler = new BaseTask.ProgressHandler();
            BaseTask.ProgressHandler finalBaseTaskProgressHandler2 = defaultProgressHandler;
            asyncHandleService.runBaiduUploadBigTask(o -> {
                movieFileService.generateAndUploadPreviewVideoSetZip(tvFile.getId(), finalBaseTaskProgressHandler2);
            }, tvFile.getFileName(), defaultProgressHandler);
        });
        return success();
    }


}
