package com.qihong.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HtmlStringUtils {

    /**
     * 转换unicode字符
     *
     * @param input
     * @return
     */
    public static String replaceUnicode(String input) {
        Pattern pattern = Pattern.compile("(&#(\\d+))");
        Matcher matcher = pattern.matcher(input);
        char ch;
        String result = "";
        while (matcher.find()) {
            ch = (char) Integer.parseInt(matcher.group(2), 10);
            result = result + (ch + "");
        }
        return result;
    }
}
