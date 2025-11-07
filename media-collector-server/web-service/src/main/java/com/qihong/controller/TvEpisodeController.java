package com.qihong.controller;

import com.qihong.annotations.ModifyData;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.TvActor;
import com.qihong.model.entity.TvEpisode;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.model.vo.*;
import com.qihong.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tv/episode")
@Slf4j
public class TvEpisodeController extends BaseController {

    @Autowired
    private ITvService tvService;

    @Autowired
    private ITvProducerService tvProducerService;

    @Autowired
    private ITvActorService tvActorService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private IVideoInfoService videoInfoService;

    @Autowired
    private IAudioInfoService audioInfoService;

    @Autowired
    private ISubtitleInfoService subtitleInfoService;


    @Autowired
    private IEntitySimilarityService entitySimilarityService;


    @Autowired
    private IEntityCollectionService collectionMovieService;


    @Autowired
    private IMovieTagService movieTagService;

    @Autowired
    private ITvEpisodeService tvEpisodeService;

    @Autowired
    private ITvSeasonService tvSeasonService;

    @Autowired
    private MoviePreviewController moviePreviewController;


    /**
     * 剧集信息
     *
     * @param episodeId 剧集id
     */
    @RequestMapping("info/{episodeId}")
    public Result<TvEpisodeInfoResponseVO> info(@PathVariable Integer episodeId, @RequestBody TvEpisodeInfoRequestVO tvEpisodeInfoRequestVO) {
        TvEpisode tvEpisode = tvEpisodeService.getById(episodeId);
        List<Runnable> tasks = new ArrayList<>();

        if (tvEpisodeInfoRequestVO.getNeedInfo()) {
            tasks.add(() -> {
                List<MovieFile> movieFileList = movieFileService.selectByTvEpisodeIdAndType(episodeId, MovieFileTypeEnum.VIDEO);
                if (!CollectionUtils.isEmpty(movieFileList)) {
                    tvEpisode.setSubtitleInfoList(subtitleInfoService.selectByTvEpisodeId(episodeId));
                }
                tvEpisode.setMovieFileList(movieFileList);
            });
            tasks.add(() -> tvEpisode.setEpisodes(tvEpisodeService.selectBySeasonId(tvEpisode.getSeasonId())));
            tasks.add(() -> tvEpisode.setTv(tvService.getById(tvEpisode.getTvId())));
            tasks.add(() -> tvEpisode.setTvSeason(tvSeasonService.getById(tvEpisode.getSeasonId())));
        }

        if (tvEpisodeInfoRequestVO.getNeedActor()) {
            tasks.add(() -> tvEpisode.setActorShowList(actorList(episodeId).getData()));
        }

        if (tvEpisodeInfoRequestVO.getNeedPreview()) {

            tasks.add(() -> {
                List<MovieFile> movieFileList = movieFileService.selectByTvEpisodeIdAndType(episodeId, MovieFileTypeEnum.VIDEO);
                if (!CollectionUtils.isEmpty(movieFileList)) {
                    tvEpisode.setPreviewList(moviePreviewController.movieFilePreviewList(movieFileList.get(0).getId()).getData());
                }
            });
        }

        asyncHandleService.runSameWebTaskSync(tasks);


        return success(TvEpisodeInfoResponseVO.from(tvEpisode));
    }

    /**
     * 设置季数
     */
    @PostMapping("setSeasonNumber")
    @ModifyData
    public Result<Void> setSeasonNumber(@RequestBody EpisodeSetSeasonNumberRequestVO episodeSetSeasonNumberRequestVO) {
        tvEpisodeService.setSeasonNumber(episodeSetSeasonNumberRequestVO);
        return success();
    }

    /**
     * 修改影片信息
     */
    @PostMapping("update")
    @ModifyData
    public Result<Void> update(@RequestBody TvEpisodeUpdateRequestVO tvEpisodeUpdateRequestVO) {
        tvEpisodeService.edit(tvEpisodeUpdateRequestVO);
        for (Integer id : tvEpisodeUpdateRequestVO.getIdList()) {
            asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("tv", id), 1000);
        }
        return success();
    }
    /**
     * 设置集数
     */
    @PostMapping("setNumber")
    @ModifyData
    public Result<Void> setNumber(@RequestBody EpisodeSetNumberRequestVO episodeSetNumberRequestVO) {
        TvEpisode tvEpisode = tvEpisodeService.getById(episodeSetNumberRequestVO.getId());
        TvEpisode episodeOfNumber = tvEpisodeService.getBySeasonIdAndNumber(tvEpisode.getSeasonId(), episodeSetNumberRequestVO.getNumber());
        if (episodeOfNumber == null) {
            throw new RuntimeException("错误的集数");
        }
        //原集数绑定的视频文件
        List<MovieFile> originMovieFileList = movieFileService.selectByTvEpisodeIdAndType(episodeOfNumber.getId(), MovieFileTypeEnum.VIDEO);


        List<MovieFile> movieFileList = movieFileService.selectByTvEpisodeIdAndType(episodeSetNumberRequestVO.getId(), MovieFileTypeEnum.VIDEO);

        for (MovieFile movieFile : movieFileList) {

            movieFile.setTvEpisodeId(episodeOfNumber.getId());

            movieFileService.updateById(movieFile);
        }
        if (!CollectionUtils.isEmpty(originMovieFileList)) {
            //如果原集数有视频文件，则调换位置
            for (MovieFile movieFile : originMovieFileList) {
                movieFile.setTvEpisodeId(tvEpisode.getId());
                movieFileService.updateById(movieFile);
            }
        } else if (CollectionUtils.isEmpty(originMovieFileList) && tvEpisode.getMatchedId() == null) {
            tvEpisodeService.removeById(tvEpisode);
        }


        return Result.success();
    }

    /**
     * 演员列表
     *
     * @param id 影片集id
     */
    @PostMapping("actor/list/{id}")
    public Result<List<ActorListResponseVO>> actorList(@PathVariable Integer id) {
        List<TvActor> tvActors = tvActorService.selectAllByTvEpisodeId(id);

        List<ActorListResponseVO> collect = Collections.synchronizedList(tvActors.stream().map(ActorListResponseVO::from).collect(Collectors.toList()));

        asyncHandleService.runSameWebTaskSync(() -> tvProducerService.addRole(tvProducerService.selectAllByTvEpisodeIdAndRole(id, "director"), "导演", collect),
                () -> tvProducerService.addRole(tvProducerService.selectAllByTvEpisodeIdAndRole(id, "Comic Book"), "漫画原作", collect),
                () -> tvProducerService.addRole(tvProducerService.selectAllByTvEpisodeIdAndRole(id, "Original Series Creator"), "小说原作", collect)
        );


        ActorListResponseVO.sort(collect);
        return Result.success(collect);
    }

    /**
     * 检测并下载
     */
    @PostMapping("checkAndRecoveryData/{id}")
    @ModifyData
    public Result<Void> checkAndRecoveryData(@PathVariable Integer id) {
        asyncHandleService.runTvSingleQueueTask((o) -> tvEpisodeService.checkAndRecoveryData(id));
        return success();
    }
}
