package com.qihong.model.vo;

import lombok.Data;

@Data
public class ShareWebDavConfigVO {
    /**
     * 是否启用
     */
    private Boolean enabled=true;
    /**
     * 是否需要鉴权
     */
    private Boolean userAuth=true;
}
