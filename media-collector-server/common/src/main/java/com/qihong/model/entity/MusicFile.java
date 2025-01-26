package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.qihong.exception.ServiceException;
import com.qihong.model.enums.MusicFileSourceEnum;
import com.qihong.model.enums.MusicFileTypeEnum;
import com.qihong.utils.FileUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.Serializable;
import java.util.Date;

/**
 * 音乐文件
 *
 * @TableName music_file
 */
@TableName(value = "music_file")
@Data
@Slf4j
public class MusicFile implements Serializable {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     *
     */
    private String uuid;

    /**
     * 艺术家id
     */
    private Integer artistId;


    /**
     * 库
     */
    private Integer libraryId;

    /**
     * 音乐id
     */
    private Integer musicId;

    /**
     *
     */
    private Integer source;

    /**
     * 下载地址
     */
    private String url;

    /**
     *
     */
    private Integer downloaded;

    /**
     * 类型
     */
    private Integer type;

    /**
     * 父文件位置
     */
    private String parentFilePath;

    /**
     * 文件位置
     */
    private String filePath;

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 源文件位置
     */
    private String oldFilePath;

    /**
     * 高度
     */
    private Integer height;

    /**
     * 宽度
     */
    private Integer width;

    /**
     * 优先级
     */
    private Integer sort;

    /**
     *
     */
    private Integer isNew;

    /**
     * 文件唯一码
     */
    private String md5;

    /**
     * 编码
     */
    private String encode;

    /**
     * 播放时长
     */
    private Long runtime;

    /**
     * 是否是新文件
     */
    private Long fileSize;

//    /**
//     * 是否需要上传百度云
//     */
//    private Integer needUploadBd;

//    /**
//     * 上一次上传的位置
//     */
//    private String lastUploadPath;

    /**
     * 原始文件位置
     */
    private String originFilePath;

    /**
     * 原始文件名
     */
    private String originFileName;

//    /**
//     * 百度云上传id
//     */
//    private String bdUploadId;

//    /**
//     * 百度云文件唯一id
//     */
//    private Long bdFsId;

    /**
     *
     */
    private Date createTime;

    /**
     *
     */
    private Date updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    public static MusicFile from(File file) {
        MusicFile musicFile = new MusicFile();
        try {
            fillType(file, musicFile);
        } catch (Exception e) {
            log.error("error is ", e);
            throw new ServiceException(e);
        }
        musicFile.setFilePath(file.getAbsolutePath());
        musicFile.setParentFilePath(file.getParentFile().getAbsolutePath());
        musicFile.setFileName(file.getName());
        musicFile.setSource(MusicFileSourceEnum.LOCAL.getType());
        musicFile.setOriginFileName(file.getName());
        musicFile.setOriginFilePath(file.getAbsolutePath());
        musicFile.setFileSize(file.length());
        musicFile.setMd5(FileUtils.md5FromFile(musicFile.getFilePath()));
        return musicFile;
    }

    private static void fillType(File file, MusicFile musicFile) {
        if (file.isDirectory()) {
            throw new RuntimeException("文件夹无法收录");
        }
        if (FileUtils.isMusic(file)) {
            musicFile.setType(MusicFileTypeEnum.MUSIC.getType());
        } else if (FileUtils.isNfo(file)) {
            musicFile.setType(MusicFileTypeEnum.NFO.getType());
        } else if (FileUtils.isPoster(file)) {
            musicFile.setType(MusicFileTypeEnum.POSTER.getType());
        } else if (FileUtils.isFanart(file)) {
            musicFile.setType(MusicFileTypeEnum.FANART.getType());
        } else if (FileUtils.isBanner(file)) {
            musicFile.setType(MusicFileTypeEnum.BANNER.getType());
        } else if (FileUtils.isKeyart(file)) {
            musicFile.setType(MusicFileTypeEnum.KEYART.getType());
        } else if (FileUtils.isThumb(file)) {
            musicFile.setType(MusicFileTypeEnum.THUMB.getType());
        } else if (FileUtils.isDisc(file)) {
            musicFile.setType(MusicFileTypeEnum.DISC.getType());
        } else if (FileUtils.isClearLogo(file)) {
            musicFile.setType(MusicFileTypeEnum.CLEAR_LOGO.getType());
        } else if (FileUtils.isLogo(file)) {
            musicFile.setType(MusicFileTypeEnum.LOGO.getType());
        } else if (FileUtils.isSubtitle(file)) {
            musicFile.setType(MusicFileTypeEnum.SUBTITLE.getType());
        } else if (FileUtils.isImage(file)) {
            musicFile.setType(MusicFileTypeEnum.MOVIE_IMAGE.getType());
        } else if (FileUtils.isVideo(file)) {
            musicFile.setType(MusicFileTypeEnum.VIDEO.getType());
        } else if (FileUtils.isLyrics(file)) {
            musicFile.setType(MusicFileTypeEnum.VIDEO.getType());
        } else {
            musicFile.setType(MusicFileTypeEnum.UNKNOWN.getType());
        }
    }
}
