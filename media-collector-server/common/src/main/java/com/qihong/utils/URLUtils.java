package com.qihong.utils;

import lombok.extern.slf4j.Slf4j;

import java.io.File;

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
}
