package com.qihong.controller;

import com.qihong.config.JwtIgnore;
import com.qihong.model.entity.DownloadTasksFile;
import com.qihong.model.entity.User;
import com.qihong.service.DownloadTasksFileService;
import com.qihong.service.impl.VideoFileStreamService;
import com.qihong.utils.JWTUtils;
import com.qihong.utils.SpringContextUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@RestController
@RequestMapping("/downloadTaskFile/stream")
@Slf4j
public class DownloadTaskFileStreamController extends BaseController {


    @Autowired
    private VideoFileStreamService videoFileStreamService;

    @Autowired
    private DownloadTasksFileService downloadTasksFileService;


    /**
     * https://github.com/saravanastar/video-streaming //此参考问题很多
     */
    @JwtIgnore
    @RequestMapping(value = {"play/{downloadTaskFileId}"})
    public ResponseEntity<StreamingResponseBody> play(@PathVariable(value = "downloadTaskFileId", required = false) String downloadTaskFileId,
                                                      @RequestHeader(value = "Range", required = false) String httpRangeList,
                                                      @RequestParam(value = "token", required = false) String token
    ) {

        if (!StringUtils.equalsIgnoreCase(SpringContextUtils.getRequest().getRemoteAddr(), "127.0.0.1")) {
            User parse = JWTUtils.parse(token);
        }
        DownloadTasksFile downloadTasksFile = downloadTasksFileService.getById(StringUtils.remove(downloadTaskFileId, ".mkv"));
        return videoFileStreamService.prepareContent(downloadTasksFile, httpRangeList);
    }


    /**
     * https://github.com/saravanastar/video-streaming //此参考问题很多
     */
    @RequestMapping(value = {"get/{downloadTaskFileId}"})
    public ResponseEntity<StreamingResponseBody> get(@PathVariable(value = "downloadTaskFileId", required = false) String downloadTaskFileId,
                                                     @RequestHeader(value = "Range", required = false) String httpRangeList

    ) {
        DownloadTasksFile downloadTasksFile = downloadTasksFileService.getById(downloadTaskFileId);
        return videoFileStreamService.prepareContent(downloadTasksFile, httpRangeList);
    }


}
