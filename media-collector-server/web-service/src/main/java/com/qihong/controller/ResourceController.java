package com.qihong.controller;

import com.qihong.config.JwtIgnore;
import com.qihong.interceptor.LogInterceptor;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.User;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.model.vo.Result;
import com.qihong.service.*;
import com.qihong.service.impl.MovieFileDataService;
import com.qihong.utils.JWTUtils;
import com.qihong.utils.ValidateUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/resource")
@Slf4j
public class ResourceController extends BaseController {

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private IMovieService movieService;

    @Autowired
    private MovieFileDataService movieFileDataService;


    @Autowired
    private IActorService actorService;

    @Autowired
    private IActorImagesResourceService actorImagesResourceService;

    @Autowired
    private ICollectionsService collectionsService;

    @Autowired
    private ITvService tvService;

    @Autowired
    private ITvSeasonService tvSeasonService;

    @Autowired
    private ITvEpisodeService tvEpisodeService;

    @Autowired
    private IResourceService resourceService;


    @Autowired
    private IMoviePreviewService moviePreviewService;

    @Autowired
    private ICartoonService cartoonService;


    @PostMapping("download/{type}/{subType}/{id}")
    public Result<String> downloadFileInit(@PathVariable String type,
                                           @PathVariable String subType,
                                           @PathVariable Integer id
    ) {
        JWTUtils.TempJwtData tempJwtData = new JWTUtils.TempJwtData();
        tempJwtData.setType(1);
        return success(JWTUtils.createTempJwt(DateUtils.addHours(new Date(), 1), tempJwtData));
    }

    @GetMapping("download/{type}/{subType}/{id}")
    @LogInterceptor.NoNeedLog
    @JwtIgnore
    public ResponseEntity<StreamingResponseBody> downloadFileStream(@PathVariable String type,
                                                                    @PathVariable String subType,
                                                                    @PathVariable Integer id,
                                                                    @RequestParam(value = "token", required = false) String token,
                                                                    @RequestHeader(value = "authorization", required = false) String authorization,
                                                                    HttpServletRequest request
    ) throws IOException {
        if (StringUtils.isEmpty(authorization)) {
            ValidateUtils.notEmpty(token, "非法的请求");
            JWTUtils.TempJwtData tempJwtData = JWTUtils.parseTempJwt(token);
            ValidateUtils.notNull(tempJwtData, "非法的请求");
            ValidateUtils.assertTrue(Objects.equals(tempJwtData.getType(), 1), "非法的请求");
        } else {
            User user = JWTUtils.parse(authorization);
        }


        //校验token
        switch (type) {
            case "cartoon" -> {
                switch (subType) {
                    case "page" -> {
                        MovieFile cartoonPage = movieFileService.getById(id);
                        return this.getCartoonPageStream(cartoonPage, request);
                    }

                }
            }
            case "movie" -> {
                switch (subType) {
                    case "movieFile" -> {
                        MovieFile movieFile = movieFileService.getById(id);
                        return this.getMovieFileStream(movieFile, request);
                    }
                    case "movie" -> {
                        //自动下载第一个影片文件
                        List<MovieFile> movieFiles = movieFileService.selectByMovieIdAndType(id, MovieFileTypeEnum.VIDEO);
                        return this.getMovieFileStream(movieFiles.get(0), request);
                    }
                }
            }
            case "tvEpisode" -> {
                switch (subType) {
                    case "movieFile" -> {
                        MovieFile movieFile = movieFileService.getById(id);
                        return this.getMovieFileStream(movieFile, request);
                    }

                }
            }
        }

        return ResponseEntity.notFound().build();
    }

