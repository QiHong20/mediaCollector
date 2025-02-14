package com.qihong.service.impl;

import com.qihong.common.Handler;
import com.qihong.common.task.FfmpegTask;
import com.qihong.exception.ServiceException;
import com.qihong.model.constant.SystemKey;
import com.qihong.model.entity.AudioInfo;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.VideoInfo;
import com.qihong.model.enums.SubtitleTypeEnum;
import com.qihong.model.vo.FfprobeResult;
import com.qihong.service.*;
import com.qihong.utils.FileUtils;
import com.qihong.utils.UuidUtils;
import com.qihong.utils.VideoUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.bytedeco.javacpp.Loader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * ffmpeg 处理视频类
 */
@Service
@Slf4j
public class FfmpegServiceImpl implements FfmpegService {


    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private IAudioInfoService audioInfoService;

    @Autowired
    private IVideoInfoService videoInfoService;


    @Autowired
    private ISubtitleInfoService subtitleInfoService;

    @Autowired
    private IConfigService configService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private FfmpegService ffmpegService;


    @Override
    public String getFfmpegPath() {

        String ffmpegPath = configService.getValue(SystemKey.BASE_NAME, SystemKey.Key.FFMPEG_PATH, "").getValue();

        if (StringUtils.isEmpty(ffmpegPath)) {
            return getLibFfmpegPath();
        } else {
            File file = new File(ffmpegPath);
            if (file.exists()) {
                return file.getAbsolutePath();
            } else {
                return getLibFfmpegPath();
            }
        }
    }

    public static String getLibFfmpegPath() {
        return "ffmpeg";
//        try {
//            return Loader.load(org.bytedeco.ffmpeg.ffmpeg.class);
//        } catch (Exception e) {
//            log.error("获取ffmpeg路径异常", e);
//            return "ffmpeg";
//        }
    }

    public static String getLibFfprobePath() {
        return "ffprobe";
////         linux系统会出现卡死
//        try {
//            return Loader.load(org.bytedeco.ffmpeg.ffprobe.class);
//        } catch (Exception e) {
//            log.error("获取ffprobe路径异常", e);
//            return "ffprobe";
//        }
    }

    @Override
    public String getFfprobePath() {
        String ffprobePath = configService.getValue(SystemKey.BASE_NAME, SystemKey.Key.FFPROBE_PATH, "").getValue();

        if (StringUtils.isEmpty(ffprobePath)) {
            return getLibFfprobePath();
        } else {
            File file = new File(ffprobePath);
            if (file.exists()) {
                return file.getAbsolutePath();
            } else {
                return getLibFfprobePath();
            }
        }
    }

