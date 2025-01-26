package com.qihong.controller;

import com.qihong.service.IActorService;
import com.qihong.service.IMovieProducerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/movie/producer")
@Slf4j
public class MovieProducerController extends BaseController {


    @Autowired
    private IActorService actorService;


    @Autowired
    private IMovieProducerService movieProducerService;




}
