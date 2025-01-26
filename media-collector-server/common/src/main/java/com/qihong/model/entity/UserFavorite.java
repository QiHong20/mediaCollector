package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.MoviePreviewRoleEnum;
import com.qihong.model.enums.UserFavoriteTypeEnum;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName user_favorite
 */
@TableName(value = "user_favorite")
@Data
public class UserFavorite implements Serializable {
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
     * 对象id
     */
    private Integer entityId;

    /**
     * 用户id
     */
    private Integer userId;

    /**
     *  类型
     * @see UserFavoriteTypeEnum#getType()
     */
    private Integer type;


    @JsonIgnore
    public UserFavoriteTypeEnum getTypeEnum() {
        return UserFavoriteTypeEnum.parse(this.type);
    }


    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;


    /**
     * 漫画id
     */
    @TableField(exist = false)
    private Integer cartoonId;
    /**
     * 文件名
     */
    @TableField(exist = false)
    private String fileName;

    /**
     * 排序，从小到大
     */
    @TableField(exist = false)
    private Integer sort;

    /**
     * 宽度
     */
    @TableField(exist = false)
    private Integer width;
    /**
     * 高度
     */
    @TableField(exist = false)
    private Integer height;

    /**
     * 文件全路径
     */
    @TableField(exist = false)
    private String filePath;

    @TableField(exist = false)
    private String uuid;


    @TableField(exist = false)

    private Integer movieFileId;


    /**
     * 角色  part：部分预览 preview：整体预览（片中取十份）
     *
     * @see MoviePreviewRoleEnum#getType()
     */
    @TableField(exist = false)
    private Integer role;

    /**
     * 开始时间
     */
    @TableField(exist = false)
    private Double startTime;


    /**
     * 持续时间
     */
    @TableField(exist = false)
    private Double duration;


    /**
     * 电影id
     */
    @TableField(exist = false)
    private Integer movieId;

    @TableField(exist = false)
    private Integer tvEpisodeId;


}