    /**
     * 将视频转换成适合plex 直接播放的格式
     * 统一转换成 v:h264，8bit,audio暂时copy ，s:copy
     * mkv保持原样。其他换成mp4
     *
     * @param movieFileId 影片文件id
     */
    @Override
    public void convertToPlexAdapterVideo(int movieFileId, Handler successHandler, Handler failHandler) {

        MovieFile movieFile = movieFileService.getById(movieFileId);
        VideoInfo videoInfo = videoInfoService.getByMovieFileId(movieFileId);

        if (StringUtils.equals(videoInfo.getBitsPerRaw(), "8")
                && !StringUtils.endsWithIgnoreCase(movieFile.getFilePath(), ".wmv")

        ) {
            return;
        }
        String ffmpeg = this.getFfmpegPath();
        String tempChar = "-" + System.currentTimeMillis();
        String tail = "";
        if (movieFile.getFilePath().endsWith(".mkv")) {
            tail = tempChar + ".mkv";
        } else {
            tail = tempChar + ".mp4";
        }
        File sourceVideoFile = new File(movieFile.getFilePath());
        File destFile = new File(sourceVideoFile.getParentFile(), FileUtils.getPrefixName(sourceVideoFile.getName()) + tail);
        ProcessBuilder pb = null;
        if (StringUtils.endsWithIgnoreCase(movieFile.getFilePath(), ".wmv")) {
            pb = new ProcessBuilder(ffmpeg,
                    "-i", movieFile.getFilePath(),
                    //编码
                    "-c:v", "h264",
                    //预设
                    "-preset", "medium",
                    //8 bit 通过 ffmpeg.exe -h encoder=libx264 查询 h264参数
                    "-pix_fmt", "yuv420p",
                    "-c:s", "copy",
                    "-y",
                    destFile.getAbsolutePath());
        } else {
            pb = new ProcessBuilder(ffmpeg,
                    "-i", movieFile.getFilePath(),
                    //编码
                    "-c:v", "h264",
                    //预设
                    "-preset", "medium",
                    //8 bit 通过 ffmpeg.exe -h encoder=libx264 查询 h264参数
                    "-pix_fmt", "yuv420p",
                    "-c:s", "copy",
                    "-c:a", "copy",
                    "-y",
                    destFile.getAbsolutePath());
        }

        FfmpegTask task = new FfmpegTask("转换成适合plex的视频类型:" + sourceVideoFile.getName(),
                pb,
                videoInfo.getDurationInSeconds().doubleValue())
                .successHandle(o -> {
                    //校验是否真的运行成功
                    if (destFile.length() < 5 * 1024 * 1024) {
                        log.error("ffmpeg 运行错误，大小异常;{}", destFile.getAbsolutePath());
                        return;
                    }
                    FfprobeResult videoInfoProbeResult = VideoUtils.getVideoInfoProbeResult(destFile.getAbsolutePath(), ffmpegService.getFfprobePath());
                    if (videoInfoProbeResult.getStreams().size() < 2) {
                        log.error("ffmpeg 运行错误，文件异常;{}", destFile.getAbsolutePath());
                        return;
                    }
                    //删除源文件
                    String sourceVideoFileAbsolutePath = sourceVideoFile.getAbsolutePath();
                    boolean flag = sourceVideoFile.renameTo(new File(sourceVideoFile.getAbsoluteFile() + ".backup"));
                    if (!flag) {
                        log.error("重命名失败{}", sourceVideoFileAbsolutePath);
                        return;
                    }
                    //dest文件重命名成原文件名
                    flag = destFile.renameTo(new File(sourceVideoFileAbsolutePath));

                    if (!flag) {
                        log.error("重命名失败2{}", sourceVideoFileAbsolutePath);
                        return;
                    }
                    movieFileService.updateFileInfo(movieFileId);
                    if (successHandler != null) {
                        successHandler.handle(movieFile);
                    }

//            FileUtils.openDirectoryAndSelectFile(new File(sourceVideoFileAbsolutePath));
                })
                .errorHandle((o) -> {
                    if (destFile.exists()) {
                        destFile.delete();
                    }

                    if (failHandler != null) {
                        failHandler.handle(null);
                    }
                });
        asyncHandleService.runSlowFfmpegTask(task);


    }


    @Override
    public void addAc3AudioStream(int movieFileId, Handler successHandler, Handler failHandler) {
        MovieFile movieFile = movieFileService.getById(movieFileId);
        List<AudioInfo> audioInfoList = audioInfoService.selectByMovieFileId(movieFileId);
        VideoInfo videoInfo = videoInfoService.getByMovieFileId(movieFileId);
        for (AudioInfo audio : audioInfoList) {
            if (StringUtils.equals(audio.getCodec(), "ac3")) {
                return;
            }
        }
        String ffmpeg = this.getFfmpegPath();
        String tempChar = "-" + System.currentTimeMillis();
        String tail = "";
        if (movieFile.getFilePath().endsWith(".mkv")) {
            tail = tempChar + ".mkv";
        } else {
            tail = tempChar + ".mp4";
        }

        File sourceVideoFile = new File(movieFile.getFilePath());
        File destFile = new File(sourceVideoFile.getParentFile(), FileUtils.getPrefixName(sourceVideoFile.getName()) + tail);

        ProcessBuilder pb = new ProcessBuilder(ffmpeg,
                "-i", movieFile.getFilePath(),
                //选择所有流
                "-map", "0",
                //选择第一个音频流
                "-map", "0:a:0",
                "-c", "copy",
                //修改第一个音频流为ac3格式
                "-c:a:0", "ac3",
                "-y",
                destFile.getAbsolutePath());

        asyncHandleService.runSlowFfmpegTask(new FfmpegTask("添加一个ac3音频流:" + sourceVideoFile.getName(), pb, videoInfo.getDurationInSeconds().doubleValue()).errorHandle((o) -> {
            if (destFile.exists()) {
                destFile.delete();
            }
            if (failHandler != null) {
                failHandler.handle(null);
            }
        }).successHandle((o) -> {
            //校验是否真的运行成功
            if (destFile.length() < 5 * 1024 * 1024) {
                log.error("ffmpeg 运行错误，大小异常;{}", destFile.getAbsolutePath());
                return;
            }
            FfprobeResult videoInfoProbeResult = VideoUtils.getVideoInfoProbeResult(destFile.getAbsolutePath(), ffmpegService.getFfprobePath());
            if (videoInfoProbeResult.getStreams().size() < 2) {
                log.error("ffmpeg 运行错误，文件异常;{}", destFile.getAbsolutePath());
                return;
            }
            //删除源文件
            String sourceVideoFileAbsolutePath = sourceVideoFile.getAbsolutePath();
            boolean flag = sourceVideoFile.renameTo(new File(sourceVideoFile.getAbsoluteFile() + ".backup"));
            if (!flag) {
                log.error("重命名失败{}", sourceVideoFileAbsolutePath);
                return;
            }
            //dest文件重命名成原文件名
            flag = destFile.renameTo(new File(sourceVideoFileAbsolutePath));

            if (!flag) {
                log.error("重命名失败2{}", sourceVideoFileAbsolutePath);
                return;
            }
            movieFileService.updateFileInfo(movieFileId);
            if (successHandler != null) {
                successHandler.handle(null);
            }
//            FileUtils.openDirectoryAndSelectFile(new File(sourceVideoFileAbsolutePath));
        }));


    }


