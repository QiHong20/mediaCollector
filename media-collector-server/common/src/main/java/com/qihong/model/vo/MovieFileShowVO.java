package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.enums.MovieFileSourceEnum;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.model.enums.ResolutionEnum;
import com.qihong.utils.BeanUtils;
import com.qihong.utils.MovieFileUrlUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 电影相关的文件 包括电影文件，字幕，海报等
 */
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@Slf4j
public class MovieFileShowVO {
    private Integer id;

    /**
     * uuid
     */
    private String uuid;
    /**
     * 电影id
     */
    private Integer movieId;
    /**
     * 库id
     */
    private Integer libraryId;
    /**
     * 类型
     *
     * @see MovieFileTypeEnum#getType()
     */
    private Integer type;

    @JsonProperty("resolution")
    public String Resolution() {
        try {
            return ResolutionEnum.getResolutionPretty(getWidth(), getHeight());
        } catch (Exception e) {
            return "unknown";
        }
    }

    @JsonProperty("typeName")
    public String getTypeName() {
        return MovieFileTypeEnum.parse(type).getMessage();
    }

    @JsonProperty("isImage")
    public Boolean isImage() {
        MovieFileTypeEnum movieFileType = getMovieFileType();

        return MovieFileTypeEnum.getImageTypes().contains(movieFileType);
    }

    @JsonProperty("isVideo")
    public Boolean isVideo() {
        MovieFileTypeEnum movieFileType = getMovieFileType();

        return MovieFileTypeEnum.getVideoTypes().contains(movieFileType);
    }

    @JsonProperty("isNfo")
    public Boolean isNfo() {
        MovieFileTypeEnum movieFileType = getMovieFileType();
        return movieFileType == MovieFileTypeEnum.NFO;
    }

    @JsonProperty("isSubtitle")
    public Boolean isSubtitle() {
        MovieFileTypeEnum movieFileType = getMovieFileType();
        return movieFileType == MovieFileTypeEnum.SUBTITLE;
    }

    @JsonIgnore
    public MovieFileTypeEnum getMovieFileType() {
        return MovieFileTypeEnum.parse(type);
    }

    private String fileName;

    private String md5;
    /**
     * 来源
     *
     * @see MovieFileSourceEnum#getType()
     */
    private Integer source;

    @JsonIgnore
    public MovieFileSourceEnum getSourceTypeEnum() {
        return MovieFileSourceEnum.parse(source);
    }


    /**
     * 是否下载完成
     */
    private Integer downloaded;
    /**
     * 是否已备份
     */
    private Boolean isBackup;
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
     * 优先级
     */
    private Integer sort;

    private Long runtime;

    private Long fileSize;
    /**
     * 地址
     */
    private String url;

    /**
     * 文件地址
     */
    private String filePath;
//
//    /**
//     * 上一次上传位置
//     */
//    private String lastUploadPath;
//
//    /**
//     * 百度上传id
//     */
//    private String bdUploadId;

    private Integer tvId;

    private Integer tvSeasonId;

    private Integer tvEpisodeId;

    public static MovieFileShowVO from(MovieFile movieFile) {
        MovieFileShowVO movieFileShowVO = BeanUtils.copy(movieFile, MovieFileShowVO.class);
        movieFileShowVO.setUrl(MovieFileUrlUtils.getResourceUrl(movieFile.getUuid(), 2));
        return movieFileShowVO;
    }


}
