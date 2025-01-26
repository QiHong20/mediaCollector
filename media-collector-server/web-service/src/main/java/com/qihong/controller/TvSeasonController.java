package com.qihong.controller;

import com.google.common.collect.Lists;
import com.qihong.annotations.ModifyData;
import com.qihong.model.entity.TvActor;
import com.qihong.model.entity.TvSeason;
import com.qihong.model.enums.UserEntityTypeEnum;
import com.qihong.model.vo.*;
import com.qihong.service.*;
import com.qihong.websocket.WebsocketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tv/season")
@Slf4j
public class TvSeasonController extends BaseController {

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
    private WebsocketService websocketService;

    @Autowired
    private IEntitySimilarityService entitySimilarityService;

    @Autowired
    private IMovieStudioService movieStudioService;

    @Autowired
    private IMovieProducerService movieProducerService;


    @Autowired
    private IMovieGenreService movieGenreService;

    @Autowired
    private IEntityCollectionService collectionMovieService;


    @Autowired
    private IMovieTagService movieTagService;

    @Autowired
    private ITvEpisodeService tvEpisodeService;

    @Autowired
    private ITvSeasonService tvSeasonService;
    @Autowired
    private IUserEntityService userEntityService;


    /**
     * 季度信息
     *
     * @param seasonId 季度id
     */
    @RequestMapping("info/{seasonId}")
    public Result<TvSeasonInfoResponseVO> info(@PathVariable Integer seasonId, @RequestBody TvSeasonInfoRequestVO tvSeasonInfoRequestVO) {
        TvSeason tvSeason = tvSeasonService.getById(seasonId);


        List<Runnable> tasks = new ArrayList<>();

        if (tvSeasonInfoRequestVO.getNeedInfo()) {
            tasks.addAll(Lists.newArrayList(
                    () -> tvSeason.setEpisodes(tvEpisodeService.selectBySeasonId(tvSeason.getId())),
                    () -> tvSeason.setTv(tvService.getById(tvSeason.getTvId())),
                    () -> tvSeason.setUserEntity(userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(tvSeason.getLibraryId(), UserEntityTypeEnum.TV_SEASON, tvSeason.getId(), this.getUserId())),
                    () -> {
                        TvSeasonVO tvSeasonVO = new TvSeasonVO();
                        tvSeasonVO.setUserId(this.getUserId());
                        tvSeasonVO.setTvId(tvSeason.getTvId());
                        tvSeason.setSeasons(tvSeasonService.selectList(tvSeasonVO));
                    }));
        }

        if (tvSeasonInfoRequestVO.getNeedActor()) {
            tasks.add(() -> tvSeason.setActorShowList(actorList(seasonId).getData()));
        }
        asyncHandleService.runSameWebTaskSync(tasks);

        return success(TvSeasonInfoResponseVO.from(tvSeason));
    }


    /**
     * 删除Tv Season信息
     */
    @PostMapping("delete/{id}")
    @ModifyData
    public Result<Void> delete(@PathVariable Integer id) {
        tvSeasonService.removeOne(id, true);
        //通知ui更新
//        asyncHandleService.waitTimeAsyncHandle(o -> socketIoService.notifyRefreshInfo("tv",id), 1000);
        return success();
    }


    /**
     * 演员列表
     *
     * @param id 影片季id
     */
    @PostMapping("actor/list/{id}")
    public Result<List<ActorListResponseVO>> actorList(@PathVariable Integer id) {
        List<TvActor> tvActors = tvActorService.selectAllByTvSeasonId(id);


        List<ActorListResponseVO> collect = Collections.synchronizedList(tvActors.stream().map(ActorListResponseVO::from).collect(Collectors.toList()));

        asyncHandleService.runSameWebTaskSync(() -> tvProducerService.addRole(tvProducerService.selectAllByTvSeasonIdAndRole(id, "director"), "导演", collect),
                () -> tvProducerService.addRole(tvProducerService.selectAllByTvSeasonIdAndRole(id, "Comic Book"), "漫画原作", collect),
                () -> tvProducerService.addRole(tvProducerService.selectAllByTvSeasonIdAndRole(id, "Original Series Creator"), "小说原作", collect)
        );
        ActorListResponseVO.sort(collect);
        return Result.success(collect);
    }
}
