package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.MovieScraperTypeEnum;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 *
 * @TableName actor_images_resource
 */
@TableName(value = "actor_images_resource")
@Data
public class ActorImagesResource implements Serializable {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 演员id
     */
    private Integer actorId;

    /**
     * 1 用户上传 2 刮削获取
     */
    private Integer type;

    /**
     * 类型
     * @see MovieScraperTypeEnum#getType()
     */
    private Integer scraperType;
    /**
     * 是否选中
     */
    private Integer selected;

    @JsonIgnore
    public MovieScraperTypeEnum getScraperTypeEnum() {
        return MovieScraperTypeEnum.parse(scraperType);
    }

    /**
     * 唯一标识（下载地址/uuid
     */
    private String uuid;

    /**
     *
     */
    private Long fileSize;

    /**
     * 数据
     */
    private String data;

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
    private static final long serialVersionUID = 1L;
}
