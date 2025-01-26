package com.qihong.service;

import com.qihong.common.Handler;
import com.qihong.common.task.FfmpegTask;
import com.qihong.model.enums.SubtitleTypeEnum;

import java.io.File;

public interface FfmpegService {

    String getFfmpegPath();

    String getFfprobePath();

    void convertToPlexAdapterVideo(int movieId, Handler successHandler, Handler failHandler);

    /**
     * 添加一个ac3 音频流
     *
     * @param movieId
     */
    void addAc3AudioStream(int movieId, Handler successHandler, Handler failHandler);

    /**
     * 提取视频字幕
     *
     * @param movieFileId 视频id
     * @param streamIndex 流index
     */
    String extractSubtitle(Integer movieFileId, Integer streamIndex, SubtitleTypeEnum subtitleTypeEnum);

    /**
     * 转换字幕
     *
     * @param movieFileId
     * @param assSubtitlePath
     * @param destFile
     */
    void addSubtitleToMovieFile(Integer movieFileId, String assSubtitlePath, File destFile, Handler successHandler, Handler failHandler);

    String convertSubtitleType(String content, SubtitleTypeEnum subtitleTypeEnum, SubtitleTypeEnum targetType);

    String convertSubtitleType(File sourceFile, SubtitleTypeEnum targetType);

    /**
     * 截取视频图片
     *
     * @param movieFilePath 文件路径
     * @param second        时间
     * @param destFile      输出文件
     */
    FfmpegTask generateVideoImage(String movieFilePath, double second, File destFile);

    /**
     * 截取视频Gif
     *
     * @param movieFilePath 视频地址
     * @param width         宽度
     * @param height        高度
     * @param second        开始秒数
     * @param duration      持续几秒
     * @param destFile      输出文件
     */
    FfmpegTask generateVideoGif(String movieFilePath, int width, int height, double second, double duration, File destFile);

    /**
     * 生成视频的视频片段
     *
     * @param movieFilePath 视频地址
     * @param width         宽度
     * @param height        高度
     * @param second        开始秒数
     * @param duration      持续几秒
     * @param vBItRate      视频码率
     * @param aBitRate      音频码率 -1表示不要音频流
     * @param destFile      输出文件
     * @return
     */
    FfmpegTask generateVideoPreviewFragment(String movieFilePath, int width, int height, double second, double duration, Integer vBItRate, Integer aBitRate, File destFile);

    /**
     * 生成视频的总体预览gif
     *
     * @param movieFilePath    视频文件地址
     * @param width            gif宽度
     * @param height           gif高度
     * @param videoTotalSecond 视频总秒数
     * @param partCount        截取片段的数量
     * @param duration         gif总长度
     * @param destFile         gif存放地址
     */
    FfmpegTask generateVideoPreviewGif(String movieFilePath,
                                       int width,
                                       int height,
                                       Long videoTotalSecond,
                                       int partCount,
                                       double duration,
                                       File destFile
    );

    FfmpegTask convertImage(String imageFilePath, int width, int quality, File destFile);

    FfmpegTask generateVideoPreviewTotalFragmentWithoutAudio(String movieFilePath, int width, int height, Long videoTotalSecond, int partCount, double duration, Integer vBItRate, Integer aBitRate, File destFile);

    /**
     * 生成视频的总体预览视频片段
     * <p>
     * <p>
     * C:\myfile\ffmpeg-n4.4-latest-win64-gpl-4.4\bin\ffmpeg
     * -i C:\myfile\temp\output1.webm -i C:\myfile\temp\output2.webm -i C:\myfile\temp\output3.webm -i C:\myfile\temp\output4.webm -i C:\myfile\temp\output5.webm
     * -filter_complex "[0:v][0:a][1:v][1:a][2:v][2:a][3:v][3:a][4:v][4:a]concat=n=5:v=1:a=1[outv][outa]" -map "[outv]" -map "[outa]"
     * -b:a 32K -b:v 225K outputmerge2.webm
     *
     * @param movieFilePath    视频文件地址
     * @param width            宽度
     * @param height           高度
     * @param videoTotalSecond 视频总秒数
     * @param partCount        截取片段的数量
     * @param duration         总长度
     * @param vBItRate         视频码率
     * @param aBitRate         音频码率
     * @param destFile         存放地址
     */
    FfmpegTask generateVideoPreviewTotalFragment(String movieFilePath,
                                                 int width,
                                                 int height,
                                                 Long videoTotalSecond,
                                                 int partCount,
                                                 double duration,
                                                 Integer vBItRate,
                                                 Integer aBitRate,
                                                 File destFile
    );

    FfmpegTask convertWebmToMp4(byte[] webmBytes, Double duration, File mp4File);

    FfmpegTask convertWebmToGif(byte[] webmBytes, Integer width, Double duration, File gifFile);
}
