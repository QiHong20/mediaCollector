package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 播放列表
 *
 * @TableName play_list
 */
@TableName(value = "play_list")
@Data
public class PlayList implements Serializable {
    /**
     *
     */
    @TableId
    private Integer id;

    /**
     *
     */
    private String title;

    /**
     * 1 视频
     */
    private Integer type;

    /**
     * 用户id
     */
    private Integer userId;

    /**
     * 影片集合 json格式{entityId,libraryId}
     */
    private String entityList;

    /**
     * 总时长等
     */
    private Long sum;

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