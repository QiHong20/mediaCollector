package com.qihong.model.vo;

import lombok.Data;

@Data
public class UserEntityViewConfigVO {
    /**
     * 字幕id
     */
    private Integer subtitleId;
    /**
     * 播放速度
     */
    private Double playRate = 1.0;
}
