package com.qihong.model.vo.nfoxml;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlText;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class TvSeasonThumbXmlVO {
    @JacksonXmlProperty(isAttribute = true, localName = "aspect")
    private String aspect;

    @JacksonXmlProperty(isAttribute = true, localName = "season")
    private String season;

    @JacksonXmlProperty(isAttribute = true, localName = "type")
    private String type;

    @JacksonXmlText
    private String value;
}
