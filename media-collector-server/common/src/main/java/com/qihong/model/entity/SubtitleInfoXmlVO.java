package com.qihong.model.entity;

import com.qihong.utils.BeanUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public class SubtitleInfoXmlVO {

    private String language;
    private String languageTitle;


    private Date createTime;

    private Date updateTime;


    public static SubtitleInfoXmlVO from(SubtitleInfo subtitleInfo) {
        return BeanUtils.copy(subtitleInfo, SubtitleInfoXmlVO.class);
    }
}
