package com.qihong.service.impl;

import com.qihong.model.entity.Tv;
import com.qihong.service.*;
import com.qihong.websocket.WebsocketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;

/**
 *
 */
@Service
@Slf4j
public class TvScanService {
    @Autowired
    private ITvService tvService;


    @Autowired
    private IEntityAllCacheService entityAllCacheService;

    @Autowired
    private ITvActorService tvActorService;

    @Autowired
    private ITagService tagService;

    @Autowired
    private IActorService actorService;

    @Autowired
    private IEntitySimilarityService entitySimilarityService;

    @Autowired
    private IGenreService genreService;


    @Autowired
    private IStudioService studioService;


    @Autowired
    private IEntityCollectionService entityCollectionService;

    @Autowired
    private ITvGenreService tvGenreService;

    @Autowired
    private ICollectionsService collectionsService;

    @Autowired
    private ILibraryService libraryService;

    @Autowired
    private ITvTagService tvTagService;

    @Autowired
    private ITvProducerService tvProducerService;

    @Autowired
    private ITvStudioService tvStudioService;

    @Autowired
    private IBaiduDeleteFileTaskService baiduDeleteFileTaskService;

    @Autowired
    private ITvSeasonService tvSeasonService;

    @Autowired
    private ITvEpisodeService tvEpisodeService;

    @Autowired
    private EntitySimilarityFeatureService entitySimilarityFeatureService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private MovieFileCreatorService movieFileCreatorService;

    @Autowired
    private IResourceBackupService resourceBackupService;

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private TmdbBaseApi tmdbBaseApi;

    @Autowired
    private DoubanApi doubanApi;

    @Autowired
    private ImdbApi imdbApi;

    @Autowired
    private WebsocketService websocketService;

    /**
     * 新增一个电视剧，单个文件夹
     * 单独事务
     *
     * @param libraryId 库id
     * @param directory 文件夹
     */
    @Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRES_NEW)
    public Tv newTv(Integer libraryId, File directory) {
        Tv tv = tvService.getByFilePath(directory.getAbsolutePath());

        if (tv == null) {
            log.info("文件系统发现新电视剧：{}", directory.getName());
            //生成tv对象
            tv = this.addTv(libraryId, directory);
            tv.setIsNew(true);
        }
        //收集电视剧文件
        tvService.collectTvFile(tv.getId());
        return tv;

    }

    private Tv addTv(Integer libraryId, File tvDirectory) {
        log.info("发现一部电视剧：{},正在录入", tvDirectory.getAbsolutePath());
        //保存tv对象
        Tv tv = new Tv();
        //文件名
        tv.setOriginalFileName(tvDirectory.getName());
        tv.setOriginalFilePath(tvDirectory.getAbsolutePath());
        tv.setFilePath(tvDirectory.getAbsolutePath());
        tv.setFileName(tvDirectory.getName());
        tv.setParentFilePath(tvDirectory.getParentFile().getAbsolutePath());
        tv.setNewParentFilePath(tv.getParentFilePath());
        //获取影片名
        tv.setTitle(tvDirectory.getName());
        tv.setLibraryId(libraryId);
        tvService.save(tv);
        return tv;
    }

}




