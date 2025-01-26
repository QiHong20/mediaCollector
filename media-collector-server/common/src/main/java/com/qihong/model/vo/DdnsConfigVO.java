package com.qihong.model.vo;

import lombok.Data;

@Data
public class DdnsConfigVO {
    /**
     * 域名
     */
    private String domain;
    /**
     * 1 阿里云
     */
    private Integer serviceType;

    private String appKey;

    private String appSecret;
    /**
     * 是否ipv6
     */
    private Boolean isIpv6;
    /**
     * 资源分发加速
     */
    private Boolean lanResourceAcceleration;

    private Boolean disabled;
}
