package com.qihong;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.Resource;
import com.qihong.model.enums.ResourceSourceTypeEnum;
import com.qihong.service.IMovieFileService;
import com.qihong.service.IResourceService;
import com.qihong.utils.UuidUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.io.File;
import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("qihong")
@Slf4j
public class MovieFileServiceTests {

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private IResourceService resourceService;

    @Test
    public void generateNfoText() {
        List<MovieFile> list = movieFileService.list(new QueryWrapper<MovieFile>().isNull("uuid"));
        for (MovieFile movieFile : list) {
            movieFile.setUuid(UuidUtils.getStringUuid());
            movieFileService.updateById(movieFile);
        }
    }

    @Test
    public void generatePreviewSetZip() {
        movieFileService.generateAndUploadPreviewSetZip(30922, null);

    }

    @Test
    public void fillFilePath() {
        List<MovieFile> list = movieFileService.list(new QueryWrapper<MovieFile>().isNotNull("file_path").isNull("parent_file_path"));
        for (MovieFile movieFile : list) {
            File file = new File(movieFile.getFilePath());
            movieFile.setParentFilePath(file.getParentFile().getAbsolutePath());
            movieFile.setFileName(file.getName());
            movieFileService.updateById(movieFile);
        }
    }

    @Test
    public void eeee() {
        List<MovieFile> list = movieFileService.list(new QueryWrapper<MovieFile>().in("id", new Integer[]{17274,
                17278,
                17280,
                17304,
                17310,
                17311,
                17312,
                17313,
                17351,
                17357,
                17375}));
        for (MovieFile movieFile : list) {
            Resource byUuid = resourceService.getByUuid(movieFile.getUuid());

            if (byUuid != null) {
                continue;

            }
            resourceService.newResource(ResourceSourceTypeEnum.MOVIE_FILE, movieFile.getUuid(), new File(movieFile.getFilePath()));
        }
    }


}
