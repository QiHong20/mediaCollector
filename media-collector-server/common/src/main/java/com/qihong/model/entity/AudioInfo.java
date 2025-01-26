package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.qihong.model.vo.FfprobeResult;
import com.qihong.utils.VideoUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public class AudioInfo {


    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer movieId;

    private Integer movieFileId;
    private String codec;
    private String language;
    private Integer channels;

    private Integer bitRate;

    @TableField("`index`")
    private Integer index;

    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    public static List<AudioInfo> create(FfprobeResult videoInfoProbeResult, MovieFile movieFile) {
        List<AudioInfo> audioInfos = new ArrayList<>();
        if (!CollectionUtils.isEmpty(videoInfoProbeResult.getStreams())) {
            for (FfprobeResult.Stream stream : videoInfoProbeResult.getStreams()) {
                if (StringUtils.equals(stream.getCodec_type(), "audio")) {
                    AudioInfo audioInfo = new AudioInfo();
                    audioInfo.setMovieId(movieFile.getMovieId());
                    audioInfo.setMovieFileId(movieFile.getId());
                    audioInfo.setCodec(stream.getCodec_name());
                    if (!StringUtils.isEmpty(stream.getBit_rate())) {
                        audioInfo.setBitRate(VideoUtils.getBitRate(stream.getBit_rate()));
                    }
                    audioInfo.setChannels(stream.getChannels());
                    if (stream.getTags() != null) {
                        audioInfo.setLanguage(stream.getTags().getLanguage());
                    }
                    audioInfo.setIndex(stream.getIndex());
                    audioInfos.add(audioInfo);
                }
            }
        }
        return audioInfos;
    }
}
