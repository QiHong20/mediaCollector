package com.qihong.model.constant;

public class SystemKey {


    public final static String BASE_NAME = "system";


    public static class Key {
        /**
         * 代理username
         */
        public final static String PROXY_USERNAME = "proxy.username";
        /**
         * 代理passowrd
         */
        public final static String PROXY_PASSWORD = "proxy.password";
        /**
         * 邮件host
         */
        public final static String MAIL_HOST = "mail.host";
        /**
         * 邮件port
         */
        public final static String MAIL_PORT = "mail.port";
        /**
         * 邮件username
         */
        public final static String MAIL_USERNAME = "mail.username";
        /**
         * 邮件passowrd
         */
        public final static String MAIL_PASSWORD = "mail.password";
        /**
         * 邮件接收者逗号分隔
         */
        public final static String MAIL_RECEIVER_LIST = "mail.receiver.list";

        /**
         * videoFileType
         */
        public final static String VIDEO_FILE_TYPE = "video.file.type";

        /**
         * 图片缓存路径
         */
        public final static String PREVIEW_CACHE_PATH = "preview.cache.path";
        /**
         * ffmpeg 路径
         */
        public final static String FFMPEG_PATH = "ffmpeg.path";
        public final static String FFPROBE_PATH = "ffprobe.path";
        public final static String FFMPEG_HARDWARE_SPEEDUP = "ffmpeg.hardware.speedup";
        /**
         * 图片预览数量
         */
        public final static String PREVIEW_AMOUNT_PATH = "preview.amount.path";
        /**
         * 预览类型
         */
        public final static String PREVIEW_TYPE = "preview.type";

        /**
         * 预览生成类型(随机，平均步长)
         */
        public final static String PREVIEW_GENERATE_TYPE = "preview.generate.type";
    }


}
