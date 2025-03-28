package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.DownloadTasks;
import com.qihong.model.entity.DownloadTasksFile;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.mapper.DownloadTasksMapper;
import com.qihong.model.vo.AddDownloadTaskRequestVO;
import com.qihong.model.vo.CurrentTaskInfoVO;
import com.qihong.model.vo.DownloadFileInfo;
import com.qihong.service.*;
import com.qihong.utils.FileUtils;
import com.qihong.utils.JsonUtils;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.libtorrent4j.*;
import org.libtorrent4j.alerts.*;
import org.libtorrent4j.swig.torrent_flags_t;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 *
 */
@Service
@Slf4j
public class MovieFileStreamService  {
    private static final String VIDEO = "/video";
    private static final String CONTENT_TYPE = "Content-Type";
    private static final String CONTENT_LENGTH = "Content-Length";
    private static final String VIDEO_CONTENT = "video/";
    private static final String CONTENT_RANGE = "Content-Range";
    private static final String ACCEPT_RANGES = "Accept-Ranges";
    private static final String BYTES = "bytes";
    //    private static final int CHUNK_SIZE = 3147000;
    private static final int BYTE_RANGE = 1024;

    @Autowired
    private IMovieFileService movieFileService;




    /**
     * Prepare the content.
     *
     * @param movieFile MovieFile.
     * @param range     String.
     * @return ResponseEntity.
     */
    public ResponseEntity<StreamingResponseBody> prepareContent(MovieFile movieFile, String range) {
        long rangeStart = 0;
        Long fileSize;
//        String fileType = FileUtils.getSuffixName(filePath);
        String fileType = "mp4";
        StreamingResponseBody body;
        try {
            fileSize = movieFile.getFileSize();
            //不分块
            if (StringUtils.isEmpty(range)) {
                log.info("返回影片全部内容:movieFile:{}", movieFile);
                body = os -> movieFileService.readByteRange(os, movieFile, 0, fileSize - 1);
                return ResponseEntity.status(HttpStatus.OK)
                        .header(CONTENT_TYPE, VIDEO_CONTENT + fileType)
                        .header(ACCEPT_RANGES, BYTES)
                        .header(CONTENT_LENGTH, String.valueOf(fileSize))
                        .body(body); // Read the object and convert it as bytes
            } else {
                log.info("返回影片部分内容:movieFile:{}，range:{}", movieFile.getId(), range);
                String[] ranges = range.split("-");
                rangeStart = Long.parseLong(ranges[0].substring(6));
                long rangeEnd = fileSize - 1;
                if (ranges.length > 1) {
                    rangeEnd = Long.parseLong(ranges[1]);
                }
                rangeEnd = Math.min(rangeEnd, fileSize - 1);
                long finalRangeStart1 = rangeStart;
                long finalRangeEnd1 = rangeEnd;
                body = os -> movieFileService.readByteRange(os, movieFile, finalRangeStart1, finalRangeEnd1);
                final long contentLength = (rangeEnd - rangeStart) + 1;
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.parseMediaType(VIDEO_CONTENT + fileType));
                headers.setContentLength(contentLength);


                return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                        .headers(headers)
//                        .header(CONTENT_TYPE, VIDEO_CONTENT + fileType)
                        .header(ACCEPT_RANGES, BYTES)
//                        .header(CONTENT_LENGTH, contentLength)
                        .header(CONTENT_RANGE, BYTES + " " + rangeStart + "-" + rangeEnd + "/" + fileSize)
                        .body(body);
            }

        } catch (Exception e) {
            log.error("Exception while reading the file {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

    }

}




