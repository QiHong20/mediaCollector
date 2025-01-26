package com.qihong.model.vo.baiduyun;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.model.vo.BaiduUserInfoVO;
import com.qihong.service.BaiDuYunService;
import com.qihong.utils.BeanUtils;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;

import java.util.Objects;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BdUserInfoResponseVO {
    /**
     * 百度帐号
     */
    @JsonProperty("baidu_name")
    private String baiduName;
    /**
     * 网盘帐号
     */
    @JsonProperty("netdisk_name")
    private String netdiskName;
    /**
     * 头像地址
     */
    @JsonProperty("avatar_url")
    private String avatarUrl;
    /**
     * 会员类型，0普通用户、1普通会员、2超级会员
     */
    @JsonProperty("vip_type")
    private Integer vipType;
    /**
     * 用户ID
     */
    private Long uk;


    /**
     * 错误码
     */
    private Integer errno;

    private String errmsg;


    @JsonIgnore
    public BaiduUserInfoVO toInfo() {
        return BeanUtils.copy(this, BaiduUserInfoVO.class);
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
