package com.qihong.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.qihong.model.entity.Library;
import com.qihong.model.entity.LibraryReport;
import com.qihong.model.vo.MemoryUseReportVO;
import com.qihong.model.vo.Result;
import com.qihong.service.ILibraryReportService;
import com.qihong.task.SystemMonitorTask;
import com.qihong.utils.DateUtils;
import com.qihong.utils.SystemUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/monitor")
@Slf4j
public class MonitorController extends BaseController {

    @Autowired
    private ILibraryReportService libraryReportService;

    @GetMapping("cpu")
    public Result<List<SystemUtils.CpuUseRateVO>> cpu() {
        return success(SystemMonitorTask.cpuUseRateList.stream().toList());
    }


    @GetMapping("memory")
    public Result<List<MemoryUseReportVO>> memory() {
        return success(SystemMonitorTask.memoryUseRateList.stream().map(MemoryUseReportVO::from).toList());
    }


    @GetMapping("network")
    public Result<List<SystemUtils.NetworkUsedInfoVO>> network() {
        return success(SystemMonitorTask.networkUseRateList.stream().toList());
    }


    @GetMapping("library")
    public Result<List<LibraryReport>> library() {

        List<Library> list = libraryService.list(new QueryWrapper<Library>().eq(!this.isShowNsfw(), "nsfw", 0));

        String reportDate = DateUtils.format(new Date(), "yyyy-MM-dd");
        List<LibraryReport> libraryReportList = libraryReportService.selectByReport(reportDate);
        List<Integer> libraryIdList = list.stream().map(Library::getId).toList();
        List<LibraryReport> target = libraryReportList
                .stream()
                .filter(v -> libraryIdList.contains(v.getLibraryId()))
                .peek(v -> list.forEach(vv -> {
                    if (Objects.equals(vv.getId(), v.getLibraryId())) {
                        v.setLibraryName(vv.getName());
                    }
                })).toList();
        return success(target);
    }


}
