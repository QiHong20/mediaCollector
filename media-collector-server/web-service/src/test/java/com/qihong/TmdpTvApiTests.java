package com.qihong;

import com.qihong.service.TmdbTvScraperService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
@ActiveProfiles("qihong")
public class TmdpTvApiTests {


    @Autowired
    private TmdbTvScraperService tmdbTvScraperService;

//    @Test
//    public void searchTv() {
//        SearchPage<? extends BaseTvSearchVo> legal_high = tmdbTvScraperService.searchHandle("legal high", 1);
//
//        log.info("{}", JsonUtils.toJson(legal_high));
//
//    }
//
//    @Test
//    public void getMovieDetail() {
//        TmdbScraperService.TmdbApi.getMovieDetail(9470);
//
//    }
}
