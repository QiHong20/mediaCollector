package com.qihong.task;

import com.qihong.service.ICollectionsService;
import com.qihong.service.IEntityCollectionService;
import com.qihong.service.IMovieFileService;
import com.qihong.service.IResourceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class GenerateTask {

    @Autowired
    private ICollectionsService collectionService;

    @Autowired
    private IEntityCollectionService collectionMovieService;

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private IMovieFileService movieFileService;



}
