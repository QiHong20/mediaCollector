package com.qihong.convert;

public interface SubtitlesConverter {

    String convert(String content, SubtitlesType targetType);

    enum SubtitlesType {
        ASS, SRT
    }
}
