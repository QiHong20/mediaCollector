package com.qihong;

import com.qihong.model.vo.CartoonSearchVO;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.service.EHentaiCartoonScraperService;
import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
public class EHentaiCartoonScraperServiceTests {

    @Autowired
    private EHentaiCartoonScraperService eHentaiCartoonScraperService;


    @Test
    public void test() {
        SearchPage<CartoonSearchVO> page = eHentaiCartoonScraperService.search("", 1);
        log.info(JsonUtils.toJson(page));

    }
}
