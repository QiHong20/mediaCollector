package com.qihong.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class NetworkDomainResponseVO {
    /**
     * 域名列表
     */
    private List<String> domainList;
    /**
     * 状态  0 未开启  1 获取成功  2获取成功但是缺几个
     */
    private Integer status = 0;
}
