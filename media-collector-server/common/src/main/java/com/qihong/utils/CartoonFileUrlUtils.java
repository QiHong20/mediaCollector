package com.qihong.utils;

import java.util.Objects;

public class CartoonFileUrlUtils {

    /**
     * @param uuid uuid
     * @param type 1 base64 2 二进制
     */
    public static String getPageUrl(String uuid, Integer type) {
        if (Objects.equals(type, 1)) {
            return "/cartoonPage/base64/" + uuid;
        } else {
            return "/cartoonPage/byte/" + uuid;

        }
    }




}
