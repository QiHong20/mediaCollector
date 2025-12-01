package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.exception.ServiceException;
import com.qihong.model.enums.CartoonPageSourceEnum;
import com.qihong.model.enums.MovieFileSourceEnum;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.utils.FileUtils;
import com.qihong.model.vo.FileEntityType;
import com.qihong.model.vo.CartoonPageDownloadItem;

import com.qihong.utils.JsonUtils;
import com.qihong.utils.PdfUtils;
import com.qihong.utils.UuidUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.util.Date;
import java.util.List;

/**
 * 电影相关的文件 包括电影文件，字幕，海报等
 */
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@Slf4j
public class MovieFile  implements FileEntityType {
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * uuid
     */
    private String uuid = UuidUtils.getStringUuid();
    /**
     * 电影id
     */
    private Integer movieId;

    private Integer tvId;

    private Integer tvSeasonId;

    private Integer tvEpisodeId;

    private Integer cartoonId;

    private String cartoonPdfPos;

    private Integer isCover;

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

    @JsonProperty("typeName")
    public String getTypeName() {
        return MovieFileTypeEnum.parse(type).getMessage();
    }

    @JsonProperty("isImage")
    public Boolean isImage() {
        MovieFileTypeEnum movieFileType = getMovieFileTypeEnum();

        return MovieFileTypeEnum.getImageTypes().contains(movieFileType);
    }

    @JsonProperty("isVideo")
    public Boolean isVideo() {
        MovieFileTypeEnum movieFileType = getMovieFileTypeEnum();
        return movieFileType == MovieFileTypeEnum.VIDEO || movieFileType == MovieFileTypeEnum.VIDEO_INTERVIEW;
    }

    @JsonIgnore
    public MovieFileTypeEnum getMovieFileTypeEnum() {
        return MovieFileTypeEnum.parse(type);
    }

    /**
     * 文件地址
     */
    private String filePath;
    /**
     * 是否新文件
     */
    private Integer isNew;

    /**
     * 原文件位置
     */
    private String oldFilePath;

    private String originFileName;

    private String originFilePath;

    private String parentFilePath;

    private String fileName;

    private String md5;
    /**
     * 来源
     *
     * @see MovieFileSourceEnum#getType()
     */
    private Integer source;

//    /**
//     * 百度云预览图压缩包位置
//     */
//    private String baiduyunPreviewSetPath;
//
//    /**
//     * 百度云预览图压缩包文件id
//     */
//    private Long baiduyunPreviewFsId;
//
//    /**
//     * 百度云预览视频压缩包位置
//     */
//    private String baiduyunPreviewVideoSetPath;
//
//    /**
//     * 百度云预览视频压缩包文件id
//     */
//    private Long baiduyunPreviewVideoFsId;

    @JsonIgnore
    public MovieFileSourceEnum getSourceTypeEnum() {
        return MovieFileSourceEnum.parse(source);
    }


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
     * 分辨率
     */
    private Long resolution;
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
     * 下载地址
     */
    private String url;
//    /**
//     * 是否需要上传百度
//     */
//    private Integer needUploadBd;
//    /**
//     * 上一次上传位置
//     */
//    private String lastUploadPath;

//    /**
//     * 百度上传id
//     */
//    private String bdUploadId;
//
//    /**
//     * 百度云文件唯一id
//     */
//    private Long bdFsId;

    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    @TableField(exist = false)
    private VideoInfo videoInfo;
    @TableField(exist = false)
    private List<AudioInfo> audioInfoList;
    @TableField(exist = false)
    private List<SubtitleInfo> subtitleInfoList;

    @TableField(exist = false)
    private Double similarity;

    /**
     * 中间 文件地址
     */
    @TableField(exist = false)
    private String tempFilePath;

    /**
     * 需要删除
     */
    @TableField(exist = false)
    private Boolean needDelete = false;

    @TableField(exist = false)
    private Movie movie;

    @TableField(exist = false)
    private Tv tv;
    @TableField(exist = false)
    private Cartoon cartoon;

    @TableField(exist = false)
    private TvEpisode tvEpisode;

    @TableField(exist = false)
    private TvSeason tvSeason;

    @JsonIgnore
    public PdfUtils.PdfDataVO.PdfImageInfoVO getPdfPosVO() {
        return JsonUtils.parse(this.getCartoonPdfPos(), PdfUtils.PdfDataVO.PdfImageInfoVO.class);
    }


