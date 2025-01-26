package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName view_log
 */
@TableName(value = "view_log")
@Data
public class ViewLog implements Serializable {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 库i
     */
    private Integer libraryId;
    /**
     * 漫画id
     */
    private Integer cartoonId;
    /**
     * 电影id
     */
    private Integer movieId;
    /**
     * 影片文件id
     */
    private Integer movieFileId;
    /**
     * 电视剧id
     */
    private Integer tvId;
    /**
     * 电视剧季id
     */
    private Integer tvSeasonId;
    /**
     * 电视剧集id
     */
    private Integer tvEpisodeId;


    /**
     * 用户id
     */
    private Integer userId;

    /**
     * 观看时间
     */
    private Date startTime;

    /**
     * 结束时间
     */
    private Date endTime;
    /**
     * 平台
     */
    private String platform;
    /**
     * 设备名称
     */
    private String deviceName;

    private String os;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;


    @TableField(exist = false)
    private String username;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
