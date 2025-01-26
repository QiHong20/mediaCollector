package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.qihong.model.vo.FfprobeResult;
import com.qihong.utils.DateUtils;
import com.qihong.utils.VideoUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.Optional;

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@Slf4j
public class VideoInfo {

    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer movieId;

    private Integer tvId;

    private Integer tvSeasonId;

    private Integer tvEpisodeId;

    private Integer movieFileId;
    /**
     * 是否是默认视频流 1 默认 0 非
     */
    private Integer defaultValue;
    private String codec;
    private String aspect;
    private Integer width;
    private Integer height;


    private Long durationInSeconds;
    private String stereoMode;
    /**
     * 比特深度
     */
    private String bitsPerRaw;
    /**
     * 帧率
     */
    private Float frameRate;
    /**
     * 比特率
     */
    private Integer bitRate;

    private String pixFmt;

    /**
     * 不同于movieActor表中的演员。这个是视频文件meta信息中自带的艺术家
     */

    private String artist;
    /**
     * 视频文件meta信息中自带的date
     */

    private String date;
    /**
     * 这个是视频文件meta信息中自带的title
     */

    private String title;
    /**
     * 这个是视频文件meta信息中自带的类别
     */

    private String genre;
    /**
     * 频文件meta信息中自带的备注
     */

    private String comment;
    @TableField("`index`")
    private Integer index;

    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;




    public static VideoInfo create(FfprobeResult ffprobeResult, MovieFile movieFile) {
        if (CollectionUtils.isEmpty(ffprobeResult.getStreams())) {
            return null;
        }
        for (FfprobeResult.Stream stream : ffprobeResult.getStreams()) {
            if (StringUtils.equals(stream.getCodec_type(), "video")) {
                VideoInfo videoInfo = new VideoInfo();
                videoInfo.setMovieId(movieFile.getMovieId());
                videoInfo.setTvId(movieFile.getTvId());
                videoInfo.setTvSeasonId(movieFile.getTvSeasonId());
                videoInfo.setTvEpisodeId(movieFile.getTvEpisodeId());
                videoInfo.setMovieFileId(movieFile.getId());
                videoInfo.setCodec(stream.getCodec_name());
                try {
                    videoInfo.setDurationInSeconds((long) DateUtils.getSecondOfDay(stream.getTags().getDURATION()));
                } catch (Exception e) {
                    videoInfo.setDurationInSeconds((long) Double.parseDouble(ffprobeResult.getFormat().getDuration()));
                }
                videoInfo.setWidth(stream.getWidth());
                videoInfo.setPixFmt(stream.getPix_fmt());
                videoInfo.setHeight(stream.getHeight());
                videoInfo.setBitsPerRaw(getBitsPerRaw(stream));
                videoInfo.setBitRate(VideoUtils.getBitRate(ffprobeResult.getFormat().getBit_rate()));
                videoInfo.setFrameRate(getFrameRate(stream));
                if (stream.getDisposition() != null) {
                    videoInfo.setDefaultValue(stream.getDisposition().getDefaultValue());
                } else {
                    videoInfo.setDefaultValue(1);
                }
                videoInfo.setAspect(String.format("%f.2", (float) stream.getWidth() / stream.getHeight()));
                Optional.ofNullable(ffprobeResult.getFormat()).map(FfprobeResult.Format::getTags).ifPresent(v -> {
                    if (!StringUtils.isEmpty(v.getArtist())) {
                        videoInfo.setArtist(v.getArtist());
                    }
                    if (!StringUtils.isEmpty(v.getGenre())) {
                        videoInfo.setGenre(v.getGenre());
                    }
                    if (!StringUtils.isEmpty(v.getComment())) {
                        videoInfo.setComment(v.getComment());
                    }
                    if (!StringUtils.isEmpty(v.getDate())) {
                        videoInfo.setDate(v.getDate());
                    }
                    if (!StringUtils.isEmpty(v.getTitle())) {
                        videoInfo.setTitle(v.getTitle());
                    }
                });
                videoInfo.setIndex(stream.getIndex());
                return videoInfo;
            }
        }
        return null;
    }

    private static String getBitsPerRaw(FfprobeResult.Stream stream) {
        if (!StringUtils.isEmpty(stream.getBits_per_raw_sample())) {
            return stream.getBits_per_raw_sample();
        } else if (StringUtils.equals(stream.getPix_fmt(), "yuv420p")) {
            return "8";
        } else if (StringUtils.equals(stream.getPix_fmt(), "yuv420p10le") || StringUtils.equals(stream.getPix_fmt(), "yuv444p10le")) {
            return "10";
        } else {
            return "unknown";
        }

    }

    private static Float getFrameRate(FfprobeResult.Stream stream) {
        //如果avg_frame_rate不为空，则通过avg_frame_rate计算帧率 否则通过r_frame_rate
        String avgFrameRate;
        avgFrameRate = stream.getAvg_frame_rate();
        String[] nums = StringUtils.splitByWholeSeparator(avgFrameRate, "/");
        Float v = Float.parseFloat(nums[0]) / Float.parseFloat(nums[1]);
        if (v.isNaN()) {
            avgFrameRate = stream.getR_frame_rate();
            nums = StringUtils.splitByWholeSeparator(avgFrameRate, "/");
            return Float.parseFloat(nums[0]) / Float.parseFloat(nums[1]);
        } else {
            return v;
        }
    }
}
