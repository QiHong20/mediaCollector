package com.qihong.model.entity;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.qihong.utils.BeanUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public class VideoInfoXmlVO {

    private String codec;
    private String aspect;
    private Integer width;
    private Integer height;
    @JacksonXmlProperty(localName = "durationinseconds")
    private Long durationInSeconds;
    @JacksonXmlProperty(localName = "stereomode")
    private String stereoMode;


    public static VideoInfoXmlVO from(VideoInfo videoInfo) {
        return BeanUtils.copy(videoInfo, VideoInfoXmlVO.class);
    }
}
