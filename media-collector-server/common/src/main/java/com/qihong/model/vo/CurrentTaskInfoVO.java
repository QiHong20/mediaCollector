package com.qihong.model.vo;

import lombok.Data;

@Data
public class CurrentTaskInfoVO {
    private Integer peerAmount;

    private Integer seedAmount;
    /**
     * 已完成块数量
     */
    private Integer pieceAmount;
    private Integer completeAmount;

    private Integer uploadAmount;
    private Integer connectionAmount;
    private Float progress;
}
