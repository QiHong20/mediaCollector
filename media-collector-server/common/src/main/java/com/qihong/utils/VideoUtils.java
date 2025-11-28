package com.qihong.utils;

import com.qihong.exception.ServiceException;
import com.qihong.model.vo.FfprobeResult;
import com.qihong.model.vo.VideoParamInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.bytedeco.javacpp.Loader;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * @author qihong
 */
@Slf4j
public class VideoUtils {

    public static VideoParamInfo getVideoInfo(String filePath, String ffprobePath) {
        FfprobeResult ffprobeResult = getVideoInfoProbeResult(filePath, ffprobePath);
        log.debug("result is {}", JsonUtils.toJson(ffprobeResult));
        VideoParamInfo videoParamInfo = new VideoParamInfo();
        List<FfprobeResult.Stream> streams = ffprobeResult.getStreams();
        for (FfprobeResult.Stream stream : streams) {
            if (StringUtils.equals("video", stream.getCodec_type())) {
                videoParamInfo.setVideoCodec(stream.getCodec_name().toUpperCase());
                videoParamInfo.setAspect((double) stream.getWidth() / stream.getHeight());
                videoParamInfo.setWidth(stream.getWidth());
                videoParamInfo.setHeight(stream.getHeight());

                videoParamInfo.setDurationinseconds(Double.valueOf(ffprobeResult.getFormat().getDuration()).intValue());
            }
            if (StringUtils.equals("audio", stream.getCodec_type())) {
                videoParamInfo.setAudioCodec(stream.getCodec_name().toUpperCase());
                videoParamInfo.setChannels(stream.getChannels());
            }
        }
        return videoParamInfo;

    }

    //    public static FfprobeResult getFfprobeResult(String filePath) throws IOException {
//        String ffprobe = Loader.load(org.bytedeco.ffmpeg.ffprobe.class);
//        ProcessBuilder pb = new ProcessBuilder(ffprobe, "-i", filePath, "-print_format", "json", "-show_streams", "-show_format", "-v", "quiet");
//        Process start = pb.start();
//        String result = IOUtils.toString(start.getInputStream(), "UTF-8");
//        log.debug("get one video info:{}", result);
//        return JsonUtils.parse(result, FfprobeResult.class);
//    }

    /**
     * 其他流拷贝，仅修改视频流（一般只有一个视频流，音频流的修改需要输入需要修改的流index）
     *
     * @param filePath
     * @param type
     */
    public static void changeVideoCodecType(String filePath, String type) {
        File videoFile = new File(filePath);
        if (!videoFile.exists()) {
            return;
        }
        try {
            String ffmpeg = Loader.load(org.bytedeco.ffmpeg.ffmpeg.class);
            File newVideoFile = new File(videoFile.getParentFile(), FileUtils.getPrefixName(videoFile.getName()) + "." + type + "." + FileUtils.getSuffixName(videoFile.getName()));
            ProcessBuilder pb = new ProcessBuilder(ffmpeg, "-i", videoFile.getAbsolutePath(), "-map", "0", "-c", "copy", "-c:a", type, "-y", newVideoFile.getAbsolutePath());
            Process start = pb.start();
            InputStream errorStream = start.getErrorStream();
            InputStreamReader isr = new InputStreamReader(errorStream);
            BufferedReader br = new BufferedReader(isr);
            String line = null;
            while ((line = br.readLine()) != null) {
                log.info(line);
            }
            int exitVal = start.waitFor();
            log.info("Process exitValue: " + exitVal);
        } catch (IOException e) {
            log.error("error is ", e);
        } catch (InterruptedException e) {
            log.error("error is ", e);
        }
    }

    public static void extractSub(String filePath, String ffprobePath) {
        File videoFile = new File(filePath);
        if (!videoFile.exists()) {
            return;
        }
        FfprobeResult videoInfoProbeResult = getVideoInfoProbeResult(filePath, ffprobePath);
        for (FfprobeResult.Stream stream : videoInfoProbeResult.getStreams()) {
            if (!StringUtils.equals(stream.getCodec_type(), "subtitle")) {
                continue;
            }
            String encoder = "";
            if (stream.getTags() == null || StringUtils.isEmpty(stream.getTags().getEncoder())) {
                log.error("未找到编码格式{}", filePath);
                encoder = stream.getCodec_name();
            } else {
                String[] encoders = StringUtils.splitByWholeSeparator(stream.getTags().getEncoder(), " ");
                encoder = encoders[encoders.length - 1];
            }
            extractSub(videoFile, stream.getIndex(), encoder);
        }
    }

    /**
     * 提取字幕
     *
     * @param videoFile 视频文件
     * @param index     字幕所在的stream index
     * @param encoder   类型
     */
    private static void extractSub(File videoFile, int index, String encoder) {
        try {
            String ffmpeg = Loader.load(org.bytedeco.ffmpeg.ffmpeg.class);
            File subFile = new File(videoFile.getParentFile(), FileUtils.getPrefixName(videoFile.getName()) + "." + encoder);
            ProcessBuilder pb = new ProcessBuilder(ffmpeg, "-i", videoFile.getAbsolutePath(), "-map", "0:" + index, "-y", subFile.getAbsolutePath());
            Process start = pb.start();
            InputStream errorStream = start.getErrorStream();
            InputStreamReader isr = new InputStreamReader(errorStream);
            BufferedReader br = new BufferedReader(isr);
            String line = null;
            while ((line = br.readLine()) != null) {
                log.info(line);
            }
            int exitVal = start.waitFor();
            log.info("Process exitValue: " + exitVal);
        } catch (IOException e) {
            log.error("error is ", e);
        } catch (InterruptedException e) {
            log.error("error is ", e);
        }
    }


    public static FfprobeResult getVideoInfoProbeResult(String filePath, String ffprobePath) {
        try {

            if (!StringUtils.startsWith(filePath, "http")) {
                if (!new File(filePath).exists()) {
                    throw new RuntimeException("未找到该影片");
                }
            }
            log.debug("获取ffprobe");
            log.debug("获取ffprobe2");
            ProcessBuilder pb = new ProcessBuilder(ffprobePath,
                    "-i", filePath,
                    "-print_format", "json",
                    "-show_streams", "-show_format",
                    "-v", "quiet");
            String taskContent = "";
            for (String cmd : pb.command()) {
                taskContent = taskContent + " " + cmd;
            }
            log.debug("任务指令为：{}", taskContent);
            Process start = pb.start();
            String result = IOUtils.toString(start.getInputStream(), StandardCharsets.UTF_8);
            log.debug("get one video info:{}", result);
            FfprobeResult ffprobeResult = JsonUtils.parse(result, FfprobeResult.class);
            log.debug("result is {}", JsonUtils.toJson(ffprobeResult));
            return ffprobeResult;
        } catch (Exception e) {
            log.error("ffmpeg error", e);
            throw new ServiceException(e);
        }
    }

    public static Integer getBitRate(String bitRate) {
        long l = Long.parseLong(bitRate);
        return (int) l / 1024;
    }


}
