//package com.qihong;
//
//import com.github.benmanes.caffeine.cache.CacheLoader;
//import com.github.benmanes.caffeine.cache.Caffeine;
//import com.github.benmanes.caffeine.cache.LoadingCache;
//import com.github.benmanes.caffeine.cache.Weigher;
//import lombok.extern.slf4j.Slf4j;
//
//import java.util.HashMap;
//import java.util.Map;
//import java.util.concurrent.ExecutionException;
//
//@Slf4j
//public class CaffeineCacheTests {
//
//
//    public static void main(String[] args) throws ExecutionException {
//        Map<String, Integer> key2Weight = new HashMap<>();
//        key2Weight.put("1", 1);
//        key2Weight.put("2", 2);
//        key2Weight.put("3", 3);
//        key2Weight.put("4", 4);
//        key2Weight.put("5", 5);
//        key2Weight.put("6", 6);
//        LoadingCache<String, Integer> cache = Caffeine.newBuilder()
//                .maximumWeight(6)
//                .weigher((Weigher<String, Integer>) (key, value) -> {
//                    return value;
//                })
//                .removalListener((key, value, cause) -> {
//                    log.info("{} 删除,cause is {}", key, cause);
//                })
//                .evictionListener((key, value, cause) -> {
//                    log.info("{} 删除,cause is {}", key, cause);
//                })
//                .build(key2Weight::get);
//
//        cache.get("4");
//        cache.get("3");
//        cache.get("2");
//        cache.get("1");
//        cache.get("5");
//        cache.get("6");
//    }
//}
