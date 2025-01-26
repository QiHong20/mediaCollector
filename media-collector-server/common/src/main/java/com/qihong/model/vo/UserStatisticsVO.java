package com.qihong.model.vo;

import lombok.Data;

@Data
public class UserStatisticsVO {
    private Integer userId;
    private Integer movieAmount = 0;
    private Integer tvAmount = 0;
    private Integer tvEpisodeAmount = 0;
    private Integer cartoonAmount = 0;
}
