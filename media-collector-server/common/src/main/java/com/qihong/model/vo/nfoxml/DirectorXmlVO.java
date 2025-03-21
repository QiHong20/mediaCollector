package com.qihong.model.vo.nfoxml;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlText;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class DirectorXmlVO {

    @JacksonXmlProperty(isAttribute = true, localName = "tmdbid")
    private String tmdbid;

    @JacksonXmlText
    private String value;
}
