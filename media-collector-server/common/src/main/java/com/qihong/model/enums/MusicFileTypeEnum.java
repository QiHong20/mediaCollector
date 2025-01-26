package com.qihong.model.enums;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public enum MusicFileTypeEnum {
    /**
     * 视频文件
     */
    VIDEO(0, "视频文件"),
    /**
     * 字幕文件
     */
    SUBTITLE(1, "字幕文件"),
    /**
     * 预告片
     */
    TRAILER(2, "预告片"),
    /**
     * 海报
     */
    POSTER(3, "海报"),
    /**
     * NFO文件
     */
    NFO(4, "NFO文件"),
    /**
     * 光盘封面图
     */
    DISC(5, "光盘封面"),
    /**
     * logo
     */
    LOGO(6, "logo"),
    /**
     * 横幅图
     */
    BANNER(7, "横幅图"),
    /**
     * 同人画
     * 粉丝 艺术图片
     */
    FANART(8, "同人画"),
    /**
     * 原稿海报
     */
    KEYART(9, "原稿海报"),
    /**
     * 略缩图
     */
    THUMB(10, "略缩图"),
    /**
     * 清晰的标志
     */
    CLEAR_LOGO(11, "清晰标志"),
    /**
     * 护套封面
     */
    JACKET_IMG(12, "护套封面"),
    /**
     * 电影图片
     * 与poster的区别在于poster文件为xxx-poster.jpg 而电影图片为[movieName].jpg
     */
    MOVIE_IMAGE(13, "电影图片"),
    /**
     * 背景图片
     */
    BACKGROUND(14, "背景图片"),
    /**
     * 音乐文件
     */
    MUSIC(15, "音乐文件"),
    UNKNOWN(99, "未知");
//    PREVIEW_SET_ZIP(91, "预览图集合zip");

    private final static Logger logger = LoggerFactory.getLogger(MusicFileTypeEnum.class);
    private static final Map<Integer, MusicFileTypeEnum> DICT = new HashMap<Integer, MusicFileTypeEnum>();
    public static final Map<String, MusicFileTypeEnum> VALUES_MAP = new HashMap<String, MusicFileTypeEnum>();
    public static final List<MusicFileTypeEnum> imageTypes = new ArrayList<>();

    private Integer type = null;
    private String message = null;

    static {

        for (MusicFileTypeEnum item : values()) {
            DICT.put(item.type, item);
            VALUES_MAP.put(item.message, item);
        }
        imageTypes.add(MOVIE_IMAGE);
        imageTypes.add(JACKET_IMG);
        imageTypes.add(CLEAR_LOGO);
        imageTypes.add(THUMB);
        imageTypes.add(KEYART);
        imageTypes.add(FANART);
        imageTypes.add(BANNER);
        imageTypes.add(LOGO);
        imageTypes.add(DISC);
        imageTypes.add(POSTER);
        imageTypes.add(BACKGROUND);
    }


    public static List<MusicFileTypeEnum> getImageTypes() {
        return Collections.unmodifiableList(imageTypes);
    }

    MusicFileTypeEnum(Integer value, String message) {
        this.type = value;
        this.message = message;
    }

    public static MusicFileTypeEnum parse(Integer type) {
        MusicFileTypeEnum found = DICT.get(type);
        if (found == null) {
            logger.error("未知的文件类型");
            throw new RuntimeException("未知的文件类型");
        }
        return found;
    }

    public static MusicFileTypeEnum parseByMessage(String message) {

        try {
            MusicFileTypeEnum found = VALUES_MAP.get(message);
            return found;
        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + message, ex);

            return null;
        }
    }

    public Integer getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }
}
