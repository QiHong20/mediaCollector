package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.LibraryReport;

import java.util.List;

/**
 *
 */
public interface ILibraryReportService extends IService<LibraryReport> {

    void report();

    List<LibraryReport> selectByReport(String reportDate);
}
