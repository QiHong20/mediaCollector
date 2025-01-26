package com.qihong.model.vo;

import com.qihong.utils.DateUtils;
import lombok.Data;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

@Data
public class BaiduyunConfigVO {


    /**
     * 是否开启计划任务
     */
    private Boolean scheduleEnable;

    public ScheduleConfig scheduleConfig;

    @Data
    public static class ScheduleConfig {
        private String day1;
        private String day2;
        private String day3;
        private String day4;
        private String day5;
        private String day6;
        private String day7;

    }

    public boolean isNeedRunning() {

        if (!scheduleEnable) {
            return false;
        }

        Integer dayOfWeek = DateUtils.getDayOfWeek();
        Integer hourOfDay = DateUtils.getHourOfDay();
        String hoursConfig = null;

        switch (dayOfWeek) {
            case 1:
                hoursConfig = this.scheduleConfig.day1;
                break;
            case 2:
                hoursConfig = this.scheduleConfig.day2;
                break;
            case 3:
                hoursConfig = this.scheduleConfig.day3;
                break;
            case 4:
                hoursConfig = this.scheduleConfig.day4;
                break;
            case 5:
                hoursConfig = this.scheduleConfig.day5;
                break;
            case 6:
                hoursConfig = this.scheduleConfig.day6;
                break;
            case 7:
                hoursConfig = this.scheduleConfig.day7;
                break;


        }

        if (StringUtils.isEmpty(hoursConfig)) {
            return false;
        }

        String[] split = StringUtils.split(hoursConfig, ",");

        if (split == null) {
            return false;
        }
        for (String splitConfig : split) {

            String[] hoursConfigSplit = StringUtils.split(splitConfig, "-");
            if (hoursConfigSplit == null) {
                continue;
            }
            if (ArrayUtils.getLength(hoursConfigSplit) > 2) {
                continue;
            }

            if (ArrayUtils.getLength(hoursConfigSplit) == 1) {
                if (Objects.equals(Integer.parseInt(hoursConfigSplit[0]), hourOfDay)) {
                    return true;
                }
            }

            if (ArrayUtils.getLength(hoursConfigSplit) == 2) {
                if (hourOfDay >= Integer.parseInt(hoursConfigSplit[0]) && hourOfDay <= Integer.parseInt(hoursConfigSplit[1])) {
                    return true;
                }
            }
        }
        return false;
    }

}
