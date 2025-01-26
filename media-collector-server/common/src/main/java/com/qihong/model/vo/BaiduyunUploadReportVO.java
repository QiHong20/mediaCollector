package com.qihong.model.vo;

import lombok.Data;

import java.util.Date;

@Data
public class BaiduyunUploadReportVO {
    private Long total;

    private String time;

    private Integer libraryId;

    private String libraryName;
}
