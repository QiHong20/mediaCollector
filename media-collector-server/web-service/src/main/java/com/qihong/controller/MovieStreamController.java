package com.qihong.controller;

import com.qihong.config.JwtIgnore;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.Resource;
import com.qihong.model.entity.SubtitleInfo;
import com.qihong.model.enums.BackupFileTypeEnum;
import com.qihong.model.enums.MovieFileSourceEnum;
import com.qihong.model.enums.SubtitleSourceEnum;
import com.qihong.model.enums.SubtitleTypeEnum;
import com.qihong.model.vo.Result;
import com.qihong.model.entity.User;

import com.qihong.service.*;
import com.qihong.service.impl.VideoFileStreamService;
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
@RequestMapping("/movie/stream")
@Slf4j
public class MovieStreamController extends BaseController {

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private VideoFileStreamService videoFileStreamService;

    @Autowired
    private IResourceBackupService resourceBackupService;

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private BaiDuYunService baiDuYunService;

    @Autowired
    private ISubtitleInfoService subtitleInfoService;

    @Autowired
    private FfmpegService ffmpegService;

    @JwtIgnore
    @RequestMapping(value = "subtitle/{subtitleId}/{subtitleType}")
    public ResponseEntity<String> subtitle(@PathVariable Integer subtitleId, @PathVariable String subtitleType, @RequestParam(value = "token", required = false) String token) {
        if (!StringUtils.equalsIgnoreCase(SpringContextUtils.getRequest().getRemoteAddr(), "127.0.0.1")) {
            JWTUtils.parse(token);
        }
        return ResponseEntity.ok()
                .body(this.convertSubtitle(subtitleId, subtitleType));
    }

    @RequestMapping(value = "boxed/subtitle/{subtitleId}/{subtitleType}")
    public Result<String> subtitle(@PathVariable Integer subtitleId, @PathVariable String subtitleType) {
        return success(this.convertSubtitle(subtitleId, subtitleType));
    }

    private String convertSubtitle(Integer subtitleId, String subtitleType) {
        String text = "";
        SubtitleTypeEnum subtitleTypeEnum = SubtitleTypeEnum.parseByMessage(subtitleType);
        SubtitleInfo subtitleInfo = subtitleInfoService.getById(subtitleId);
        if (Objects.equals(subtitleInfo.getSource(), SubtitleSourceEnum.EXTERNAL.getType())) {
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
        return text;
    }


    @JwtIgnore
    @RequestMapping(value = "flv/play/{movieId}/{movieFileId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public void playFlv(@PathVariable Integer movieId, @PathVariable Integer movieFileId, HttpServletResponse response) throws Exception {


        MovieFile movieFile = movieFileService.getById(movieFileId);
        FFmpegFrameGrabber grabber = FFmpegFrameGrabber.createDefault(movieFile.getFilePath());
//        grabber.setTimestamp(1000*60*20);
//        grabber.setVideoTimestamp(1000000L *60*40);
//        grabber.setTimestamp(1000000L *60*40);
//        grabber.setOption("rtsp_transport", rtspTransportType);
//        grabber.set
        grabber.start();
//        grabber.setTimestamp(1000000L *60);
        grabber.setTimestamp(1000000L * (60 * 10), true);
//        FrameRecorder recorder = new FFmpegFrameRecorder(response.getOutputStream(), grabber.getImageWidth(), grabber.getImageHeight(), grabber.getAudioChannels());
        FrameRecorder recorder = new FFmpegFrameRecorder(response.getOutputStream(), 400, (int) (grabber.getImageHeight() * (400 / (float) grabber.getImageWidth())), grabber.getAudioChannels());
        //avcodec.AV_CODEC_ID_H264  //AV_CODEC_ID_MPEG4
        recorder.setVideoCodec(avcodec.AV_CODEC_ID_H264);
        recorder.setFormat("flv");
        recorder.setFrameRate(grabber.getFrameRate());
        recorder.setSampleRate(grabber.getSampleRate());
        recorder.setVideoBitrate(grabber.getVideoBitrate());
        recorder.setAspectRatio(grabber.getAspectRatio());
        recorder.setAudioBitrate(grabber.getAudioBitrate());
        recorder.setAudioOptions(grabber.getAudioOptions());
        recorder.setAudioCodec(avcodec.AV_CODEC_ID_AAC);
        Frame frame;
        recorder.start();
        while ((frame = grabber.grab()) != null) {
            log.info("处理:{}", grabber.getTimestamp());

            recorder.setTimestamp(grabber.getTimestamp() - 1000000L * (60 * 10));
//            recorder.setTimestamp(0);

            recorder.record(frame);
//            recorder.flush();
        }

    }

    /**
     * https://github.com/saravanastar/video-streaming //此参考问题很多
     *
     * @param movieFileId
     */
    @JwtIgnore
    @RequestMapping(value = {"play/{movieFileId}"})
    public ResponseEntity<StreamingResponseBody> play(@PathVariable(value = "movieFileId", required = false) String movieFileId,
                                                      @RequestHeader(value = "Range", required = false) String httpRangeList,
                                                      @RequestParam(value = "token", required = false) String token
    ) {

        if (!StringUtils.equalsIgnoreCase(SpringContextUtils.getRequest().getRemoteAddr(), "127.0.0.1")) {
            JWTUtils.parse(token);
        }
        MovieFile movieFile = movieFileService.getById(StringUtils.remove(movieFileId, ".mkv"));
        return videoFileStreamService.prepareContent(movieFile, httpRangeList);
    }






}
