package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.MoviePreviewRoleEnum;
import com.qihong.model.enums.MoviePreviewSourceEnum;
import com.qihong.model.enums.MoviePreviewTypeEnum;
import com.qihong.utils.UuidUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;

/**
 * 电影预览文件
 */
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@Slf4j
public class MoviePreview {
    @TableId(type = IdType.AUTO)
    private Integer id;



    /**
     * 电影id
     */
    private Integer movieId;

    /**
     * 电影文件id
     */
    private Integer movieFileId;

    private Integer userId;


    /**
     * 角色  part：部分预览 preview：整体预览（片中取十份）
     *
     * @see MoviePreviewRoleEnum#getType()
     */
    private Integer role;

    @JsonIgnore
    public MoviePreviewRoleEnum getRoleType() {
        return MoviePreviewRoleEnum.parse(this.getRole());
    }

    /**
     * 预览uuid
     */
    private String uuid = UuidUtils.getStringUuid();
    /**
     * 预览uuid
     */
    private String gifUuid = UuidUtils.getStringUuid();
    /**
     * 开始时间
     */
    private Double startTime;

    /**
     * 持续时间
     */
    private Double duration;

    private Integer width;

    private Integer height;
    /**
     * 来源
     *
     * @see MoviePreviewSourceEnum#getType()
     */
    private Integer source;

    public MoviePreviewSourceEnum getSourceEnum() {
        return MoviePreviewSourceEnum.parse(this.getSource());
    }


    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(exist = false)
    private MoviePreviewTypeEnum moviePreviewType;

    @TableField(exist = false)
    private Integer tvEpisodeId;
    @TableField(exist = false)
    private Integer isFavorite;


}
