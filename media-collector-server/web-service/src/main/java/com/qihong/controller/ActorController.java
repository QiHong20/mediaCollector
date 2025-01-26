package com.qihong.controller;

import com.qihong.annotations.ModifyData;
import com.qihong.model.entity.Actor;
import com.qihong.model.entity.ActorImagesResource;
import com.qihong.model.entity.Movie;
import com.qihong.model.entity.Tv;
import com.qihong.model.enums.orderType.ActorOrderTypeEnum;
import com.qihong.model.vo.*;
import com.qihong.service.*;
import com.qihong.service.impl.MovieServiceImpl;
import com.qihong.utils.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/actor")
@Slf4j
public class ActorController extends BaseController {


    @Autowired
    private IActorService actorService;

    @Autowired
    private ITvService tvService;

    @Autowired
    private IMovieService movieService;

    @Autowired
    private TmdbBaseApi tmdbBaseApi;

    @Autowired
    private AsyncHandleService asyncHandleService;


    @Autowired
    private IActorImagesResourceService actorImagesResourceService;
    @Autowired
    private MovieServiceImpl movieServiceImpl;


    /**
     * 获取所有actor
     */
    @PostMapping("searchList")
    public Result<List<ActorSearchListResponseVO>> searchList(@RequestBody ActorVO actorVO) {
        return success(actorService.list(actorVO).stream().map(ActorSearchListResponseVO::from).toList());
    }

    @PostMapping("orderList")
    public Result<List<QueryOrderSelectVO>> list() {
        return success(Arrays.stream(ActorOrderTypeEnum.values()).filter(v -> {
            if (isShowNsfw()) {
                return true;
            }
            return !v.nsfw;
        }).map(QueryOrderSelectVO::from).toList());

    }

    /**
     * 刷新演员信息
     */
    @PostMapping("refreshInfo/{actorId}")
    @ModifyData
    public Result<Void> refreshInfo(@PathVariable Integer actorId, @RequestBody RefreshInfoRequestVO refreshInfoRequestVO) {
        if (refreshInfoRequestVO.getIsAsync()) {
            asyncHandleService.runDataUpdateFfmpegTask((o) -> {
                actorService.refreshInfo(actorId);
                asyncHandleService.waitTimeAsyncHandle((oo) -> messageService.notifyRefreshInfo("actor", actorId), 1000);

            });
        } else {
            actorService.refreshInfo(actorId);
            asyncHandleService.waitTimeAsyncHandle((oo) -> messageService.notifyRefreshInfo("actor", actorId), 1000);
        }

        return success();
    }

    @PostMapping("info/{id}")
    public Result<ActorInfoResponseVO> actorInfo(@PathVariable Integer id) {
        ActorVO actorVO = new ActorVO();
//        actorVO.setIsCast(true);
        actorVO.setUserId(this.getUserId());
        actorVO.setId(id);
        List<Actor> actorPageRes = actorService.selectList( actorVO);
        Actor actor =actorPageRes.get(0);

        MovieVO movieVO = new MovieVO();
        movieVO.setActorId(id);
        movieVO.setUserId(this.getUserId());
        List<Movie> movies = movieService.selectMovieList(movieVO);

        ActorInfoResponseVO from = ActorInfoResponseVO.from(actor);

        from.setMovieList(movies.stream().map(MovieListResponseVO::from).toList());
        TvVO tvVO = new TvVO();
        tvVO.setActorId(id);
        tvVO.setUserId(this.getUserId());
        List<Tv> tvs = tvService.selectTvList(tvVO);
        from.setTvList(tvs.stream().map(TvListResponseVO::from).toList());
        return success(from);
    }

    @PostMapping("update")
    @ModifyData
    public Result<Void> update(@RequestBody @Validated ActorUpdateRequestVO actorUpdateRequestVO) {
        Actor actor = BeanUtils.copy(actorUpdateRequestVO, Actor.class);
        actorService.updateById(actor);
        asyncHandleService.waitTimeAsyncHandle((oo) -> messageService.notifyRefreshInfo("actor", actorUpdateRequestVO.getId()), 1000);
        return success();
    }

    @PostMapping("headImage/update")
    @ModifyData
    public Result<Void> headImageUpdate(@RequestBody @Validated ActorHeadImgUpdateRequestVO actorHeadImgUpdateRequestVO) {
        actorService.updateHeadImg(actorHeadImgUpdateRequestVO);
        //刷新所有头像
        asyncHandleService.asyncHandle((o) -> messageService.notifyRefreshInfo("actorImages", actorHeadImgUpdateRequestVO.getId()));
        asyncHandleService.waitTimeAsyncHandle((o) -> messageService.notifyRefreshInfo("actor", actorHeadImgUpdateRequestVO.getId()), 2000);

        return success();
    }

    @PostMapping("images/{id}")
    public Result<List<ActorImagesResponseVO>> images(@PathVariable Integer id) {
        Actor actor = actorService.getById(id);
        ValidateUtils.notNull(actor, "未找到该演员");
        //获取图片
        List<ActorImagesResource> actorImagesResourceList = actorImagesResourceService.selectByActorIdWithoutData(id);
        if (CollectionUtils.isEmpty(actorImagesResourceList) && StringUtils.isNotEmpty(actor.getThumbUrl())) {
            ActorImagesResource actorImagesResource = new ActorImagesResource();
            actorImagesResource.setUuid(actor.getThumbUrl());
            actorImagesResource.setScraperType(actor.getScraperType());
            actorImagesResource.setSelected(1);
            actorImagesResource.setActorId(actor.getId());
            actorImagesResource.setType(2);
            actorImagesResourceService.save(actorImagesResource);
            actorImagesResourceList.add(actorImagesResource);
        }
        asyncHandleService.asyncHandle((o) -> actorImagesResourceService.updateImagesByActorId(id));
        return success(actorImagesResourceList
                .stream()
                .sorted(Comparator.comparingInt(ActorImagesResource::getSelected).reversed())
                .map(ActorImagesResponseVO::from)
                .toList());
    }

    @PostMapping("headImg/upload")
    @ModifyData
    public Result<Void> upload(@RequestParam("file") MultipartFile file,
                               Integer actorId,
                               String fileName) throws IOException {
        log.info("fileName is {},", fileName);
        Actor byId = actorService.getById(actorId);
        ValidateUtils.notNull(byId, "未找到该演员");
        ActorImagesResource actorImagesResource = new ActorImagesResource();
        byte[] bytes = FileUtils.toBytes(file.getInputStream());
        byte[] webpData = ImageUtils.convertWebp(bytes);
        actorImagesResource.setData(Base64.encodeBase64String(webpData));
        actorImagesResource.setType(1);
        actorImagesResource.setActorId(actorId);
        actorImagesResource.setUuid(UuidUtils.getStringUuid());
        actorImagesResource.setFileSize((long) webpData.length);
        actorImagesResourceService.save(actorImagesResource);
        asyncHandleService.waitTimeAsyncHandle((o) -> messageService.notifyRefreshInfo("actorImages", actorId));

        return success();
    }

    @PostMapping("headImg/delete/{id}")
    @ModifyData
    public Result<Void> upload(@PathVariable Integer id) throws IOException {
        ActorImagesResource byIdWithoutData = actorImagesResourceService.getByIdWithoutData(id);
        ValidateUtils.assertTrue(!Objects.equals(byIdWithoutData.getSelected(), 1), "不能删除头像");
        actorImagesResourceService.removeById(id);
        asyncHandleService.waitTimeAsyncHandle((o) -> messageService.notifyDeleteEntity("actorImages", byIdWithoutData.getActorId()));
        return success();
    }


}
