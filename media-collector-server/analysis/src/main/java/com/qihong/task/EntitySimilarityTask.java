package com.qihong.task;

import com.qihong.model.entity.Library;
import com.qihong.model.enums.LibraryTypeEnum;
import com.qihong.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * 计算相似度
 */
@ConditionalOnProperty(value = "run.analysis", havingValue = "true")
@Component
@Slf4j
public class EntitySimilarityTask {

    @Autowired
    private IEntitySimilarityService entitySimilarityService;

    @Autowired
    private ICartoonService cartoonService;

    @Autowired
    private IMovieService movieService;


    @Autowired
    private ILibraryService libraryService;

    @Autowired
    private ITvService tvService;

    @Scheduled(cron = "0/30 * * * * ?")
    public void similarity() throws InterruptedException {
        List<Library> libraryList = libraryService.selectByType(LibraryTypeEnum.CARTOON);

        for (Library library : libraryList) {
            if (!Objects.equals(library.getDataAnalyse(), 1)) {
                continue;
            }
            cartoonService.computeSimilarity(library.getId());
            Thread.sleep(1000);

        }

        libraryList = libraryService.selectByType(LibraryTypeEnum.MOVIE);
        for (Library library : libraryList) {
            if (!Objects.equals(library.getDataAnalyse(), 1)) {
                continue;
            }
            movieService.computeSimilarity(library.getId());
            Thread.sleep(1000);
        }

        libraryList = libraryService.selectByType(LibraryTypeEnum.TV);
        for (Library library : libraryList) {
            if (!Objects.equals(library.getDataAnalyse(), 1)) {
                continue;
            }
            tvService.computeSimilarity(library.getId());
            Thread.sleep(1000);
        }

    }




}
