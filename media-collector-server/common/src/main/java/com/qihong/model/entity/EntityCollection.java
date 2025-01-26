package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.qihong.model.vo.SelectItem;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName movie_collection
 */
@TableName(value = "movie_collection")
@Data
public class EntityCollection implements RetainItem, SelectItem<Integer>, Serializable {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 集合id
     */
    private Integer collectionId;
    /**
     * 库id
     */
    private Integer libraryId;
    /**
     * 影片id
     */
    private Integer entityId;
    /**
     * 1 系统（刮削自动绑定） 2 用户手动绑定 3 智能合集自动收录
     */
    private Integer type;

    /**
     *
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /**
     *
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @TableField(exist = false)
    private String name;


    @Override
    public String getItemLabel() {
        return name;
    }

    @Override
    public Integer getItemId() {
        return collectionId;
    }

    @Override
    public Integer getRetainId() {
        return collectionId;
    }
}
