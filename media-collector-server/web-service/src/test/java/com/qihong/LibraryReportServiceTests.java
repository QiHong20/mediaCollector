package com.qihong;

import com.qihong.service.ILibraryReportService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
@ActiveProfiles("qihong")
public class LibraryReportServiceTests {

    @Autowired
    private ILibraryReportService libraryReportService;

    @Test
    public void report() {
        libraryReportService.report();
    }
}
