package com.qihong.model.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserAuthenticationVO {

    private Integer id;
    /**
     * 用户名
     */
    private String username;

    /**
     *  1 超级管理员
     */
    private Integer type;


    private Boolean showNsfw;

    private String token;

}
