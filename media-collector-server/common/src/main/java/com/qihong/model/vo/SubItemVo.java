package com.qihong.model.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public class SubItemVo {
    private String startTime;
    private String endTime;
    private long start;
    private long end;
    private String content;
}
