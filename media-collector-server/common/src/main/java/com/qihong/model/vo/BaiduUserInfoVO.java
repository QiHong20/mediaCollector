package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.Objects;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BaiduUserInfoVO {
    /**
     * 百度帐号
     */
    private String baiduName;
    /**
     * 网盘帐号
     */
    private String netdiskName;
    /**
     * 头像地址
     */
    private String avatarUrl;
    /**
     * 会员类型，0普通用户、1普通会员、2超级会员
     */
    private Integer vipType;
    /**
     * 用户ID
     */
    private Long uk;

    @JsonIgnore
    public int getPartSize() {
        if (Objects.equals(vipType, 1)) {
            return 16 * 1024 * 1024;
        } else if (Objects.equals(vipType, 2)) {
            return 32 * 1024 * 1024;
        }
        return 4 * 1024 * 1024;
    }

    @JsonIgnore
    public long getMaxSize() {
        if (Objects.equals(vipType, 1)) {
            return (long) 1024 * 1024 * 10 * 1024;
        } else if (Objects.equals(vipType, 2)) {
            return (long) 1024 * 1024 * 20 * 1024;
        }
        return (long) 1024 * 1024 * 4 * 1024;
    }

    /**
     * 获取一个文件最多的分片数
     */
    @JsonIgnore
    public long getMaxPartAmount() {
        return getMaxSize() / getPartSize();
    }
}
