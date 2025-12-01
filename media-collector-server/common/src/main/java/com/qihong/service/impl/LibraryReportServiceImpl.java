package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.Library;
import com.qihong.model.entity.LibraryReport;
import com.qihong.model.mapper.LibraryReportMapper;
import com.qihong.service.ILibraryReportService;
import com.qihong.service.ILibraryService;
import com.qihong.service.IMovieFileService;
import com.qihong.service.ITvService;
import com.qihong.utils.DateUtils;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.Date;
import java.util.List;

/**
 *
 */
@Service
public class LibraryReportServiceImpl extends ServiceImpl<LibraryReportMapper, LibraryReport>
        implements ILibraryReportService {

    @Autowired
    private ILibraryReportService libraryReportService;

    @Autowired
    private ILibraryService libraryService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private IMovieFileService cartoonPageService;

    @Autowired
    private ITvService tvService;

    @Override
    public void report() {
        List<Library> list = libraryService.list();
        libraryReportService.remove(new QueryWrapper<LibraryReport>().eq("report_time", DateUtils.format(new Date(), "yyyy-MM-dd")));
        for (Library library : list) {
            LibraryReport libraryReport = new LibraryReport();
            switch (library.getTypeEnum()) {
                case MOVIE, TV -> {
                    libraryReport.setLibraryId(library.getId());
                    libraryReport.setReportTime(DateUtils.format(new Date(), "yyyy-MM-dd"));
                    long size = movieFileService.getSumFileSizeByLibraryId(library.getId());
                    libraryReport.setLibraryUsed(size);
                    long totalUsed = library.getFilePathList().stream().map(File::new).filter(File::exists).mapToLong(FileUtils::sizeOfDirectory).sum();
                    libraryReport.setLibraryRealUsed(totalUsed);
                }
                case CARTOON -> {
                    libraryReport.setLibraryId(library.getId());
                    libraryReport.setReportTime(DateUtils.format(new Date(), "yyyy-MM-dd"));
                    long size = cartoonPageService.getSumFileSizeByLibraryId(library.getId());
                    libraryReport.setLibraryUsed(size);
                    long totalUsed = library.getFilePathList().stream().map(File::new).filter(File::exists).mapToLong(FileUtils::sizeOfDirectory).sum();
                    libraryReport.setLibraryRealUsed(totalUsed);
                }

            }
            libraryReportService.save(libraryReport);
        }

    }

    @Override
    public List<LibraryReport> selectByReport(String reportDate) {
        return libraryReportService.list(new QueryWrapper<LibraryReport>().eq("report_time", reportDate));
    }
}




