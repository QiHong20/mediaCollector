package com.qihong;

import com.qihong.model.vo.TmdbActorImagesVO;
import com.qihong.model.vo.search.tmdb.TmdbActorDetailVO;
import com.qihong.model.vo.search.tmdb.TmdbActorTranslationVO;
import com.qihong.service.TmdbBaseApi;
import com.qihong.utils.JsonUtils;
import com.qihong.utils.TextUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, classes = Application.class)
@ActiveProfiles("qihong")
@Slf4j
public class TmdpApiTests {


    @Autowired
    private TmdbBaseApi tmdbBaseApi;

    @Test
    public void getActorDetail() {
        TmdbActorDetailVO actorDetail = tmdbBaseApi.getActorDetail(10912);
        for (String alsoKnownA : actorDetail.getAlsoKnownAs()) {

            if (TextUtils.isSimpleChinese(alsoKnownA)) {
                log.info(alsoKnownA);
                break;
            }

        }
        log.info("{}", JsonUtils.toJson(actorDetail));

    }

    @Test
    public void getActorCombinedCredits() {
        String actorDetail = tmdbBaseApi.getActorCombinedCredits(10912);
        log.info("{}", actorDetail);

    }


    @Test
    public void getActorImages() {
        TmdbActorImagesVO actorImages = tmdbBaseApi.getActorImages(10912);
        log.info("{}", JsonUtils.toJson(actorImages));
    }

    @Test
    public void getMovieImages() {
        String actorImages = tmdbBaseApi.getMovieImages(40394);
        log.info("{}", JsonUtils.toJson(actorImages));
    }

    @Test
    public void getActorDetailTranslation() {
        TmdbActorTranslationVO actorDetailTranslation = tmdbBaseApi.getActorDetailTranslation(3223);
        log.info("{}", JsonUtils.toJson(actorDetailTranslation));
    }


}
