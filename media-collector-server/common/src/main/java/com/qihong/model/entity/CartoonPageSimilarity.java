package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName cartoon_page_similarity
 */
@TableName(value = "cartoon_page_similarity")
@Data
public class CartoonPageSimilarity implements Serializable {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;


    /**
     * 比较对象a
     *
     * @see CartoonPageHash#getId()
     */
    private Integer compareA;

    /**
     * 比较对象B
     *
     * @see CartoonPageHash#getId()
     */
    private Integer compareB;

    /**
     * 相似度
     */
    private Double similarity;


    private Double phSimilarity;
    private Double histogramSimilarity;


    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
