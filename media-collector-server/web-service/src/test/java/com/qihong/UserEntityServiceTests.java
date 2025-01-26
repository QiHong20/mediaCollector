package com.qihong;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.qihong.model.entity.*;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.model.enums.UserEntityTypeEnum;
import com.qihong.service.*;
import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.CollectionUtils;

import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
@ActiveProfiles("qihong")
public class UserEntityServiceTests {

    @Autowired
    private IUserEntityService userEntityService;


    @Autowired
    private ICartoonService cartoonService;

    @Autowired
    private ILibraryService libraryService;

    @Autowired
    private IMovieService movieService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private ITvEpisodeService tvEpisodeService;

    @Autowired
    private IVideoInfoService videoInfoService;

    @Test
    public void generateCartoonViewedPercent() {
        List<UserEntity> list = userEntityService.list(new QueryWrapper<UserEntity>()
                .isNull("viewed_percent")
                .eq("type", UserEntityTypeEnum.CARTOON.type));
        int count = 0;
        int all = list.size();

        for (UserEntity userEntity : list) {
            log.info("第{}条，剩余{}条", count++, all - count);
            Cartoon cartoon = cartoonService.getById(userEntity.getEntityId());
            if (cartoon == null) {
                continue;
            }
            Double viewedPercent = userEntityService.getCartoonViewedPercent(cartoon.getId(), userEntity.getLastViewPoint());
            userEntity.setViewedPercent(viewedPercent);
            userEntityService.updateById(userEntity);
        }

    }

    @Test
    public void generateViewedPercent() {
        List<UserEntity> list = userEntityService.list(new QueryWrapper<UserEntity>()
                .isNull("viewed_percent")
                .eq("type", UserEntityTypeEnum.MOVIE_FILE.type));
        int count = 0;
        int all = list.size();

        for (UserEntity userEntity : list) {
            log.info("第{}条，剩余{}条", count++, all - count);
            MovieFile movieFile = movieFileService.getById(userEntity.getEntityId());
            if (movieFile == null) {
                continue;
            }
            Double viewedPercent = userEntityService.getMovieViewedPercent(movieFile.getId(), userEntity.getLastViewPoint());
            userEntity.setViewedPercent(viewedPercent);
            userEntityService.updateById(userEntity);
            if (movieFile.getTvEpisodeId() != null) {

                UserEntity userEntityParent3 = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(movieFile.getLibraryId(),
                        UserEntityTypeEnum.TV_EPISODE,
                        movieFile.getTvEpisodeId(),
                        userEntity.getUserId());
                userEntityParent3.setViewedPercent(viewedPercent);
                userEntityService.updateById(userEntityParent3);
            } else if (movieFile.getMovieId() != null) {
                UserEntity userEntityParent = userEntityService.getByLibraryIdAndTypeAndEntityIdAndUserId(movieFile.getLibraryId(),
                        UserEntityTypeEnum.MOVIE,
                        movieFile.getMovieId(),
                        userEntity.getUserId());
                userEntityParent.setViewedPercent(viewedPercent);
                userEntityService.updateById(userEntityParent);
            } else {
                log.error("未知的记录：{}", JsonUtils.toJson(movieFile));
            }


        }

    }

    @Test
    public void generUserEntity() {
        List<Library> list = libraryService.list();
        for (Library library : list) {

            switch (library.getTypeEnum()) {
                case MOVIE -> {
                    List<UserEntity> userEntityList = userEntityService.list(new QueryWrapper<UserEntity>().eq("library_id", library.getId()));
                    int count = 0;
                    for (UserEntity userEntity : userEntityList) {
                        if (userEntity.getType() != null) {
                            continue;
                        }
                        List<MovieFile> movieFileList = movieFileService.selectByMovieIdAndType(userEntity.getEntityId(), MovieFileTypeEnum.VIDEO);
                        if (CollectionUtils.isEmpty(movieFileList)) {
                            Movie byId = movieService.getById(userEntity.getEntityId());
                            if (byId != null) {
                                log.info("movie:{}未找到影片文件", byId.getTitle());
                            }
                            continue;
                        }
                        String lastViewPoint = userEntity.getLastViewPoint();
                        userEntity.setLastViewPoint(movieFileList.get(0).getId().toString());
                        userEntity.setType(UserEntityTypeEnum.MOVIE.type);
                        userEntityService.updateById(userEntity);


                        UserEntity userEntityMovieFile = new UserEntity();


                        userEntityMovieFile.setEntityId(movieFileList.get(0).getId());
                        userEntityMovieFile.setLastViewPoint(lastViewPoint);
                        userEntityMovieFile.setUserId(userEntity.getUserId());
                        userEntityMovieFile.setLibraryId(userEntity.getLibraryId());
                        userEntityMovieFile.setViewCount(userEntity.getViewCount());
                        userEntityMovieFile.setRate(userEntity.getRate());
                        userEntityMovieFile.setType(UserEntityTypeEnum.MOVIE_FILE.type);
                        userEntityMovieFile.setViewed(userEntity.getViewed());
                        userEntityMovieFile.setLastViewTime(userEntity.getLastViewTime());
                        userEntityMovieFile.setRemark(userEntity.getRemark());
                        userEntityService.save(userEntityMovieFile);
                        log.info("第{}条，剩余{}条", count++, userEntityList.size() - count);
                    }

                }
            }
        }
    }


}
