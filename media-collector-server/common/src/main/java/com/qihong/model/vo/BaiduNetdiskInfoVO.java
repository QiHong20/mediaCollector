package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BaiduNetdiskInfoVO {
    /**
     * 总空间大小，单位B
     */
    private Long total;
    /**
     * 7天内是否有容量到期
     */
    private Boolean expire;
    /**
     * 已使用大小，单位B
     */
    private Long used;
    /**
     * 剩余大小，单位B
     */
    private Long free;
}
