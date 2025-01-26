package com.qihong.utils;

import lombok.extern.slf4j.Slf4j;
import org.joda.time.*;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;

import java.util.Date;

/**
 * @author qihong
 */
@Slf4j
public final class DateUtils {
    public static Date plusHours(Date date, int hours) {
        LocalDateTime localDateTime = new LocalDateTime(date);
        LocalDateTime targetDateTime = localDateTime.plusHours(hours);
        return targetDateTime.toDate();
    }

    /**
     * 返回两个日期之间相隔的天数
     *
     * @param start
     * @param end
     * @return
     */
    public static int daysBetween(Date start, Date end) {
        LocalDate startDate = new LocalDate(start);
        LocalDate endDate = new LocalDate(end);
        Days days = Days.daysBetween(startDate, endDate);
        return Math.abs(days.getDays());
    }

    /**
     * 返回两个日期之间相隔的分钟
     *
     * @param start
     * @param end
     * @return
     */
    public static int minutesBetween(Date start, Date end) {
        LocalDateTime startDate = new LocalDateTime(start);
        LocalDateTime endDate = new LocalDateTime(end);
        Minutes minutes = Minutes.minutesBetween(startDate, endDate);
        return Math.abs(minutes.getMinutes());
    }

    /**
     * 返回两个日期之间相隔的小时
     *
     * @param start
     * @param end
     * @return
     */
    public static int hoursBetween(Date start, Date end) {
        LocalDateTime startDate = new LocalDateTime(start);
        LocalDateTime endDate = new LocalDateTime(end);
        Hours minutes = Hours.hoursBetween(startDate, endDate);
        return Math.abs(minutes.getHours());
    }

    /**
     * 返回两个日期之间相隔的秒
     *
     * @param start
     * @param end
     * @return
     */
    public static int secondsBetween(Date start, Date end) {
        LocalDateTime startDate = new LocalDateTime(start);
        LocalDateTime endDate = new LocalDateTime(end);
        Seconds seconds = Seconds.secondsBetween(startDate, endDate);
        return Math.abs(seconds.getSeconds());
    }

    /**
     * 返回两个日期之间相隔的月数
     *
     * @param start
     * @param end
     * @return
     */
    public static int monthsBetween(Date start, Date end) {
        LocalDate startDate = new LocalDate(start);
        LocalDate endDate = new LocalDate(end);
        Months months = Months.monthsBetween(startDate, endDate);
        return Math.abs(months.getMonths());
    }

    /**
     * 返回两个日期之间相隔的年数
     *
     * @param start
     * @param end
     * @return
     */
    public static int yearsBetween(Date start, Date end) {
        LocalDate startDate = new LocalDate(start);
        LocalDate endDate = new LocalDate(end);
        Years years = Years.yearsBetween(startDate, endDate);
        return Math.abs(years.getYears());
    }


    /**
     * 解析
     *
     * @param date
     * @param pattern
     * @return
     */
    public static String format(Date date, String pattern) {
        DateTimeFormatter fmt = DateTimeFormat.forPattern(pattern);
        String dateStr = fmt.print(new LocalDateTime(date));
        return dateStr;
    }

    /**
     * 解析
     *
     * @param date
     * @return
     */
    public static String format(Date date) {
        return format(date, "yyyy-MM-dd HH:mm:ss");
    }


    public static String formatSince(Date date) {
        if (date == null) {
            return null;
        }
        int i = DateUtils.secondsBetween(new Date(), date);
        if (i < 60) {
            return "%s秒以前".formatted(i);
        }
        i = DateUtils.minutesBetween(new Date(), date);
        if (i < 60) {
            return "%s分钟以前".formatted(i);
        }
        i = DateUtils.hoursBetween(new Date(), date);
        if (i < 24) {
            return "%s小时以前".formatted(i);
        }

        i = DateUtils.daysBetween(new Date(), date);
        if (i < 31) {
            return "%s天以前".formatted(i);
        }
        i = DateUtils.monthsBetween(new Date(), date);
        if (i < 12) {
            return "%s个月以前".formatted(i);
        }
        i = DateUtils.yearsBetween(new Date(), date);

        return "%s年以前".formatted(i);
    }

