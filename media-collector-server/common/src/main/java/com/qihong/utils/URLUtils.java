package com.qihong.utils;

import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Slf4j
public class URLUtils {
    //TODO 待完善
    public static String getName(String url) {
        try {
//            URI uri = new URI(url);
//            return uri.getRawPath();
            return new File(url).getName();
        } catch (Exception e) {
            log.error("error is ", e);
            throw new RuntimeException(e);
        }
    }

    public static String encode(String text) {
        String encoded = URLEncoder.encode(text, StandardCharsets.UTF_8);
        encoded =encoded.replace("+","%20"); // 替换 + 为 %20
        return encoded;

    }
}
