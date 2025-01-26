package com.qihong.model.vo.baiduyun;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.qihong.model.vo.BaiduNetdiskInfoVO;
import com.qihong.service.BaiDuYunService;
import com.qihong.utils.BeanUtils;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class BaiduNetdiskInfoResponseVO {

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

    /**
     * 错误码
     */
    private Integer errno;

    private String errmsg;

    @JsonIgnore
    public BaiduNetdiskInfoVO toInfo() {
        return BeanUtils.copy(this, BaiduNetdiskInfoVO.class);
    }

    public boolean isSuccess() {
        if (Objects.equals(errno, -1) || Objects.equals(errno, 111) || Objects.equals(errno, -6)) {
            BaiDuYunService bean = SpringContextUtils.getBean(BaiDuYunService.class);
            bean.refreshAccessToken();
            throw new BaiDuYunService.BaiduTokenExpiredException();
        }

        return Objects.equals(errno, 0);
    }
}
