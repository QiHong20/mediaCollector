package com.qihong.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.qihong.model.entity.Library;
import com.qihong.model.entity.LibraryReport;
import com.qihong.model.enums.LibraryTypeEnum;
import com.qihong.model.vo.NameCloudReportVO;
import com.qihong.model.vo.Result;
import com.qihong.service.ILibraryReportService;
import com.qihong.service.ILibraryService;
import com.qihong.utils.DateUtils;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/chart")
@Slf4j
public class ChartController extends BaseController {

    @Autowired
    private ILibraryReportService libraryReportService;

    @Autowired
    private ILibraryService libraryService;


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

    @Data
    public static class NameCloudRequestVO {
        private Integer libraryId;
        @NotNull
        private Integer libraryType;
        /**
         * 类型 genre tag author actor
         */
        @NotEmpty
        private String type;
    }


    @PostMapping("nameCloud")
    public Result<List<NameCloudReportVO>> nameCloud(@RequestBody @Validated NameCloudRequestVO nameCloudRequestVO) {
        List<Library> list = libraryService.list(new QueryWrapper<Library>()
                .eq(nameCloudRequestVO.getLibraryId() != null, "id", nameCloudRequestVO.getLibraryId())
                .eq(!this.isShowNsfw(), "nsfw", 0));
        List<NameCloudReportVO> data = libraryService.nameCloud(LibraryTypeEnum.parse(nameCloudRequestVO.getLibraryType()), nameCloudRequestVO.getType(), list.stream().map(Library::getId).toList());
        return success(data);
    }


}
