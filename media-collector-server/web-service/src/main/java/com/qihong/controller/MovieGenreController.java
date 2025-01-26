package com.qihong.controller;

import com.qihong.service.IGenreService;
import com.qihong.service.IMovieGenreService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/movie/genre")
@Slf4j
public class MovieGenreController extends BaseController {

    @Autowired
    private IGenreService genreService;

    @Autowired
    private IMovieGenreService movieGenreService;





}
