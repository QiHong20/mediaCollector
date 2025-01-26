package com.qihong.utils;

import org.apache.commons.lang3.StringUtils;
import org.mozilla.universalchardet.UniversalDetector;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public final class SubUtils {

    /**
     * 0:00:01.99 转换成ms
     *
     * @param time 日期
     * @return 毫秒数
     */
    public static long computeTime(String time) {
        String[] times = StringUtils.split(time, ":");
        int hour = Integer.parseInt(times[0]);
        int minutes = Integer.parseInt(times[1]);
        double second = Double.parseDouble(times[2]);
        return hour * 60 * 60 * 1000 + minutes * 60 * 1000 + (long) (second * 1000);
    }

    /**
     * {\blur3}{\i1}Alita!{\i}  这种字幕转换成Alita
     *
     * @param subText 带特效的字幕
     * @return 字幕内容
     */
    public static String getAssContent(String subText) {
        return subText.replaceAll("\\{.+?\\}", "");
    }

    /**
     * 获取文件编码
     *
     * @param file 字幕文件
     * @return 文件编码
     * @throws IOException 异常
     */
    public static String getFileEncoding(File file) throws IOException {

        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buf = new byte[4096];
            UniversalDetector detector = new UniversalDetector(null);

            int nread;
            while ((nread = fis.read(buf)) > 0 && !detector.isDone()) {
                detector.handleData(buf, 0, nread);
            }
            detector.dataEnd();
            String encoding = detector.getDetectedCharset();
            detector.reset();
            if (encoding != null) {
                return encoding;
            } else {
                System.err.println("No encoding detected.");
                throw new RuntimeException("No encoding detected.");
            }
        }

    }
}
