package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.qihong.model.enums.SubtitleSourceEnum;
import com.qihong.model.vo.FfprobeResult;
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
public class SubtitleInfo {

    @TableId(type = IdType.AUTO)
    private Integer id;


    @TableField("`index`")
    private Integer index;

    private Integer movieId;
    private Integer tvId;
    private Integer tvEpisodeId;
    private String language;
    private String languageTitle;
    /**
     * @see SubtitleSourceEnum#getType()
     */
    private Integer source;

    private String format;

    private Integer movieFileId;

    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    public static List<SubtitleInfo> create(FfprobeResult ffprobeResult, MovieFile movieFile) {
        List<SubtitleInfo> subtitleInfos = new ArrayList<>();
        if (!CollectionUtils.isEmpty(ffprobeResult.getStreams())) {
            for (FfprobeResult.Stream stream : ffprobeResult.getStreams()) {
                if (StringUtils.equals(stream.getCodec_type(), "subtitle")) {
                    SubtitleInfo subtitleInfo = new SubtitleInfo();
                    subtitleInfo.setMovieId(movieFile.getMovieId());
                    subtitleInfo.setTvEpisodeId(movieFile.getTvEpisodeId());
                    subtitleInfo.setTvId(movieFile.getTvId());
                    subtitleInfo.setMovieFileId(movieFile.getId());
                    subtitleInfo.setSource(SubtitleSourceEnum.BUILTIN.getType());
                    if (stream.getTags() != null) {
                        subtitleInfo.setLanguage(stream.getTags().getLanguage());
                        subtitleInfo.setLanguageTitle(stream.getTags().getTitle());
                    }
                    subtitleInfo.setFormat(stream.getCodec_name());
                    subtitleInfo.setIndex(stream.getIndex());
                    subtitleInfos.add(subtitleInfo);
                }
            }
        }
        return subtitleInfos;
    }
}
