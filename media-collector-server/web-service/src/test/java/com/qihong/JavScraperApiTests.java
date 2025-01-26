package com.qihong;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.qihong.model.entity.Actor;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.service.IActorService;
import com.qihong.service.api.JavMooApi;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("qihong")
@Slf4j
public class JavScraperApiTests {

    @Autowired
    private JavMooApi javMooApi;

    @Autowired
    private IActorService actorService;

    @Test
    public void javmooDetail() {
        List<Actor> list = actorService.list(new QueryWrapper<Actor>().eq("scraper_type", MovieScraperTypeEnum.TMDB.getType()).isNull("alias"));
        for (Actor actor : list) {
            try {
                actorService.refreshInfo(actor.getId());
            } catch (Exception e) {

            }
//            try {
//                Thread.sleep(5000);
//            } catch (Exception e) {
//
//            }
        }
    }
}
