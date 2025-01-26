package com.qihong.utils;

import com.qihong.model.entity.Movie;
import com.qihong.model.vo.rule.FileSize;
import com.qihong.model.vo.rule.Resolution;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

@Slf4j
public class RuleUtils {

    public static Object get(Object o, String type) {
        if (o instanceof Movie movie) {
            switch (type) {
                case "Resolution" -> {
                    return movie.getMovieFiles().stream()
                            .filter(v -> Objects.equals(v.getType(), 0))
                            .map(v -> {
                                Resolution resolution = new Resolution();
                                resolution.setResolution(v.getWidth() * (long) v.getHeight());
                                resolution.setWidth(v.getWidth());
                                resolution.setHeight(v.getHeight());
                                return resolution;
                            }).findFirst().orElse(null);
                }
                case "VideoFile" -> {
                    return movie.getMovieFiles().stream()
                            .filter(v -> Objects.equals(v.getType(), 0))
                            .map(v -> {
                                FileSize fileSize = new FileSize();
                                fileSize.setFileSize(v.getFileSize());
                                return fileSize;
                            }).findFirst().orElse(null);
                }
                default -> throw new RuntimeException("暂不支持");
            }

        } else {
            throw new RuntimeException("暂不支持");
        }

    }
}


