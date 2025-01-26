package com.qihong.model.vo;

import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.SubtitleInfo;
import com.qihong.model.enums.SubtitleSourceEnum;
import com.qihong.model.enums.SubtitleTypeEnum;
import lombok.Data;

@Data
public class MovieFileSubtitleVO {
    /**
     * 字幕名称
     */
    private String name;
    /**
     * @see SubtitleSourceEnum#getType()
     */
    private Integer source;
    /**
     * @see SubtitleTypeEnum#getType()
     */
    public Integer type;

    private Integer id;

    public static MovieFileSubtitleVO from(SubtitleInfo subtitleInfo) {
        MovieFileSubtitleVO movieFileSubtitleVO = new MovieFileSubtitleVO();
        movieFileSubtitleVO.setSource(subtitleInfo.getSource());
        movieFileSubtitleVO.setName(subtitleInfo.getLanguage() + (subtitleInfo.getLanguageTitle() != null ? " - " + subtitleInfo.getLanguageTitle() : ""));
        movieFileSubtitleVO.setId(subtitleInfo.getId());
        return movieFileSubtitleVO;

    }


    public static MovieFileSubtitleVO from(MovieFile movieFile) {
        MovieFileSubtitleVO movieFileSubtitleVO = new MovieFileSubtitleVO();
        movieFileSubtitleVO.setSource(SubtitleSourceEnum.EXTERNAL.getType());
        movieFileSubtitleVO.setName(movieFile.getFileName());
        movieFileSubtitleVO.setId(movieFile.getId());
        return movieFileSubtitleVO;
    }
}
