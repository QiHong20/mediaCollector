package com.qihong.controller;

import com.qihong.config.JwtIgnore;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.Resource;
import com.qihong.model.entity.SubtitleInfo;
import com.qihong.model.entity.User;
import com.qihong.model.enums.BackupFileTypeEnum;
import com.qihong.model.enums.MovieFileSourceEnum;
import com.qihong.model.enums.SubtitleSourceEnum;
import com.qihong.model.enums.SubtitleTypeEnum;
import com.qihong.service.*;
import com.qihong.utils.FileUtils;
import com.qihong.utils.JWTUtils;
import com.qihong.utils.SpringContextUtils;
import com.qihong.utils.UuidUtils;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.bytedeco.ffmpeg.global.avcodec;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.FFmpegFrameRecorder;
import org.bytedeco.javacv.Frame;
import org.bytedeco.javacv.FrameRecorder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@RestController
@RequestMapping("/movie/stream/subtitle")
@Slf4j
public class MovieSubtitleStreamController extends BaseController {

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
    private IMovieService movieService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private IVideoInfoService videoInfoService;

    @Autowired
    private ISubtitleInfoService subtitleInfoService;

    @Autowired
    private FfmpegService ffmpegService;

    @Autowired
    private IResourceBackupService resourceBackupService;

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private BaiDuYunService baiDuYunService;

    @JwtIgnore
    @RequestMapping(value = "{subtitleId}/{source}/{subtitleType}")
    public ResponseEntity<String> subtitle(@PathVariable Integer subtitleId, @PathVariable Integer source, @PathVariable String subtitleType) {
        String text = "";
        SubtitleTypeEnum subtitleTypeEnum = SubtitleTypeEnum.parseByMessage(subtitleType);
        if (Objects.equals(source, SubtitleSourceEnum.EXTERNAL.getType())) {
            SubtitleInfo subtitleInfo = subtitleInfoService.getById(subtitleId);
            MovieFile movieFile = movieFileService.getById(subtitleInfo.getMovieFileId());

            if (movieFile.getSourceTypeEnum() == MovieFileSourceEnum.LOCAL && new File(movieFile.getFilePath()).exists()) {
                text = ffmpegService.convertSubtitleType(new File(movieFile.getFilePath()), subtitleTypeEnum);

            } else if (movieFile.getSourceTypeEnum() == MovieFileSourceEnum.UPLOAD) {
                try {
                    Resource byUuid = resourceService.getByUuid(movieFile.getUuid());

                    File tempFile = File.createTempFile(UuidUtils.getStringUuid(), FileUtils.getSuffixName(movieFile.getFileName()));
                    FileUtils.write(Base64.decodeBase64(byUuid.getData()), tempFile);
                    text = ffmpegService.convertSubtitleType(tempFile, subtitleTypeEnum);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            } else if (resourceBackupService.isBackuped(movieFile.getUuid(), BackupFileTypeEnum.MOVIE_FILE.getType())) {
                File file = baiDuYunService.getFile(movieFile.getUuid(), BackupFileTypeEnum.MOVIE_FILE.getType());
                try {
                    text = ffmpegService.convertSubtitleType(file, subtitleTypeEnum);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        } else {
            //内嵌
            SubtitleInfo subtitleInfo = subtitleInfoService.getById(subtitleId);
            SubtitleTypeEnum sourceSubtitleType;
            String format = subtitleInfo.getFormat();
            switch (format) {
                case "ass":
                    sourceSubtitleType = SubtitleTypeEnum.ASS;
                    break;
                default:
                case "subrip":
                    sourceSubtitleType = SubtitleTypeEnum.SRT;
                    break;
            }
            MovieFile movieFile = movieFileService.getById(subtitleInfo.getMovieFileId());
            String subtitleContent;
            //存在
            if (new File(movieFile.getFilePath()).exists()) {
                text = ffmpegService.extractSubtitle(movieFile.getId(), subtitleInfo.getIndex(), subtitleTypeEnum);
            } else {
                // 尝试通过百度云备份获取
                File file = baiDuYunService.getFile(movieFile.getId().toString(), BackupFileTypeEnum.PREVIEW_SET_ZIP.getType());

                try (ZipInputStream zipInputStream = new ZipInputStream(new FileInputStream(file))) {
                    boolean isMatch = false;
                    while (true) {
                        ZipEntry nextEntry = zipInputStream.getNextEntry();
                        if (nextEntry == null) {
                            break;
                        }
                        if (StringUtils.equals(nextEntry.getName(), subtitleInfo.getIndex() + "." + sourceSubtitleType.tail)) {
                            isMatch = true;
                            String content = IOUtils.toString(zipInputStream, StandardCharsets.UTF_8);

                            text = ffmpegService.convertSubtitleType(content, sourceSubtitleType, subtitleTypeEnum);
                            break;
                        }
                        zipInputStream.closeEntry();
                    }
                    if (!isMatch) {
                        throw new RuntimeException("未找到");
                    }

                } catch (Exception e) {
                    log.error("error is ", e);
                }


//                text = ffmpegService.convertSubtitleType(subtitleContent, sourceSubtitleType, subtitleTypeEnum);
            }

        }

        log.debug("subtitle is {}", text);
        return ResponseEntity.ok()
                .body(text);
    }



}
