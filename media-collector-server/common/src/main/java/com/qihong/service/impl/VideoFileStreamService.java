package com.qihong.service.impl;

import com.qihong.model.entity.DownloadTasksFile;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.vo.FileEntityType;
import com.qihong.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

/**
 *
 */
@Service
@Slf4j
public class VideoFileStreamService {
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

    @Autowired
    private DownloadTasksFileService downloadTasksFileService;


    /**
     * Prepare the content.
     *
     * @param fileEntity MovieFile.
     * @param range      String.
     * @return ResponseEntity.
     */
    public ResponseEntity<StreamingResponseBody> prepareContent(FileEntityType fileEntity, String range) {
        long rangeStart = 0;
        Long fileSize;
//        String fileType = FileUtils.getSuffixName(filePath);
        String fileType = "mp4";
        StreamingResponseBody body;
        try {
            fileSize = fileEntity.getFileSize();
            //不分块
            if (StringUtils.isEmpty(range)) {

                if (fileEntity instanceof MovieFile movieFile) {
                    body = os -> movieFileService.readByteRange(os, movieFile, 0, fileSize - 1);
                } else if (fileEntity instanceof DownloadTasksFile downloadTasksFile) {
                    body = os -> downloadTasksFileService.readByteRange(os, downloadTasksFile, 0, fileSize - 1);

                } else {
                    throw new RuntimeException("未知的类型");
                }

                return ResponseEntity.status(HttpStatus.OK)
                        .header(CONTENT_TYPE, VIDEO_CONTENT + fileType)
                        .header(ACCEPT_RANGES, BYTES)
                        .header(CONTENT_LENGTH, String.valueOf(fileSize))
                        .body(body); // Read the object and convert it as bytes
            } else {
                log.info("返回影片部分内容:range:{}", range);
                String[] ranges = range.split("-");
                rangeStart = Long.parseLong(ranges[0].substring(6));
                long rangeEnd = fileSize - 1;
                if (ranges.length > 1) {
                    rangeEnd = Long.parseLong(ranges[1]);
                }
                rangeEnd = Math.min(rangeEnd, fileSize - 1);
                long finalRangeStart1 = rangeStart;
                long finalRangeEnd1 = rangeEnd;
                if (fileEntity instanceof MovieFile movieFile) {
                    body = os -> movieFileService.readByteRange(os, movieFile, finalRangeStart1, finalRangeEnd1);

                } else if (fileEntity instanceof DownloadTasksFile downloadTasksFile) {
                    body = os -> downloadTasksFileService.readByteRange(os, downloadTasksFile, finalRangeStart1, finalRangeEnd1);

                } else {
                    throw new RuntimeException("未知的类型");
                }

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




