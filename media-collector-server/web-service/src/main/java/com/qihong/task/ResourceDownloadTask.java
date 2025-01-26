package com.qihong.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.qihong.model.entity.Actor;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.enums.MovieFileSourceEnum;
import com.qihong.model.enums.ResourceSourceTypeEnum;
import com.qihong.model.enums.TmdbImageSizeEnum;
import com.qihong.service.*;
import com.qihong.utils.FileUtils;
import com.qihong.utils.HttpClientUtil;
import com.qihong.utils.ImageUtils;
import com.qihong.utils.UuidUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class ResourceDownloadTask {

    @Autowired
    private IActorService actorService;


    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private TmdbMovieScraperService tmdbMovieScraperService;

//    @Scheduled(cron = "*/5 * * * * *")
//    public void test() {
//        websocketService.sendAllUserTestText();
//    }


    @Scheduled(cron = "*/5 * * * * *")
    public void downloadActorThumb() {
        log.debug("downloadActorThumb start");
        List<Actor> list = actorService.list(new LambdaQueryWrapper<Actor>()
                .eq(Actor::getNeedDownloadThumb, 1)
        );

        for (Actor actor : list) {
            if (StringUtils.isEmpty(actor.getThumbUrl())) {
                continue;
            }
            try {
                switch (actor.getScraperTypeEnum()) {
                    case TMDB -> {
                        byte[] movieImageData = tmdbMovieScraperService.getPosterImgBytes(actor.getThumbUrl(), TmdbImageSizeEnum.original);
                        movieImageData = ImageUtils.convertWebp(movieImageData);
                        String suffixName = FileUtils.getSuffixName(".webp");
                        if (StringUtils.isEmpty(actor.getThumbResourceUuid())) {
                            actor.setThumbResourceUuid(UuidUtils.getStringUuid());
                        }
                        resourceService.newResource(ResourceSourceTypeEnum.ACTOR, actor.getThumbResourceUuid(), movieImageData, suffixName);
                        actor.setThumbVersion(actor.getThumbVersion() + 1);
                        actor.setNeedDownloadThumb(0);
                        actorService.updateById(actor);
                    }
                    case JAVMOO, JAVSOX, DMM_DVD, DMM_ANIMATE, DMM_RENTAL, DMM_DOUJIN, DMM, DMM_DIGITAL_VIDEO,
                         DMM_MonthlyAnimech, DMM_DIGITAL_ANIMATE, DMM_MONO_DOUJIN -> {
                        byte[] data = HttpClientUtil.getBytes(actor.getThumbUrl());
                        data = ImageUtils.convertWebp(data);
                        String suffixName = FileUtils.getSuffixName(".webp");
                        if (StringUtils.isEmpty(actor.getThumbResourceUuid())) {
                            actor.setThumbResourceUuid(UuidUtils.getStringUuid());
                        }
                        resourceService.newResource(ResourceSourceTypeEnum.ACTOR, actor.getThumbResourceUuid(), data, suffixName);
                        actor.setThumbVersion(actor.getThumbVersion() + 1);
                        actor.setNeedDownloadThumb(0);
                        actorService.updateById(actor);
                        asyncHandleService.waitTimeAsyncHandle((o) -> messageService.notifyRefreshInfo("actor", actor.getId()));
                    }

                }
            } catch (Exception e) {
                log.error("error is ", e);
            }
        }
        log.debug("downloadActorThumb end");
    }


    @Scheduled(cron = "*/30 * * * * *")
    public void downloadMovieFile() {
        log.debug("downloadMovieFile start");
        List<MovieFile> list = movieFileService.list(new QueryWrapper<MovieFile>().eq("downloaded", 0).isNotNull("url").eq("source", MovieFileSourceEnum.NETWORK.getType()));

        for (MovieFile movieFile : list) {
            movieFileService.checkDownloadFile(movieFile.getId());
        }
        log.debug("downloadMovieFile end");


    }

}
