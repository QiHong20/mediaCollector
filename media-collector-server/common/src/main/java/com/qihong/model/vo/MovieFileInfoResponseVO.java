package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.model.entity.AudioInfo;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.SubtitleInfo;
import com.qihong.model.entity.VideoInfo;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.utils.BeanUtils;
import com.qihong.utils.DateUtils;
import com.qihong.utils.FileUtils;
import lombok.Data;

import java.util.List;

@Data
public class MovieFileInfoResponseVO {
    private Integer id;
    /**
     * 电影id
     */
    private Integer movieId;
    /**
     * 类型
     * @see MovieFileTypeEnum#getType()
     */
    private Integer type;
    /**
     * 文件地址
     */
    private String filePath;
    /**
     * 来源
     */
    private Integer source;
    /**
     * 是否下载完成
     */
    private Integer downloaded;
    /**
     * 高度
     */
    private Integer height;
    /**
     * 宽度
     */
    private Integer width;
    /**
     * 编码
     */
    private String encode;
    /**
     * 播放时间
     */
    private Long runtime;
    /**
     * 文件大小
     */
    private Long fileSize;
    /**
     * 视频信息
     */
    private VideoInfo videoInfo;
    /**
     * 音频信息
     */
    private List<AudioInfo> audioInfoList;
    /**
     * 字幕信息
     */
    private List<SubtitleInfo> subtitleInfoList;


    @JsonProperty("prettyFileSize")
    public String prettyFileSize() {
        if (fileSize == null) {
            return "";
        }
        return FileUtils.toPrettyFileSize(fileSize);
    }

    @JsonProperty("duration")
    public String duration() {
        if (runtime != null) {
            return DateUtils.convertToPrettyDuration(runtime);
        }
        return "";
    }

    public static MovieFileInfoResponseVO from(MovieFile movieFile) {
        return BeanUtils.copy(movieFile, MovieFileInfoResponseVO.class);
    }
}
