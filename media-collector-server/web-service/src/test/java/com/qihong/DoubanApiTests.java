package com.qihong;

import com.qihong.model.vo.DoubanDetailVO;
import com.qihong.model.vo.search.douban.DoubanMovieSearchVo;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.service.DoubanApi;
import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
@ActiveProfiles("qihong")
public class DoubanApiTests {


    @Autowired
    private DoubanApi doubanApi;

    @Test
    public void searchTv() {
        SearchPage<DoubanMovieSearchVo> doubanMovieSearchVoSearchPage = doubanApi.searchMovie("1", 1);

        log.info("{}", JsonUtils.toJson(doubanMovieSearchVoSearchPage));

    }


    @Test
    public void getDetail() {
        DoubanDetailVO movieDetail = doubanApi.getMovieDetail(4925398);

        log.info("{}", JsonUtils.toJson(movieDetail));

    }


}
