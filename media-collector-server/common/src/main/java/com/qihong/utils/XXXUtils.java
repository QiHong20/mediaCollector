package com.qihong.utils;

import lombok.extern.slf4j.Slf4j;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author qihong
 */
@Slf4j
public class XXXUtils {
    private static final Pattern videoIdPattern = Pattern.compile("([a-zA-Z]+?)\\s*?-?\\s*?(\\d{2,})");

    public static String getXXXId(String fileName) {
        String xxxId = "";
        Matcher matcher = videoIdPattern.matcher(fileName);
        while (matcher.find()) {
            xxxId = matcher.group(1) + "-" + matcher.group(2);
            return xxxId;
        }
        return xxxId;
    }

}