    private ResponseEntity<StreamingResponseBody> getCartoonPageStream(MovieFile cartoonPage, HttpServletRequest request) {
        String rangeHeader = request.getHeader("Range");
        if (StringUtils.isNotEmpty(rangeHeader)) {
            long start;
            long end;
            long fileSize = cartoonPage.getFileSize();
            if (rangeHeader.startsWith("bytes=")) {
                String[] rangeValues = rangeHeader.substring(6).split("-");
                start = Long.parseLong(rangeValues[0]);
                if (rangeValues.length > 1) {
                    end = Long.parseLong(rangeValues[1]);
                } else {
                    end = 0;
                }
            } else {
                end = 0;
                start = 0;
            }
            log.info("获取range:{}:{}", start, end);
            long rangeLength = end - start + 1;
            HttpHeaders headers = new HttpHeaders();

            //内容范围
            headers.add(HttpHeaders.CONTENT_RANGE, "bytes " + start + "-" + end + "/" + fileSize);
            headers.add(HttpHeaders.ACCEPT_RANGES, "bytes");

            //内容长度
            headers.setContentLength(rangeLength);
            StreamingResponseBody stream = outputStream -> {
                //返回完整的
                movieFileService.readByteRange(outputStream, cartoonPage, start, end);
            };
            headers.setContentDisposition(ContentDisposition.attachment().filename(URLEncoder.encode(cartoonPage.getFileName(), StandardCharsets.UTF_8)).build());

            // 设置响应类型为二进制流
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentLength(rangeLength);
            // 返回响应实体
            return ResponseEntity.status(HttpStatus.OK)
                    .headers(headers)
                    .body(stream);
        } else {
            StreamingResponseBody stream = outputStream -> {
                //返回完整的
                movieFileService.readByteRange(outputStream, cartoonPage, 0, cartoonPage.getFileSize() - 1);
            };
            HttpHeaders headers = new HttpHeaders();
            headers.setContentDisposition(ContentDisposition.attachment().filename(URLEncoder.encode(cartoonPage.getFileName(), StandardCharsets.UTF_8)).build());

            // 设置响应类型为二进制流
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentLength(cartoonPage.getFileSize());
            // 返回响应实体
            return ResponseEntity.status(HttpStatus.OK)
                    .headers(headers)
                    .body(stream);
        }

    }

    /**
     * TODO 修改为动态流式
     *
     * @param movieFile
     * @param request
     * @return
     * @throws IOException
     */
    private ResponseEntity<StreamingResponseBody> getMovieFileStream(MovieFile movieFile, HttpServletRequest request) throws IOException {
        String rangeHeader = request.getHeader("Range");
        if (StringUtils.isNotEmpty(rangeHeader)) {
            long start;
            long end;
            long fileSize = movieFile.getFileSize();
            if (rangeHeader.startsWith("bytes=")) {
                String[] rangeValues = rangeHeader.substring(6).split("-");
                start = Long.parseLong(rangeValues[0]);
                if (rangeValues.length > 1) {
                    end = Long.parseLong(rangeValues[1]);
                } else {
                    end = 0;
                }
            } else {
                end = 0;
                start = 0;
            }
            log.info("获取range:{}:{}", start, end);
            long rangeLength = end - start + 1;
            HttpHeaders headers = new HttpHeaders();

            //内容范围
            headers.add(HttpHeaders.CONTENT_RANGE, "bytes " + start + "-" + end + "/" + fileSize);
            headers.add(HttpHeaders.ACCEPT_RANGES, "bytes");

            //内容长度
            headers.setContentLength(rangeLength);
            StreamingResponseBody stream = outputStream -> {
                //返回完整的
                movieFileService.readByteRange(outputStream, movieFile, start, end);
            };
            headers.setContentDisposition(ContentDisposition.attachment().filename(URLEncoder.encode(movieFile.getFileName(), StandardCharsets.UTF_8)).build());

            // 设置响应类型为二进制流
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentLength(rangeLength);
            // 返回响应实体
            return ResponseEntity.status(HttpStatus.OK)
                    .headers(headers)
                    .body(stream);
        } else {
            StreamingResponseBody stream = outputStream -> {
                //返回完整的
                movieFileService.readByteRange(outputStream, movieFile, 0, movieFile.getFileSize() - 1);
            };
            HttpHeaders headers = new HttpHeaders();
            headers.setContentDisposition(ContentDisposition.attachment().filename(URLEncoder.encode(movieFile.getFileName(), StandardCharsets.UTF_8)).build());

            // 设置响应类型为二进制流
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentLength(movieFile.getFileSize());
            // 返回响应实体
            return ResponseEntity.status(HttpStatus.OK)
                    .headers(headers)
                    .body(stream);
        }


    }


