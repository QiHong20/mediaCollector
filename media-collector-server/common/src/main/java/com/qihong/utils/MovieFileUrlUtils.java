package com.qihong.utils;

import java.util.Objects;

public class MovieFileUrlUtils {


//    /**
//     * @param uuid uuid
//     * @param type 1 base64 2 二进制
//     */
//    public static String getPreviewUrl(String uuid, Integer type) {
//        if (Objects.equals(type, 1)) {
//            return "/movie/preview/base64/" + uuid;
//        } else {
//            return "/movie/preview/byte/" + uuid;
//
//        }
//    }

    /**
     * @param uuid uuid
     * @param type 1 base64 2 二进制
     */
    public static String getResourceUrl(String uuid, Integer type) {
        if (Objects.equals(type, 1)) {
            return "/resource/base64/" + uuid;
        } else {
            return "/resource/byte/" + uuid;

        }
    }


}
