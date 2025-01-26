package com.qihong.controller;

import com.qihong.service.IMovieTagService;
import com.qihong.service.ITagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/movie/tag")
@Slf4j
public class MovieTagController extends BaseController {

    @Autowired
    private ITagService tagService;

    @Autowired
    private IMovieTagService movieTagService;




}
