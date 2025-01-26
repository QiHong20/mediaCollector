package com.qihong.model.vo;

import lombok.Data;

@Data
public class TvInfoRequestVO {
    /**
     * 是否需要详情
     */
    private Boolean needInfo = false;
    /**
     * 是否需要演员
     */
    private Boolean needActor = false;

    /**
     * 是否需要关联数据
     */
    private Boolean needRelation = false;
}
