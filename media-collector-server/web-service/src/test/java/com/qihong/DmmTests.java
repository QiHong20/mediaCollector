package com.qihong;

import com.qihong.model.vo.search.javlibrary.XXXSearchVo;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.service.api.DmmApi;
import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
@ActiveProfiles("qihong")
public class DmmTests {


    @Autowired
    private DmmApi dmmApi;

    @Test
    public void search() {
        SearchPage<XXXSearchVo> data = dmmApi.searchMovie("miaa726", 1);

        log.info("{}", JsonUtils.toJson(data));

    }


    @Test
    public void getDetail() {
        XXXSearchVo detail = dmmApi.getDetail("https://www.dmm.co.jp/mono/dvd/-/detail/=/cid=1star919/?i3_ref=search&i3_ord=1");

        log.info("{}", JsonUtils.toJson(detail));

    }


}
