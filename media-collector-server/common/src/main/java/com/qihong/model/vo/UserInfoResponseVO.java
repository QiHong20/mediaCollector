package com.qihong.model.vo;

import lombok.Data;

import java.util.Date;

@Data
public class UserInfoResponseVO {
    private String username;

    private Date createTime;

    private UserStatisticsVO userStatistics;
}
