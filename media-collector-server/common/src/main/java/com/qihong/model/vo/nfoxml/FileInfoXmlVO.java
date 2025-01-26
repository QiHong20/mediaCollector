package com.qihong.model.vo.nfoxml;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.qihong.model.entity.SubtitleInfoXmlVO;
import com.qihong.model.entity.VideoInfoXmlVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class FileInfoXmlVO {
    private VideoInfoXmlVO video;
    @JacksonXmlElementWrapper(useWrapping = false)
    private List<AudioInfoXmlVO> audio;
    @JacksonXmlElementWrapper(useWrapping = false)
    private List<SubtitleInfoXmlVO> subtitle;
}
