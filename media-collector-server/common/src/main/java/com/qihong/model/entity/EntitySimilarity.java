package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName entity_similarity
 */
@TableName(value = "entity_similarity")
@Data
public class EntitySimilarity implements Serializable {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     *
     */
    private Integer libraryId;

    /**
     * @see Library#getType()
     */
    private Integer type;

    /**
     * 比较对象a
     */
    private Integer compareA;

    /**
     * 比较对象B
     */
    private Integer compareB;

    /**
     * 相似度类型 1 标签 类型相似度 2 名称相似度
     */
    private Integer similarityType;

    /**
     * 相似度
     */
    private Double similarity;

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
}
