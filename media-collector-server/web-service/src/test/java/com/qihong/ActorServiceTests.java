package com.qihong;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.qihong.model.entity.Actor;
import com.qihong.service.*;
import com.qihong.service.impl.ActorServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
@ActiveProfiles("qihong")
public class ActorServiceTests {

    @Autowired
    private IMovieService movieService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private IMovieActorService movieActorService;
    @Autowired
    private IMoviePreviewService moviePreviewService;
    @Autowired
    private ITagService tagService;
    @Autowired
    private IGenreService genreService;

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private IActorService actorService;


    @Test
    public void init() {

        List<Actor> list = actorService.list(new QueryWrapper<Actor>().isNotNull("tmdb_id").isNotNull("alias"));
        int count = 0;
        for (Actor actor : list) {
            try {
                Actor actorUpdate = new Actor();
                actorUpdate.setId(actor.getId());
                actorUpdate.setName(ActorServiceImpl.tryToGetChinaName(actor.getAlias(), actor.getPlot(), actor.getOriginalName(), actor.getPlaceOfBirth()));
                actorService.updateById(actorUpdate);
                log.info("第{}个，共{}个", count++, list.size());
            } catch (Exception e) {
                log.error("eror is {}", actor.getId(), e);
            }
        }
    }


}