    @Override
    public String extractSubtitle(Integer movieFileId, Integer streamIndex, SubtitleTypeEnum subtitleTypeEnum) {
        MovieFile movieFile = movieFileService.getById(movieFileId);
        VideoInfo videoInfo = videoInfoService.getByMovieFileId(movieFileId);
        //将要写入的内容写到file文件中
        String ffmpeg = this.getFfmpegPath();

        try {
            File tempFile = File.createTempFile(movieFile.getUuid() + "-" + streamIndex, "." + subtitleTypeEnum.tail);
            tempFile.deleteOnExit();
            ProcessBuilder pb = new ProcessBuilder(ffmpeg, "-i",
                    movieFile.getFilePath(),
                    "-map",
                    "0:" + streamIndex,
                    "-y", tempFile.getAbsolutePath());
            new FfmpegTask("提取字幕", pb, videoInfo.getDurationInSeconds().doubleValue()).run();
            try (FileInputStream fileInputStream = new FileInputStream(tempFile)) {
                return IOUtils.toString(fileInputStream, StandardCharsets.UTF_8);
            }


        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }


    @Override
    public void addSubtitleToMovieFile(Integer movieFileId, String assSubtitlePath, File destFile, Handler successHandler, Handler failHandler) {
        MovieFile movieFile = movieFileService.getById(movieFileId);
        VideoInfo videoInfo = videoInfoService.getByMovieFileId(movieFileId);
        //将要写入的内容写到file文件中
        String ffmpeg = this.getFfmpegPath();
        ProcessBuilder pb = new ProcessBuilder(ffmpeg, "-i", assSubtitlePath, "-y", destFile.getAbsolutePath());
        asyncHandleService.runSlowFfmpegTask(new FfmpegTask("转换字幕", pb, videoInfo.getDurationInSeconds().doubleValue()).successHandle((o) -> {
            //保存至movieFile
            subtitleInfoService.addSubtitleToMovieFile(movieFile.getMovieId(), destFile);
            if (successHandler != null) {
                successHandler.handle(null);
            }
        }));
    }


    @Override
    public String convertSubtitleType(String content, SubtitleTypeEnum subtitleTypeEnum, SubtitleTypeEnum targetType) {
        try {
            File tempFile = File.createTempFile(UuidUtils.getStringUuid(), "." + subtitleTypeEnum.tail);
            FileUtils.write(content, tempFile);
            String s = convertSubtitleType(tempFile, targetType);
            tempFile.deleteOnExit();
            return s;

        } catch (Exception e) {
            log.error("error is ", e);
            throw new RuntimeException(e);
        }
    }


    @Override
    public String convertSubtitleType(File sourceFile, SubtitleTypeEnum targetType) {
        try {
            File tempTargetFile = File.createTempFile(UuidUtils.getStringUuid(), "." + targetType.tail);
            tempTargetFile.deleteOnExit();
            String ffmpeg = this.getFfmpegPath();
            //检测原字幕。如果不是utf-8 则先转换成utf-8
            String encoding = FileUtils.getEncoding(sourceFile);
            if (StringUtils.isNotEmpty(encoding) && !StringUtils.equalsIgnoreCase(encoding, "utf-8")) {
                String text = FileUtils.toText(sourceFile, Charset.forName(encoding));
                File tempFile = File.createTempFile(UuidUtils.getStringUuid(), "." + targetType.tail);
                FileUtils.write(text, tempFile);
                sourceFile = tempFile;
                tempFile.deleteOnExit();
            }


            ProcessBuilder pb = new ProcessBuilder(ffmpeg, "-i", sourceFile.getAbsolutePath(), "-y", tempTargetFile.getAbsolutePath());
            new FfmpegTask("转换字幕", pb, 1D).run();
            return FileUtils.toText(tempTargetFile);
        } catch (Exception e) {
            log.error("error is ", e);
            throw new RuntimeException(e);
        }
    }


    @Override
    public FfmpegTask generateVideoImage(String movieFilePath, double second, File destFile) {
        //将要写入的内容写到file文件中
        String ffmpeg = this.getFfmpegPath();
        ProcessBuilder pb = new ProcessBuilder(ffmpeg, "-ss", second + "", "-i", movieFilePath, "-frames:v", "1", "-y", destFile.getAbsolutePath());
        return new FfmpegTask("提取图片", pb, 1D);
    }


    @Override
    public FfmpegTask generateVideoGif(String movieFilePath, int width, int height, double second, double duration, File destFile) {
        String ffmpeg = this.getFfmpegPath();
        try {
            ProcessBuilder pb = new ProcessBuilder(ffmpeg,
                    "-ss", second + "",
                    "-t", duration + "",
                    "-i", movieFilePath,
                    "-metadata", "provider_name=demo",
                    "-metadata", "service_name=demo",
//                    "-s", width + "x" + height,
                    "-vf", "scale=" + width + ":" + height,
                    "-r", "15",
                    "-y", destFile.getAbsolutePath());
            return new FfmpegTask("提取gif", pb, duration);
        } catch (Exception e) {
            log.error("error is ", e);
            throw e;
        }
    }


    @Override
    public FfmpegTask generateVideoPreviewFragment(String movieFilePath, int width, int height, double second, double duration, Integer vBItRate, Integer aBitRate, File destFile) {
        String ffmpeg = this.getFfmpegPath();
        try {
            ProcessBuilder pb = new ProcessBuilder(
                    ffmpeg,
                    "-ss", second + "",
                    "-i", movieFilePath,
                    "-t", duration + "",
                    "-vf", "scale=" + width + ":" + height,
                    "-c:v", "libvpx",
                    "-c:a", "opus",
                    "-sn",
                    "-strict", "-2",
                    "-b:v", vBItRate + "K",
                    "-b:a", aBitRate + "K",
                    "-f", "webm",
                    "-y", destFile.getAbsolutePath());
            return new FfmpegTask("提取视频片段", pb, duration);
        } catch (Exception e) {
            log.error("error is ", e);
            throw e;
        }
    }

    /**
     * 转换图片
     *
     * @param imageFilePath 图片地址
     * @param width         宽度
     * @param quality       质量 1-100
     * @param destFile      输出地址
     */
    @Override
    public FfmpegTask convertImage(String imageFilePath, int width, int quality, File destFile) {
        String ffmpeg = this.getFfmpegPath();
        try {
            ProcessBuilder pb = new ProcessBuilder(
                    ffmpeg,
                    "-i", imageFilePath,
                    "-vf", "scale=" + width + ":" + -1,
                    "-q:a", quality + "",
                    "-y", destFile.getAbsolutePath());
            return new FfmpegTask("修改图片类型", pb);
        } catch (Exception e) {
            log.error("error is ", e);
            throw e;
        }
    }

    @Override
    public FfmpegTask convertWebmToMp4(byte[] webmBytes, Double duration, File mp4File) {
        File tempFile = FileUtils.createTempFile(UUID.randomUUID().toString(), ".webm");
        String ffmpeg = this.getFfmpegPath();

        FileUtils.write(webmBytes, tempFile);
        tempFile.deleteOnExit();

        List<String> processCommandList = new ArrayList<>();
        processCommandList.add(ffmpeg);
        //添加输入
        processCommandList.add("-i");
        processCommandList.add(tempFile.getAbsolutePath());

        processCommandList.add("-c:v");
        processCommandList.add("h264");

//        processCommandList.add("-an");
        //添加输出地址
        processCommandList.add("-y");
        processCommandList.add(mp4File.getAbsolutePath());

        ProcessBuilder pb = new ProcessBuilder(processCommandList);
        //合并
        return new FfmpegTask("webm转MP4", pb, duration);

    }

    @Override
    public FfmpegTask convertWebmToGif(byte[] webmBytes, Integer width, Double duration, File gifFile) {
        File tempFile = FileUtils.createTempFile(UUID.randomUUID().toString(), ".webm");
        String ffmpeg = this.getFfmpegPath();

        FileUtils.write(webmBytes, tempFile);
        tempFile.deleteOnExit();

        List<String> processCommandList = new ArrayList<>();
        processCommandList.add(ffmpeg);
        //添加输入
        processCommandList.add("-i");
        processCommandList.add(tempFile.getAbsolutePath());

        processCommandList.add("-r");
        processCommandList.add("15");
        processCommandList.add("-b:v");
        processCommandList.add("2M");


        processCommandList.add("-movflags");
        processCommandList.add("+faststart");

        processCommandList.add("-vf");
        if (width != null) {
            processCommandList.add("scale=" + width + ":-1");
        } else {
            processCommandList.add("scale=400:-1");

        }


//        processCommandList.add("-an");
        //添加输出地址
        processCommandList.add("-y");
        processCommandList.add(gifFile.getAbsolutePath());

        ProcessBuilder pb = new ProcessBuilder(processCommandList);
        //合并
        return new FfmpegTask("webm转Gif", pb, duration);

    }

    @Override
    public FfmpegTask generateVideoPreviewTotalFragmentWithoutAudio(String movieFilePath, int width, int height, Long videoTotalSecond, int partCount, double duration, Integer vBItRate, Integer aBitRate, File destFile) {
        String ffmpeg = this.getFfmpegPath();
        try {
            List<File> fileList = new ArrayList<>();
            long startIndexBase = videoTotalSecond / (partCount + 1);
            CountDownLatch cdl = new CountDownLatch(partCount);
            //单个长度
            double singleGifDuration = duration / partCount;
            for (int i = 1; i <= partCount; i++) {
                double startSecond = startIndexBase * i;
                File gifFile = File.createTempFile(UUID.randomUUID().toString(), ".webm");
                fileList.add(gifFile);
                log.info("添加一个任务------------------------------");

                FfmpegTask ffmpegTask = ffmpegService.generateVideoPreviewFragment(movieFilePath, width, height, startSecond, singleGifDuration, vBItRate, aBitRate, gifFile)
                        .successHandle(v -> cdl.countDown());

                asyncHandleService.runSlowFfmpegTask(ffmpegTask);
            }
            //TODO 错误分支
            log.info("正在等待");
            boolean await = cdl.await(5, TimeUnit.MINUTES);
            if (!await) {
                throw new ServiceException("异常" + movieFilePath);
            }
            List<String> processCommandList = new ArrayList<>();
            processCommandList.add(ffmpeg);
            //添加输入
            for (File file : fileList) {
                processCommandList.add("-i");
                processCommandList.add(file.getAbsolutePath());
            }

            //添加复合滤镜
            processCommandList.add("-filter_complex");
            StringBuffer sb = new StringBuffer();

            int count = 0;
            for (File file : fileList) {
                sb.append("[").append(count).append(":v]");
                count++;
            }
            sb.append("concat=n=").append(fileList.size()).append(":v=1[outv]");
            processCommandList.add(sb.toString());

            processCommandList.add("-map");
            processCommandList.add("[outv]");

            //添加视频参数
//            processCommandList.add("-vf");
//            processCommandList.add("scale=" + width + ":" + height);

            processCommandList.add("-b:v");
            processCommandList.add(vBItRate + "K");

            processCommandList.add("-an");
            //添加输出地址
            processCommandList.add("-y");
            processCommandList.add(destFile.getAbsolutePath());

            ProcessBuilder pb = new ProcessBuilder(processCommandList);
            //合并
            return new FfmpegTask("合并视频片段", pb, duration);

        } catch (Exception e) {
            log.error("error is ", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public FfmpegTask generateVideoPreviewTotalFragment(String movieFilePath, int width, int height, Long videoTotalSecond, int partCount, double duration, Integer vBItRate, Integer aBitRate, File destFile) {
        String ffmpeg = this.getFfmpegPath();
        try {
            List<File> fileList = new ArrayList<>();
            long startIndexBase = videoTotalSecond / (partCount + 1);
            CountDownLatch cdl = new CountDownLatch(partCount);
            //单个长度
            double singleGifDuration = duration / partCount;
            for (int i = 1; i <= partCount; i++) {
                double startSecond = startIndexBase * i;
                File gifFile = File.createTempFile(UUID.randomUUID().toString(), ".webm");
                fileList.add(gifFile);
                log.info("添加一个任务------------------------------");

                FfmpegTask ffmpegTask = ffmpegService.generateVideoPreviewFragment(movieFilePath, width, height, startSecond, singleGifDuration, vBItRate, aBitRate, gifFile)
                        .successHandle(v -> cdl.countDown());

                asyncHandleService.runSlowFfmpegTask(ffmpegTask);
            }
            //TODO 错误分支
            log.info("正在等待");
            boolean await = cdl.await(5, TimeUnit.MINUTES);
            if (!await) {
                throw new ServiceException("异常" + movieFilePath);
            }
            List<String> processCommandList = new ArrayList<>();
            processCommandList.add(ffmpeg);
            //添加输入
            for (File file : fileList) {
                processCommandList.add("-i");
                processCommandList.add(file.getAbsolutePath());
            }

            //添加复合滤镜
            processCommandList.add("-filter_complex");
            StringBuffer sb = new StringBuffer();

            int count = 0;
            for (File file : fileList) {
                sb.append("[").append(count).append(":v][").append(count).append(":a]");
                count++;
            }
            sb.append("concat=n=").append(fileList.size()).append(":v=1:a=1[outv][outa]");
            processCommandList.add(sb.toString());

            processCommandList.add("-map");
            processCommandList.add("[outv]");
            processCommandList.add("-map");
            processCommandList.add("[outa]");

            //添加视频参数
//            processCommandList.add("-vf");
//            processCommandList.add("scale=" + width + ":" + height);

            processCommandList.add("-b:v");
            processCommandList.add(vBItRate + "K");

            processCommandList.add("-b:a");
            processCommandList.add(aBitRate + "K");
            //添加输出地址
            processCommandList.add("-y");
            processCommandList.add(destFile.getAbsolutePath());

            ProcessBuilder pb = new ProcessBuilder(processCommandList);
            //合并
            return new FfmpegTask("合并视频片段", pb, duration);

        } catch (Exception e) {
            log.error("error is ", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public FfmpegTask generateVideoPreviewGif(String movieFilePath,
                                              int width,
                                              int height,
                                              Long videoTotalSecond,
                                              int partCount,
                                              double duration,
                                              File destFile
    ) {
        String ffmpeg = this.getFfmpegPath();
        try {
            List<File> gifList = new ArrayList<>();
            long startIndexBase = videoTotalSecond / (partCount + 1);
            CountDownLatch cdl = new CountDownLatch(partCount);
            //单个gif长度
            double singleGifDuration = duration / partCount;
            for (int i = 1; i <= partCount; i++) {
                double startSecond = startIndexBase * i;
                File gifFile = File.createTempFile(UUID.randomUUID().toString(), ".ts");
                gifList.add(gifFile);

                FfmpegTask ffmpegTask = ffmpegService.generateVideoGif(movieFilePath, width, height, startSecond, singleGifDuration, gifFile)
                        .successHandle(v -> cdl.countDown());

                asyncHandleService.runSlowFfmpegTask(ffmpegTask);
            }
            //TODO 错误分支
            log.info("正在等待");
            boolean await = cdl.await(1, TimeUnit.MINUTES);
            if (!await) {
                throw new ServiceException("异常");
            }
            //"concat:E:\\aa\\1.gif|E:\\aa\\2.gif"
            String concatContent = "concat:";
            String join = StringUtils.join(gifList, "|");
            concatContent = concatContent + join;

            ProcessBuilder pb = new ProcessBuilder(ffmpeg,
                    "-i", concatContent,
                    "-vf", "scale=" + width + ":" + height,
                    "-r", "15",
                    "-y", destFile.getAbsolutePath());
            //合并
            return new FfmpegTask("合并gif", pb, duration);

        } catch (Exception e) {
            log.error("error is ", e);
            throw new RuntimeException(e);
        }
    }

}
