package com.qihong.model.vo;

import com.qihong.utils.SystemUtils;
import lombok.Data;

import java.util.Date;

@Data
public class MemoryUseReportVO {
    private Double total;

    private Double applicationUsed;

    private Double systemUsed;

    private Date time;

    public static MemoryUseReportVO from(SystemUtils.MemoryUseRateVO memoryUseRateVO) {
        MemoryUseReportVO memoryUseReportVO = new MemoryUseReportVO();

        memoryUseReportVO.setApplicationUsed(memoryUseRateVO.getApplicationUsed() / (double) 1024 / 1024);
        memoryUseReportVO.setSystemUsed(memoryUseRateVO.getSystemUsed() / (double) 1024 / 1024);
        memoryUseReportVO.setTotal(memoryUseRateVO.getTotal() / (double) 1024 / 1024);
        memoryUseReportVO.setTime(memoryUseRateVO.getTime());
        return memoryUseReportVO;
    }
}
