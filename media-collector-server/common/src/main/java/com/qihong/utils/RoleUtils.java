package com.qihong.utils;

import org.apache.commons.lang3.StringUtils;

public class RoleUtils {
    /**
     * 是否导演
     *
     * @param role
     */
    public static boolean isDirector(String role) {
        return StringUtils.equalsIgnoreCase(role, "director");
    }

    /**
     * 是否编剧
     *
     * @param role
     */
    public static boolean isWriter(String role) {
        return StringUtils.equalsIgnoreCase(role, "Writer") || StringUtils.equalsIgnoreCase(role, "Screenplay");
    }

}
