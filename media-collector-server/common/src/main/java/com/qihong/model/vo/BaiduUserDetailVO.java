package com.qihong.model.vo;

import lombok.Data;

@Data
public class BaiduUserDetailVO {
    public boolean isBinded = false;

    private BaiduUserInfoVO userInfo;

    private BaiduNetdiskInfoVO netdiskInfo;
}
