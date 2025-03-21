package com.qihong.model.vo.nfoxml;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import lombok.Data;

import java.util.List;

@Data
public class FanartThumbXmlVO {
    @JacksonXmlElementWrapper(useWrapping = false)
    private List<String> thumb;
}
