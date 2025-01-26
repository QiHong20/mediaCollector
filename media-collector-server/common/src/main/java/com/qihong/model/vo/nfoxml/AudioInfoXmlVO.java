package com.qihong.model.vo.nfoxml;

import com.qihong.model.entity.AudioInfo;
import com.qihong.utils.BeanUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public class AudioInfoXmlVO {


    private String codec;
    private String language;
    private Integer channels;


    private Integer index;

    private Date createTime;

    private Date updateTime;

    public static AudioInfoXmlVO from(AudioInfo audioInfo) {
        return BeanUtils.copy(audioInfo, AudioInfoXmlVO.class);
    }
}
