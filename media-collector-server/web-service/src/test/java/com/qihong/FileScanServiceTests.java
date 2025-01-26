package com.qihong;

import com.qihong.model.entity.Library;
import com.qihong.service.AsyncHandleService;
import com.qihong.service.ILibraryService;
import com.qihong.service.IMovieService;
import com.qihong.utils.FileUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
public class FileScanServiceTests {

    @Autowired
    private AsyncHandleService asyncHandleService;


    @Autowired
    private IMovieService movieService;

    @Autowired
    private ILibraryService libraryService;

    @Test
    public void scan() throws InterruptedException {
        List<Library> list = libraryService.list();
        for (Library library : list) {
            asyncHandleService.scan(library.getFilePath(), (file) -> {
                if (!FileUtils.isVideo(file.getFile())) {
                    return;
                }
                asyncHandleService.newMovie(library.getId(), file.getFile());
            });

        }


        Thread.sleep(1000000);
    }
}
