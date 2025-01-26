package com.qihong.utils;

import com.baomidou.mybatisplus.core.incrementer.DefaultIdentifierGenerator;

public class UuidUtils {

    private static DefaultIdentifierGenerator defaultIdentifierGenerator = new DefaultIdentifierGenerator();

    public static Long getLongUuid() {
        return defaultIdentifierGenerator.nextId(null);
    }

    public static String getStringUuid() {
        return defaultIdentifierGenerator.nextUUID(null);
    }

}

