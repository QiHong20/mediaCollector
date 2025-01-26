package com.qihong.model.vo;

import lombok.Data;

@Data
public class CartoonInfoRequestVO {
    /**
     * 是否需要详情
     */
    private Boolean needInfo = false;
    /**
     * 是否需要预览
     */
    private Boolean needPreview = false;

    /**
     * 是否需要关联数据
     */
    private Boolean needRelation = false;
}
