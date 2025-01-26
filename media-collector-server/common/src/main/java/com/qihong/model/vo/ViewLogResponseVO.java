package com.qihong.model.vo;

import com.qihong.model.entity.ViewLog;
import com.qihong.utils.BeanUtils;
import com.qihong.utils.DateUtils;
import lombok.Data;

import java.util.Date;

@Data
public class ViewLogResponseVO {


    /**
     * 观看时间
     */
    private Date startTime;

    /**
     * 结束时间
     */
    private Date endTime;


    private String username;

    /**
     * 观看的秒数
     */
    private Integer viewedSeconds;

    /**
     * 平台
     */
    private String platform;
    /**
     * 设备名称
     */
    private String deviceName;

    private String os;
    public static ViewLogResponseVO from(ViewLog viewLog) {
        ViewLogResponseVO copy = BeanUtils.copy(viewLog, ViewLogResponseVO.class);
        copy.setViewedSeconds(DateUtils.secondsBetween(viewLog.getStartTime(), viewLog.getEndTime()));
        return copy;
    }
}
