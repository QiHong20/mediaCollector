package com.qihong.controller;

import com.qihong.model.entity.Studio;
import com.qihong.model.vo.Result;
import com.qihong.model.vo.StudioVO;
import com.qihong.service.IMovieStudioService;
import com.qihong.service.IStudioService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/movie/studio")
@Slf4j
public class MovieStudioController extends BaseController {


    @Autowired
    private IStudioService studioService;


    @Autowired
    private IMovieStudioService movieStudioService;


    /**
     * 获取所有studio
     */
    @PostMapping("list")
    public Result<List<Studio>> list(@RequestBody StudioVO studioVO) {

        return success(studioService.list(studioVO));
    }


}
