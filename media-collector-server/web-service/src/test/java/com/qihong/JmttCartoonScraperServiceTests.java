package com.qihong;

import com.qihong.model.vo.CartoonSearchVO;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.service.JmttCartoonScraperService;
import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
public class JmttCartoonScraperServiceTests {

    @Autowired
    private JmttCartoonScraperService jmttCartoonSpiderService;


    @Test
    public void test() {
        SearchPage<CartoonSearchVO> page = jmttCartoonSpiderService.search("女友", 1);
        log.info(JsonUtils.toJson(page));

    }
}
