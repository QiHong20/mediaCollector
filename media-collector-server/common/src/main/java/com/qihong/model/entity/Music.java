package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 音乐
 *
 * @TableName music
 */
@TableName(value = "music")
@Data
public class Music implements Serializable {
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
     * 歌名
     */
    private String title;

    /**
     * 音轨编号
     */
    private String trackNumber;

    /**
     * 发行时间
     */
    private String date;

    /**
     * 流派
     */
    private String genre;

    /**
     * 注释
     */
    private String comment;

    /**
     * 歌词
     */
    private String lyrics;

    /**
     * 艺术家id
     */
    private Integer artistId;

    /**
     * 专辑id
     */
    private Integer albumId;

    /**
     * 音乐文件id
     */
    private Integer musicFileId;

    /**
     * 库
     */
    private Integer libraryId;

    /**
     * 文件唯一码
     */
    private String md5;

    /**
     * 播放时长
     */
    private Long runtime;

    /**
     * 是否是新文件
     */
    private Long fileSize;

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
}
