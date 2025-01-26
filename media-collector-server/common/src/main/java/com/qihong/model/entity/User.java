package com.qihong.model.entity;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName user
 */
@TableName(value = "user")
@Data
public class User implements Serializable {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 用户名
     */
    private String username;


    /**
     * 密码
     */
    private String password;
    /**
     * 二次登陆code
     */
    private String code;

    /**
     * 邮箱
     */
    private String email;

    private String showNsfwCode;
    /**
     *  1 超级管理员
     */
    private Integer type;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;


    @JsonIgnore
    @TableField(exist = false)
    private DecodedJWT decodedJWT;


    @JsonIgnore
    @TableField(exist = false)
    private String uuid;

    @JsonIgnore
    @TableField(exist = false)
    private Boolean showNsfw = false;


}
