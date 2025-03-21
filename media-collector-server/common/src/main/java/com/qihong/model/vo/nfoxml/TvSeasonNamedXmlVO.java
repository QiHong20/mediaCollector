package com.qihong.model.vo.nfoxml;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlText;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public class TvSeasonNamedXmlVO {
    /**
     * 第几季  从1 开始
     */
    @JacksonXmlProperty(isAttribute = true, localName = "number")
    private String number;

    @JacksonXmlText
    private String value;

}
