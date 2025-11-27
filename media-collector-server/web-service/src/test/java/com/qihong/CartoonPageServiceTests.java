package com.qihong;

import com.qihong.service.IMovieFileService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
public class CartoonPageServiceTests {

    @Autowired
    private IMovieFileService cartoonPageService;

//    @Test
//    public void download() throws InterruptedException {
//        cartoonPageService.download(107999);
//        Thread.sleep(100000);
//    }
}
