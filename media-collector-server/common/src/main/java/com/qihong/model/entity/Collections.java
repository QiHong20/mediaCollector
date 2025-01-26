package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.CollectionTypeEnum;
import com.qihong.model.vo.SelectItem;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName collection
 */
@TableName(value = "collections")
@Data
public class Collections implements Serializable, SelectItem<Integer> {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 类型
     */
    private String name;
    /**
     * 总览
     */
    @TableField("`desc`")
    private String desc;

    /**
     * 库id
     */
    private Integer libraryId;


    /**
     * 略缩图uuid
     */
    private String thumbResourceUuid;
    /**
     * 背景uuid
     */
    private String backgroundResourceUuid;

    /**
     * 1 系统 2 用户自定义 3 文件夹
     */
    private Integer type;

    @JsonIgnore
    public CollectionTypeEnum getTypeEnum() {
        return CollectionTypeEnum.parse(type);
    }

    /**
     * 影片数量
     */
    private Long movieAmount;
    /**
     * 海报版本
     */
    private Integer posterVersion;
    /**
     * 背景版本
     */
    private Integer backgroundVersion;
    /**
     * 是否自动收集
     */
    private Integer isAutoCollect;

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
    private Date lastViewTime;

    @TableField(exist = false)
    private Integer viewCount;

    @TableField(exist = false)
    private Integer viewed;


    @TableField(exist = false)
    private String lastViewPoint;

    @TableField(exist = false)
    private Double viewedPercent;

    @TableField(exist = false)
    private Double userRate;

    /**
     * 额外的参数
     */
    @TableField(exist = false)
    private Object extendProperty;
    @TableField(exist = false)
    private String extendPropertyType;

    public static Collections from(String name,Integer libraryId) {
        Collections collections = new Collections();
        collections.setName(name);
        collections.setLibraryId(libraryId);
        return collections;

    }

    @Override
    public String getItemLabel() {
        return name;
    }

    @Override
    public Integer getItemId() {
        return id;
    }
}
