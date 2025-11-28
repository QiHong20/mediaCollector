package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.common.task.executor.BaseTask;
import com.qihong.interceptor.LogInterceptor;
import com.qihong.model.entity.Actor;
import com.qihong.model.entity.ActorImagesResource;
import com.qihong.model.entity.Resource;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.enums.TmdbImageSizeEnum;
import com.qihong.model.mapper.ActorImagesResourceMapper;
import com.qihong.model.vo.TaskHandleRef;
import com.qihong.model.vo.TmdbActorImagesVO;
import com.qihong.service.*;
import com.qihong.utils.DateUtils;
import com.qihong.utils.ImageUtils;
import com.qihong.utils.ValidateUtils;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 *
 */
@Service
public class ActorImagesResourceServiceImpl extends ServiceImpl<ActorImagesResourceMapper, ActorImagesResource>
        implements IActorImagesResourceService {
    @Autowired
    private IActorImagesResourceService actorImagesResourceService;

    @Autowired
    private IActorService actorService;

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private TmdbBaseApi tmdbBaseApi;


    @Autowired
    private CommonFileCacheService commonFileCacheService;


    @Autowired
    private AsyncHandleService asyncHandleService;

    @Override
    public List<ActorImagesResource> selectByActorIdWithoutData(Integer actorId) {
        return actorImagesResourceService.list(new QueryWrapper<ActorImagesResource>()
                .select("id", "type", "uuid", "actor_id", "selected", "create_time", "update_time")
                .eq("actor_id", actorId)
                .orderByDesc("create_time")
        );
    }

    @Override
    public ActorImagesResource getLastByActorIdAndScraperType(Integer actorId, MovieScraperTypeEnum movieScraperTypeEnum) {
        return actorImagesResourceService.getOne(new QueryWrapper<ActorImagesResource>()
                .select("id", "type", "uuid", "actor_id", "selected", "create_time", "update_time")
                .eq("actor_id", actorId)
                .ne("selected", 1)
                .eq("scraper_type", movieScraperTypeEnum.getType())
                .orderByDesc("create_time")
                .last("limit 1")
        );
    }

    @Override
    public ResponseEntity<byte[]> getThumbResponse(Integer id, Integer width, Double quality) {
        ActorImagesResource actorImagesResource = actorImagesResourceService.getOne(new QueryWrapper<ActorImagesResource>()
                .select("id", "actor_id", "uuid").eq("id", id));
//        Actor actor = actorService.getById(actorImagesResource.getActorId());
//        if (StringUtils.equalsIgnoreCase(actor.getThumbUrl(), actorImagesResource.getUuid())) {
//            return actorService.getThumbResponse(actor.getId(), width, quality);
//        }
        //数据库获取
        return this.getImageByteData(actorImagesResource, width, quality);


    }

    @Override
    public ActorImagesResource getByIdWithoutData(Integer imageId) {
        return actorImagesResourceService.getOne(new QueryWrapper<ActorImagesResource>()
                .select("id", "type", "uuid", "actor_id", "selected", "create_time", "update_time")
                .eq("id", imageId)
                .last("limit 1")
        );
    }

    @Override
    public ActorImagesResource getByActorIdAndSelectedWithoutData(Integer actorId, Integer selected) {
        return actorImagesResourceService.getOne(new QueryWrapper<ActorImagesResource>()
                .select("id", "type", "uuid", "actor_id", "selected", "create_time", "update_time")
                .eq("selected", selected)
                .eq("actor_id", actorId)
                .last("limit 1")
        );
    }

    @Override
    public void updateImagesByActorId(Integer actorId) {
        Actor actor = actorService.getById(actorId);
        ValidateUtils.notNull(actor, "未找到该演员");


        List<ActorImagesResource> actorImagesResourceList = actorImagesResourceService.selectByActorIdWithoutData(actorId);
        //添加库里没有的
        switch (actor.getScraperTypeEnum()) {
            case TMDB -> {
                ActorImagesResource lastActorImagesResource = actorImagesResourceService.getLastByActorIdAndScraperType(actorId, MovieScraperTypeEnum.TMDB);

                if (lastActorImagesResource != null && DateUtils.daysBetween(lastActorImagesResource.getCreateTime(), new Date()) < 2) {
                    return;
                }

                List<String> uuidList = actorImagesResourceList.stream().map(ActorImagesResource::getUuid).toList();
                TmdbActorImagesVO actorImages = tmdbBaseApi.getActorImages(actor.getTmdbId());
                List<ActorImagesResource> list = actorImages.getProfiles().stream()
                        .filter(v -> !uuidList.contains(v.getFile_path()))
                        .map(v -> {
                            ActorImagesResource actorImagesResource = new ActorImagesResource();
                            actorImagesResource.setUuid(v.getFile_path());
                            actorImagesResource.setActorId(actor.getId());
                            actorImagesResource.setType(2);
                            actorImagesResource.setScraperType(MovieScraperTypeEnum.TMDB.getType());
                            return actorImagesResource;
                        })
                        .toList();
                actorImagesResourceService.saveBatch(list);
                actorImagesResourceList.addAll(list);
            }
        }
        asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("actorImages", actor.getId()));
    }

    private void getElseFillData(ActorImagesResource actorImagesResource) {
        //获取数据，没有则从网络获取，并保存
        if (StringUtils.isNotEmpty(actorImagesResource.getData())) {
            return;
        }
        if (Objects.equals(actorImagesResource.getType(), 1)) {
            return;
        }
        if (Objects.equals(actorImagesResource.getSelected(), 1)) {
            Actor byId = actorService.getById(actorImagesResource.getActorId());
            Resource byUuid = resourceService.getByUuid(byId.getThumbResourceUuid());
            if (byUuid != null) {
                actorImagesResource.setData(byUuid.getData());
                actorImagesResource.setFileSize(byUuid.getFileSize());
                actorImagesResourceService.updateById(actorImagesResource);
                return;
            }
        }


        switch (actorImagesResource.getScraperTypeEnum()) {
            case TMDB -> {
                byte[] imageData = tmdbBaseApi.getImageData(actorImagesResource.getUuid(), TmdbImageSizeEnum.original);
                byte[] webpData = ImageUtils.convertWebp(imageData);
                actorImagesResource.setData(Base64.encodeBase64String(webpData));
                actorImagesResource.setFileSize((long) webpData.length);
                actorImagesResourceService.updateById(actorImagesResource);
            }
        }


    }

    private ResponseEntity<byte[]> getImageByteData(ActorImagesResource actorImagesResource, Integer width, Double quality) {
        if (StringUtils.isEmpty(actorImagesResource.getUuid())) {
            return ResponseEntity.notFound().build();
        }
        //添加本地缓存
        String cacheId = DigestUtils.md5Hex(actorImagesResource.getUuid() + ":" + actorImagesResource.getId().toString() + "?" + LogInterceptor.getQuery());
        byte[] data = commonFileCacheService.getBytes(cacheId, key -> {
            TaskHandleRef<byte[]> taskHandleRef = new TaskHandleRef<>(1, null);
            ActorImagesResource actorImagesResourceServiceById = actorImagesResourceService.getById(actorImagesResource.getId());
            this.getElseFillData(actorImagesResourceServiceById);
            byte[] bytes = Base64.decodeBase64(actorImagesResourceServiceById.getData());
            taskHandleRef.setData(bytes);
            asyncHandleService.runFastFfmpegTask((BaseTask<byte[]>) new BaseTask<byte[]>() {
                @Override
                public byte[] task() throws InterruptedException {
                    //图片处理
                    return ImageUtils.resizeImageByFfmpeg(taskHandleRef.getData(), width, quality);
                }

                @Override
                public String getTaskName() {
                    return "图片转换任务";
                }
            }.successHandle(o -> {
                taskHandleRef.setData(o);
                taskHandleRef.countDown();
            }).errorHandle(o -> taskHandleRef.countDown()));

            taskHandleRef.await(60, TimeUnit.SECONDS);
            return taskHandleRef.getData();
        });

        if (data == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.maxAge(60, TimeUnit.DAYS))
                .body(data);
    }


}




