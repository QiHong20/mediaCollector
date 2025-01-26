package com.qihong.utils;

import org.apache.commons.lang3.StringUtils;

public class CartoonUtils {
    /**
     * 获取漫画页文件名
     *
     * @param cartoonFileName 漫画名
     * @param sort            漫画页的排序（第几张）
     * @return
     */
    public static String getCartoonPageFileName(String cartoonFileName, Integer sort, String sourceFileName) {
        String tail = "";
        if (StringUtils.isEmpty(sourceFileName)) {
            tail = ".jpg";
        } else {
            tail = FileUtils.getSuffixName(sourceFileName);
        }
        return String.format("%s - %04d%s", cartoonFileName, sort, tail);
//        cartoonFileName + " - " + sort + FileUtils.getSuffixName(sourceFileName);
    }
}
