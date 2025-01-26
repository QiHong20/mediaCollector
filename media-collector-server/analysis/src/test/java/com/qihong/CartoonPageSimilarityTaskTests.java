package com.qihong;

import com.qihong.task.CartoonPageSimilarityTask;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
public class CartoonPageSimilarityTaskTests {

    @Autowired
    private CartoonPageSimilarityTask cartoonPageSimilarityTask;

    @Test
    public void cartoonSimilarity() {
        cartoonPageSimilarityTask.cartoonPageSimilarity();
    }
}