    public static MovieFile from(File file) {
        MovieFile movieFile = new MovieFile();
        try {
            fillType(file, movieFile);
        } catch (Exception e) {
            log.error("error is ", e);
            throw new ServiceException(e);
        }
        movieFile.setFilePath(file.getAbsolutePath());
        movieFile.setParentFilePath(file.getParentFile().getAbsolutePath());
        movieFile.setFileName(file.getName());
        movieFile.setSource(MovieFileSourceEnum.LOCAL.getType());
        movieFile.setOriginFileName(file.getName());
        movieFile.setOriginFilePath(file.getAbsolutePath());
        movieFile.setFileSize(file.length());
        movieFile.setMd5(FileUtils.quickGenerateUuid(movieFile.getFilePath()));
        return movieFile;
    }

    public static MovieFile from(String fileName, byte[] data) {
        MovieFile movieFile = new MovieFile();
        try {
            fillType(new File(fileName), movieFile);
        } catch (Exception e) {
            log.error("error is ", e);
            throw new ServiceException(e);
        }
        movieFile.setFileName(fileName);
        movieFile.setSource(MovieFileSourceEnum.UPLOAD.getType());
        movieFile.setOriginFileName(fileName);
        movieFile.setFileSize((long) data.length);
        return movieFile;
    }

    private static void fillType(File file, MovieFile movieFile) {
        if (file.isDirectory()) {
            throw new RuntimeException("文件夹无法收录");
        }

        if (FileUtils.isNfo(file)) {
            movieFile.setType(MovieFileTypeEnum.NFO.getType());
        } else if (FileUtils.isPoster(file)) {
            movieFile.setType(MovieFileTypeEnum.POSTER.getType());
        } else if (FileUtils.isFanart(file)) {
            movieFile.setType(MovieFileTypeEnum.FANART.getType());
        } else if (FileUtils.isBanner(file)) {
            movieFile.setType(MovieFileTypeEnum.BANNER.getType());
        } else if (FileUtils.isKeyart(file)) {
            movieFile.setType(MovieFileTypeEnum.KEYART.getType());
        } else if (FileUtils.isThumb(file)) {
            movieFile.setType(MovieFileTypeEnum.THUMB.getType());
        } else if (FileUtils.isDisc(file)) {
            movieFile.setType(MovieFileTypeEnum.DISC.getType());
        } else if (FileUtils.isClearLogo(file)) {
            movieFile.setType(MovieFileTypeEnum.CLEAR_LOGO.getType());
        } else if (FileUtils.isLogo(file)) {
            movieFile.setType(MovieFileTypeEnum.LOGO.getType());
        } else if (FileUtils.isSubtitle(file)) {
            movieFile.setType(MovieFileTypeEnum.SUBTITLE.getType());
        } else if (FileUtils.isImage(file)) {
            movieFile.setType(MovieFileTypeEnum.IMAGE.getType());
        } else if (FileUtils.isVideo(file)) {
            movieFile.setType(MovieFileTypeEnum.VIDEO.getType());
        } else {
            movieFile.setType(MovieFileTypeEnum.UNKNOWN.getType());
        }
    }