    /**
     *
     * @param type
     * @param id
     * @param imgType
     * @param width   -1 表示不修改
     * @param quality -1 表示原画质
     * @param headers
     * @return
     */
    @GetMapping("{type}/{id}/{imgType}/byte")
    @LogInterceptor.NoNeedLog
    public ResponseEntity<byte[]> bytePreview(@PathVariable("type") String type,
                                              @PathVariable("id") Integer id,
                                              @PathVariable("imgType") String imgType,
                                              @RequestParam(required = false, defaultValue = "-1") Integer width,
                                              @RequestParam(required = false, defaultValue = "0.8") Double quality,
                                              @RequestHeader HttpHeaders headers
    ) {
        ResponseEntity<byte[]> response = null;
        switch (type) {
            case "movie" -> {
                switch (imgType) {
                    case "poster" -> response = movieService.getPosterResponse(id, width, quality);
                    case "preview" -> response = movieService.getPreviewResponse(id, width, quality);
                    case "previewMp4" -> response = movieService.getPreviewMp4Response(id, width, quality);
                    case "background" -> response = movieService.getBackgroundResponse(id, width, quality);
                }
            }
            case "movieFile" -> {
                switch (imgType) {
                    case "poster" -> response = movieFileDataService.getPosterResponse(id, width, quality);
                    case "preview" -> response = movieFileDataService.getPreviewResponse(id, width, quality);
                }
            }
            //秒级预览
            case "previewSecond" -> {
                Integer seconds = Integer.parseInt(imgType);
                response = movieService.getPreviewSecondResponse(id, seconds, width, quality);
            }
            case "movieFilePreviewSecond" -> {
                Integer seconds = Integer.parseInt(imgType);
                response = movieFileDataService.getPreviewSecondResponse(id, seconds, width, quality);
            }
            case "cartoon" -> {
                switch (imgType) {
                    case "cover" -> response = cartoonService.getCoverResponse(id, width, quality);
                    //page的uuid
                    default -> response = movieFileDataService.getImageResponse(imgType, width, quality);
                }
            }
            case "tv" -> {
                switch (imgType) {
                    case "poster" -> response = tvService.getPosterResponse(id, width, quality);
                    case "background" -> response = tvService.getBackgroundResponse(id, width, quality);
                }
            }
            case "actor" -> {
                switch (imgType) {
                    case "thumb" -> response = actorService.getThumbResponse(id, width, quality);
                }
            }
            case "actorImage" -> {
                switch (imgType) {
                    case "thumb" -> response = actorImagesResourceService.getThumbResponse(id, width, quality);
                }
            }
            case "preview" -> {
                switch (imgType) {
                    case "thumb" -> response = moviePreviewService.getThumbResponse(id, width, quality);
                    case "webm" -> response = moviePreviewService.getVideoPreviewResponse(id);
                    case "gif" -> response = moviePreviewService.getVideoPreviewGifResponse(id, width);
                    case "mp4" -> response = moviePreviewService.getVideoPreviewMp4Response(id);
                }
            }
            case "collection" -> {
                switch (imgType) {
                    case "poster", "background" -> response = collectionsService.getPosterResponse(id, width, quality);
                }
            }


            case "tvEpisode" -> {
                switch (imgType) {
                    case "poster" -> response = tvEpisodeService.getPosterResponse(id, width, quality);
                    case "background" -> response = tvEpisodeService.getBackgroundResponse(id, width, quality);
                }
            }

            case "tvSeason" -> {
                switch (imgType) {
                    case "poster" -> response = tvSeasonService.getPosterResponse(id, width, quality);
                    case "background" -> response = tvSeasonService.getBackgroundResponse(id, width, quality);
                }
            }
        }

        if (response != null && response.hasBody()) {

            List<HttpRange> ranges =headers!=null? headers.getRange():new ArrayList<>();
            int length = Objects.requireNonNull(response.getBody()).length;
            if (CollectionUtils.isEmpty(ranges)) {
                return ResponseEntity.ok()
                        .contentType(response.getHeaders().getContentType() != null ? response.getHeaders().getContentType() : MediaType.IMAGE_JPEG)
                        .cacheControl(CacheControl.maxAge(60, TimeUnit.DAYS))
//                        .cacheControl(CacheControl.noCache())
                        .contentLength(length)
                        .header("Accept-Ranges", "bytes")
                        .body(response.getBody());
            } else {
                HttpRange httpRange = ranges.get(0);

                long rangeStart = httpRange.getRangeStart(length);
                long rangeEnd = httpRange.getRangeEnd(length);

                byte[] subArray = Arrays.copyOfRange(response.getBody(), (int) rangeStart, (int) rangeEnd + 1);


                return ResponseEntity.ok()
                        .contentType(response.getHeaders().getContentType() != null ? response.getHeaders().getContentType() : MediaType.IMAGE_JPEG)
                        .cacheControl(CacheControl.maxAge(60, TimeUnit.DAYS))
//                        .cacheControl(CacheControl.noCache())
                        .contentLength(rangeEnd - rangeStart + 1)
                        .header("Accept-Ranges", "bytes")
                        .body(subArray);
            }


        }
        return ResponseEntity.notFound().build();

    }

