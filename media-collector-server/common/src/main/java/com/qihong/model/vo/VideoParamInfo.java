package com.qihong.model.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public class VideoParamInfo {
    public String videoCodec;
    private String audioCodec;
    private double aspect;
    private int width;
    private int height;
    private long durationinseconds;
    private int channels;
}
