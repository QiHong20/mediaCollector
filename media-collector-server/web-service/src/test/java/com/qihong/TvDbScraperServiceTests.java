package com.qihong;

import com.qihong.service.TvDbScraperService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
public class TvDbScraperServiceTests {

    @Autowired
    private TvDbScraperService tvDbScraperService;


//    @Test
//    public void test() {
//        SearchPage<? extends BaseTvSearchVo> res = tvDbScraperService.search("1", 1);
//        log.info(JsonUtils.toJson(res));
//
//    }
}
