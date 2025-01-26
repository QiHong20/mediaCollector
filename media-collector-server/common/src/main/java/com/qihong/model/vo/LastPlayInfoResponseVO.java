package com.qihong.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class LastPlayInfoResponseVO {
    private Integer movieFileId;

    private String time;

    private Integer width;

    private Integer height;
    /**
     * 时长 单位秒
     */
    private Long duration;

    private String title;

}


