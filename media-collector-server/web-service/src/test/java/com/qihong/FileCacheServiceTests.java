package com.qihong;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.Weigher;
import com.qihong.service.CommonFileCacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
public class FileCacheServiceTests {

    @Autowired
    private CommonFileCacheService commonFileCacheService;


//    @Test
//    public void generateNfoText() {
//        byte[] bytes = fileCacheService.get("123");
//        bytes = fileCacheService.get("123");
//        bytes = fileCacheService.get("123");
//        bytes = fileCacheService.get("123");
//        bytes = fileCacheService.get("123");
//    }


    public static void main(String[] args) throws ExecutionException {
        Map<String, Integer> key2Weight = new HashMap<>();
        key2Weight.put("1", 1);
        key2Weight.put("2", 2);
        key2Weight.put("3", 3);
        key2Weight.put("4", 4);
        key2Weight.put("5", 5);
        LoadingCache<String, Integer> cache = CacheBuilder.newBuilder()
                .maximumWeight(12)
                .weigher((Weigher<String, Integer>) (key, value) -> value)
                .removalListener(notification -> {
                    log.info("{} 删除,cause is {}", notification.getKey(), notification.getCause());
                })
                .build(new CacheLoader<String, Integer>() {
                    public Integer load(String key) {
                        return key2Weight.get(key);
                    }
                });

        cache.get("4");
        cache.get("3");
        cache.get("2");
        cache.get("1");
        cache.get("5");
    }


}
