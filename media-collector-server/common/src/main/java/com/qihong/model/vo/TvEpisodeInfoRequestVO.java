package com.qihong.model.vo;

import lombok.Data;

@Data
public class TvEpisodeInfoRequestVO {
    /**
     * 是否需要详情
     */
    private Boolean needInfo = false;
    /**
     * 是否需要演员
     */
    private Boolean needActor = false;

    private Boolean needPreview = false;
}
