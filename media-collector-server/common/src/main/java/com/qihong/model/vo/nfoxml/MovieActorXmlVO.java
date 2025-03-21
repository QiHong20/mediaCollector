package com.qihong.model.vo.nfoxml;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlText;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public class MovieActorXmlVO {
    private String name;
    private String role;
//    private String thumb;

    /**
     * 略缩图相关
     */
    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "thumb")
    private ThumbXmlVO thumb;

    //tmdbid
    private String tmdbid;
    //主页地址
    private String profile;


//    private String type;
}