    @JsonIgnore
    public String getThirdFileName(int index) {
        if (movie != null || (tvSeason == null && tv != null)) {
            switch (getMovieFileTypeEnum()) {
                case VIDEO -> {
                    if (index <= 0) {
                        return movie.getTitle() + FileUtils.getSuffixName(fileName);
                    } else {
                        return movie.getTitle() + "-" + index + FileUtils.getSuffixName(fileName);
                    }
                }
                case VIDEO_OTHER -> {
                    if (index <= 0) {
                        return movie.getTitle() +"-other" + FileUtils.getSuffixName(fileName);
                    } else {
                        return movie.getTitle() + "-other-" + index + FileUtils.getSuffixName(fileName);
                    }
                }
                case VIDEO_INTERVIEW -> {
                    if (index <= 0) {
                        return movie.getTitle() +"-interview"+ FileUtils.getSuffixName(fileName);
                    } else {
                        return movie.getTitle() + "-interview-" + index + FileUtils.getSuffixName(fileName);
                    }
                }
                case POSTER -> {
                    if (index <= 0) {
                        return "poster.webp";
                    } else {
                        return "poster%s.webp".formatted(index);
                    }
                }
                case BACKGROUND -> {
                    if (index <= 0) {
                        return "background.webp";

                    } else {
                        return "background%s.webp".formatted(index);
                    }
                }
                case JACKET_IMG -> {
                    if (index <= 0) {
                        return "jacketImg.webp";

                    } else {
                        return "jacketImg%s.webp".formatted(index);
                    }
                }
                case SUBTITLE -> {
                    //TODO 优化
                    return this.getFileName();
                }
            }
        } else if ((tvSeason != null && tv != null && tvEpisode == null)) {
            switch (getMovieFileTypeEnum()) {
                case POSTER -> {
                    if (index <= 0) {
                        return "season%02d-poster.webp".formatted(tvSeason.getNumber());
                    } else {
                        return "season%02d-poster%s.webp".formatted(tvSeason.getNumber(), index);
                    }
                }
                case BACKGROUND -> {
                    if (index <= 0) {
                        return "season%02d-background.webp".formatted(tvSeason.getNumber());
                    } else {
                        return "season%02d-background%s.webp".formatted(tvSeason.getNumber(), index);
                    }
                }
                case JACKET_IMG -> {
                    if (index <= 0) {
                        return "season%02d-jacketImg.webp".formatted(tvSeason.getNumber());
                    } else {
                        return "season%02d-jacketImg%s.webp".formatted(tvSeason.getNumber(), index);
                    }
                }


            }
        } else if ((tvSeason != null && tv != null && tvEpisode != null)) {
            String tvMovieFileHead = FileUtils.getTvMovieFileHead(tv, tvSeason, tvEpisode);
            switch (getMovieFileTypeEnum()) {
                case POSTER -> {

                    if (index <= 0) {
                        return "%s-poster.webp".formatted(tvMovieFileHead);
                    } else {
                        return "%s-poster%s.webp".formatted(tvMovieFileHead, index);
                    }
                }
                case BACKGROUND -> {

                    if (index <= 0) {
                        return "%s-background.webp".formatted(tvMovieFileHead);
                    } else {
                        return "%s-background%s.webp".formatted(tvMovieFileHead, index);
                    }
                }
                case JACKET_IMG -> {

                    if (index <= 0) {
                        return "%s-jacketImg.webp".formatted(tvMovieFileHead);
                    } else {
                        return "%s-jacketImg%s.webp".formatted(tvMovieFileHead, index);
                    }
                }
                case VIDEO -> {
                    if (index <= 0) {
                        return tvMovieFileHead + FileUtils.getSuffixName(fileName);
                    } else {
                        return tvMovieFileHead + "-" + index + FileUtils.getSuffixName(fileName);
                    }
                }
                case SUBTITLE -> {
                    if (index <= 0) {
                        return "%s%s".formatted(tvMovieFileHead, FileUtils.getSuffixName(fileName));
                    } else {
                        return "%s-%s%s".formatted(tvMovieFileHead, index, FileUtils.getSuffixName(fileName));

                    }
                }


            }
        }

        return this.getFileName();
    }

    public static MovieFile from(CartoonPageDownloadItem cartoonPageDownloadItem, Cartoon cartoon) {

        MovieFile cartoonPage = new MovieFile();
        cartoonPage.setUrl(cartoonPageDownloadItem.getUrl());
        cartoonPage.setCartoonId(cartoon.getId());
        cartoonPage.setSort(cartoonPageDownloadItem.getSort());
        File directoryFile = new File(cartoon.getFilePath());
        File file = new File(directoryFile, FileUtils.getCanSaveFileName(cartoonPageDownloadItem.getFileName()));
        cartoonPage.setFilePath(file.getAbsolutePath());
        cartoonPage.setFileName(file.getName());
        cartoonPage.setDownloaded(0);
//        cartoonPage.setNeedUploadBd(1);
        cartoonPage.setParentFilePath(directoryFile.getAbsolutePath());
        cartoonPage.setSource(CartoonPageSourceEnum.NETWORK.getType());
        cartoonPage.setLibraryId(cartoon.getLibraryId());
//TODO        cartoonPage.setIsCover(cartoonPageDownloadItem.getIsCover());


        return cartoonPage;

    }
}