    /**
     * 解析
     *
     * @param dateStr
     * @param pattern
     * @return
     */
    public static Date parse(String dateStr, String pattern) {
        DateTimeFormatter fmt = DateTimeFormat.forPattern(pattern);
        DateTime dateTime = fmt.parseDateTime(dateStr);
        return dateTime.toDate();
    }

    /**
     * 解析
     *
     * @param dateStr
     * @return
     */
    public static Date parse(String dateStr) {
        try {
            return parse(dateStr, "yyyy-MM-dd HH:mm:ss");
        } catch (Exception e) {

        }

        try {
            return parse(dateStr, "yyyy/MM/dd HH:mm:ss");
        } catch (Exception e) {

        }
        try {
            return parse(dateStr, "yyyy-MM-dd");
        } catch (Exception e) {

        }
        try {
            return parse(dateStr, "yyyy/MM/dd HH:mm");
        } catch (Exception e) {

        }
        try {
            return parse(dateStr, "yyyy年MM月dd日");
        } catch (Exception e) {

        }
        return parse(dateStr, "yyyy/MM/dd");
    }

    public static Date plusDays(Date date, int days) {
        LocalDateTime localDateTime = new LocalDateTime(date);
        LocalDateTime targetDateTime = localDateTime.plusDays(days);
        return targetDateTime.toDate();
    }

    public static Date plusMonths(Date date, int months) {
        LocalDateTime localDateTime = new LocalDateTime(date);
        LocalDateTime targetDateTime = localDateTime.plusMonths(months);
        return targetDateTime.toDate();
    }

    public static Date firstDayOfMonth(Date date) {
        LocalDate localDateTime = new LocalDate(date);
        LocalDate targetDateTime = localDateTime.withDayOfMonth(1);
        return targetDateTime.toDate();
    }

    public static Date lastDayOfMonth(Date date) {
        LocalDate localDateTime = new LocalDate(date);
        localDateTime = localDateTime.plusMonths(1);
        localDateTime = localDateTime.withDayOfMonth(1);
        localDateTime = localDateTime.minusDays(1);
        return localDateTime.toDate();
    }


    public static Date minusDays(Date date, int days) {
        LocalDateTime localDateTime = new LocalDateTime(date);
        LocalDateTime targetDateTime = localDateTime.minusDays(days);
        return targetDateTime.toDate();
    }

    public static Integer getHourOfDay() {
        LocalDateTime localDateTime = LocalDateTime.now();
        return localDateTime.getHourOfDay();

    }

    public static Integer getDayOfWeek() {
        LocalDateTime localDateTime = LocalDateTime.now();
        return localDateTime.getDayOfWeek();

    }


    public static String convertToPrettyDuration(Long durationInSeconds) {
        long seconds = durationInSeconds % 60;
        long minues = durationInSeconds / 60 % 60;
        long hours = durationInSeconds / 60 / 60;
        String s = "";
        if (hours > 0) {
            s += hours + "小时" + " ";
        }
        if (minues > 0 || hours > 0) {
            s += minues + "分" + " ";
        }
        if (seconds > 0) {
            s += seconds + "秒";
        }
        return s;
    }


    public static int getSecondOfDay(String date) {
//        DateTimeFormatter fmt = DateTimeFormat.forPattern("HH:mm:ss");
        DateTimeFormatter fmt = DateTimeFormat.forPattern("HH:mm:ss.SSSSSSSSSSSSSSSSSSSSSSS");
        DateTime dateTime = fmt.parseDateTime(date);
        return dateTime.getSecondOfDay();
    }


    public static Date tryParse(String releaseDate, String... patterns) {
        try {
            return parse(releaseDate);
        } catch (Exception e) {

        }
        for (String pattern : patterns) {
            try {
                return parse(releaseDate, pattern);
            } catch (Exception e) {

            }
        }

        throw new RuntimeException("解析异常" + releaseDate);

    }
}
