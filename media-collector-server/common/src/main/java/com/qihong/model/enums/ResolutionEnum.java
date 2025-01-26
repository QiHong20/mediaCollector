package com.qihong.model.enums;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public enum ResolutionEnum {
    Resolution_8K(7680L * 4320L, "8K"),
//    Resolution_4K(3840L * 2160L, "4K"),
    Resolution_4K(3840L * 1600L, "4K"),

    Resolution_2K(2560 * 1440L, "2K"),
    Resolution_1080p(1920 * 1080L, "1080P"),
    Resolution_720p(1280 * 720L, "720P"),
    Resolution_576p(720 * 576L, "576P"),
    Resolution_480p(854 * 480L, "480P"),
    Resolution_360p(640 * 360L, "360P"),
    Resolution_240p(426 * 240L, "240P"),
    Resolution_QVGA(352 * 240L, "QVGA");

    private final static Logger logger = LoggerFactory.getLogger(ResolutionEnum.class);
    private static final Map<Long, ResolutionEnum> DICT = new HashMap<Long, ResolutionEnum>();
    public static final Map<String, ResolutionEnum> VALUES_MAP = new HashMap<String, ResolutionEnum>();
    public static final List<ResolutionEnum> imageTypes = new ArrayList<>();
    public static final List<ResolutionEnum> videoTypes = new ArrayList<>();

    private Long resolution = null;
    private String name = null;

    static {

        for (ResolutionEnum item : values()) {
            DICT.put(item.resolution, item);
            VALUES_MAP.put(item.name, item);
        }
    }


    public static List<ResolutionEnum> getImageTypes() {
        return Collections.unmodifiableList(imageTypes);
    }

    public static List<ResolutionEnum> getVideoTypes() {
        return Collections.unmodifiableList(videoTypes);
    }

    ResolutionEnum(Long value, String name) {
        this.resolution = value;
        this.name = name;
    }

    public static String getResolutionPretty(Integer width, Integer height) {
        long resolution = (long) width * height;
        String name = "未知:" + width + "X" + height;
        ;
        List<ResolutionEnum> list = Arrays.stream(ResolutionEnum.values()).sorted((a, b) -> Math.toIntExact(a.resolution - b.resolution)).toList();
        for (ResolutionEnum resolutionEnum : list) {
            if (resolution >= resolutionEnum.resolution) {
                name = resolutionEnum.name;
            } else {
                return name;
            }
        }
        return name;

    }
    public static ResolutionEnum parse(Integer type) {
        ResolutionEnum found = DICT.get(type);
        if (found == null) {
            logger.error("未知的文件类型");
            throw new RuntimeException("未知的文件类型");
        }
        return found;
    }

    public static ResolutionEnum parseByMessage(String message) {

        try {
            ResolutionEnum found = VALUES_MAP.get(message);
            return found;
        } catch (NullPointerException ex) {
            logger.debug("Failed to parse the value: " + message, ex);

            return null;
        }
    }

    public Long getResolution() {
        return resolution;
    }

    public String getName() {
        return name;
    }


}
