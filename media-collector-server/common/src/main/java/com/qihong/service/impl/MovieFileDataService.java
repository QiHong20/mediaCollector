package com.qihong.service.impl;

import com.qihong.common.task.FfmpegTask;
import com.qihong.interceptor.LogInterceptor;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.MoviePreview;
import com.qihong.model.enums.MoviePreviewRoleEnum;
import com.qihong.service.*;
import com.qihong.utils.FileUtils;
import com.qihong.utils.UuidUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class MovieFileDataService {
    @Autowired
    private IMovieFileService movieFileService;
    @Autowired
    private IResourceService resourceService;
    @Autowired
    private IMoviePreviewService moviePreviewService;
    @Autowired
    private AsyncHandleService asyncHandleService;
    @Value("${server.port}")
    private Integer serverPort;
    @Autowired
    private CommonFileCacheService commonFileCacheService;

    @Autowired
    private FfmpegService ffmpegService;

    /**
     * @param movieFileId 电影文件id
     * @param width       -1 表示原始宽度
     * @param quality     0-1 质量
     */
    public ResponseEntity<byte[]> getPosterResponse(Integer movieFileId, Integer width, Double quality) {

        MoviePreview moviePreview = moviePreviewService.getByMovieFileIdAndRole(movieFileId, MoviePreviewRoleEnum.PART);
        if (moviePreview != null) {
            return resourceService.getImageByteData(moviePreview.getUuid(), width, quality);
//            if (!response.hasBody()) {
//                moviePreview = moviePreviewService.getByMovieFileIdAndRole(movieFileId, MoviePreviewRoleEnum.PART);
//                if (moviePreview != null) {
//                    response = resourceService.getImageByteData(moviePreview.getUuid(), width, quality);
//                }
//            }
        }
        return ResponseEntity.notFound().build();
    }

    public ResponseEntity<byte[]> getPreviewSecondResponse(Integer movieFileId, Integer seconds, Integer width, Double quality) {

        MovieFile movieFile = movieFileService.getById(movieFileId);
        String cacheId = DigestUtils.md5Hex(LogInterceptor.getUrl() + "?" + LogInterceptor.getQuery());
        byte[] result = commonFileCacheService.getBytes(cacheId, key -> {

            String filePath = movieFile.getFilePath();
            if (!FileUtils.isExist(movieFile.getFilePath())) {
                filePath = "http://127.0.0.1:" + this.serverPort + "/api/movie/stream/play/" + movieFile.getId();
            }
            File tempFile = FileUtils.createTempFile(UuidUtils.getStringUuid(), ".webp");
            tempFile.deleteOnExit();
            CountDownLatch cdl = new CountDownLatch(1);

            FfmpegTask ffmpegTask = ffmpegService.generateVideoImage(filePath, seconds, tempFile);
            ffmpegTask.successHandle((o) -> {
                cdl.countDown();
            });
            asyncHandleService.runFastFfmpegTask(ffmpegTask);
            try {
                cdl.await(20, TimeUnit.SECONDS);
                return FileUtils.toBytes(tempFile);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

        });


        if (result == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().contentType(MediaType.parseMediaType("image/webp")).cacheControl(CacheControl.maxAge(60, TimeUnit.DAYS)).body(result);


    }

    /**
     * @param uuid    uuid
     * @param width   -1 表示原始宽度
     * @param quality 0-1 质量
     */
    public ResponseEntity<byte[]> getImageResponse(String uuid, Integer width, Double quality) {
        return resourceService.getImageByteData(uuid, width, quality);
    }

    public ResponseEntity<byte[]> getPreviewResponse(Integer movieFileId, Integer width, Double quality) {
        MoviePreview moviePreview = moviePreviewService.getByMovieFileIdAndRole(movieFileId, MoviePreviewRoleEnum.PREVIEW);
        if (moviePreview != null) {
            return moviePreviewService.getVideoPreviewResponse(moviePreview.getId());
        }
        return ResponseEntity.notFound().build();
    }
}
