package com.qihong.model.vo;

import lombok.Data;

@Data
public class UserLoginResponseVO {
    private Integer userId;
    private String token;
    private String username;
    private String uuid;
}
