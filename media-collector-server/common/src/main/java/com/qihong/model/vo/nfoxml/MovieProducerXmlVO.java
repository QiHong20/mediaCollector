package com.qihong.model.vo.nfoxml;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public class MovieProducerXmlVO {

    private String name;
    private String role;

    private Integer producerId;
    @JacksonXmlProperty(localName = "thumb")
    private String thumb;

}