    @GetMapping("byte/{uuid}")
    @LogInterceptor.NoNeedLog
    public ResponseEntity<byte[]> bytePoster(@PathVariable("uuid") String uuid,
                                             @RequestParam(required = false, defaultValue = "-1") Integer width,
                                             @RequestParam(required = false, defaultValue = "0.8") Double quality
    ) {
        ResponseEntity<byte[]> response = resourceService.getImageByteData(uuid, width, quality);
        if (response != null && response.hasBody()) {

            return ResponseEntity.ok()
                    .contentType(response.getHeaders().getContentType() != null ? response.getHeaders().getContentType() : MediaType.IMAGE_JPEG)
                    .cacheControl(CacheControl.maxAge(60, TimeUnit.DAYS))
//                    .cacheControl(CacheControl.noCache())
                    .body(response.getBody());
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("{type}/{id}/{imgType}/stream")
    @LogInterceptor.NoNeedLog
    public ResponseEntity<StreamingResponseBody> streamPreview(@PathVariable("type") String type,
                                                               @PathVariable("id") Integer id,
                                                               @PathVariable("imgType") String imgType,
                                                               @RequestParam(required = false, defaultValue = "-1") Integer width,
                                                               @RequestParam(required = false, defaultValue = "0.8") Double quality
    ) {
        File file = null;
        switch (type) {
//            case "movie" -> {
//                switch (imgType) {
//                    case "poster" -> response = movieService.getPosterResponse(id, width, quality);
//                    case "preview" -> response = movieService.getPreviewResponse(id, width, quality);
//                    case "background" -> response = movieService.getBackgroundResponse(id, width, quality);
//                }
//            }
            case "cartoon" -> {
                switch (imgType) {
//                    case "cover" -> response = cartoonService.getPosterResponse(id, width, quality);
                    //page的uuid
                    default -> {
                        file = cartoonService.getPageFile(imgType, width, quality, false);

                    }
                }
            }
//            case "tv" -> {
//                switch (imgType) {
//                    case "poster" -> response = tvService.getPosterResponse(id, width, quality);
//                    case "background" -> response = tvService.getBackgroundResponse(id, width, quality);
//                }
//            }
//            case "actor" -> {
//                switch (imgType) {
//                    case "thumb" -> response = actorService.getThumbResponse(id, width, quality);
//                }
//            }
//            case "preview" -> {
//                switch (imgType) {
//                    case "thumb" -> response = moviePreviewService.getThumbResponse(id, width, quality);
//                    case "gif" -> response = moviePreviewService.getVideoPreviewResponse(id);
//                }
//            }
//            case "collection" -> {
//                switch (imgType) {
//                    case "poster", "background" -> response = collectionsService.getPosterResponse(id, width, quality);
//                }
//            }
//
//
//            case "tvEpisode" -> {
//                switch (imgType) {
//                    case "poster" -> response = tvEpisodeService.getPosterResponse(id, width, quality);
//                    case "background" -> response = tvEpisodeService.getBackgroundResponse(id, width, quality);
//                }
//            }
//
//            case "tvSeason" -> {
//                switch (imgType) {
//                    case "poster" -> response = tvSeasonService.getPosterResponse(id, width, quality);
//                    case "background" -> response = tvSeasonService.getBackgroundResponse(id, width, quality);
//                }
//            }
        }

        if (file != null) {
            File finalFile = file;
            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .cacheControl(CacheControl.maxAge(60, TimeUnit.DAYS))
//                    .cacheControl(CacheControl.noCache())
                    .body((o) -> {
                        try (FileInputStream fileInputStream = new FileInputStream(finalFile)) {
                            IOUtils.copy(fileInputStream, o);
                        }
                    });
        }
        return ResponseEntity.notFound().build();

    }


}
