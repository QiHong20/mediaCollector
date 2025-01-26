package com.qihong.model.vo;

import lombok.Data;

@Data
public class MovieInfoRequestVO {
    /**
     * 是否需要详情
     */
    private Boolean needInfo = false;

    private Integer movieFileId;
    /**
     * 是否需要演员数据
     */
    private Boolean needActor = false;
    /**
     * 是否需要预览数据
     */
    private Boolean needPreview = false;
    /**
     * 是否需要关联数据
     */
    private Boolean needRelation = false;
}
