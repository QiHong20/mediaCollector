package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName cartoon_page_hash
 */
@TableName(value = "cartoon_page_hash")
@Data
public class CartoonPageHash implements Serializable {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 漫画id
     */
    private Integer cartoonId;

    /**
     *
     */
    private Integer cartoonPageId;

    /**
     *
     */
    private Integer libraryId;

    /**
     * 文件摘要md5
     */
    private String md5;


    /**
     * 感知哈希算法-指纹
     */
    private String perceptualHash;

    /**
     * 直方图信息
     */
    private String histogram;

    private Integer analysed;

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
