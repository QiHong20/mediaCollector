package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.qihong.model.enums.BindTypeEnum;
import com.qihong.model.enums.CartoonScraperTypeEnum;
import com.qihong.model.vo.SelectItem;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public class MovieProducer implements RetainItem, SelectItem<Integer> {
    @JsonIgnore
    @TableId(type = IdType.AUTO)
    private Integer id;
    @JsonIgnore
    private Integer movieId;

    @TableField(exist = false)
    private String name;
    private String role;

    private Integer sort;

    private Integer libraryId;

    private Integer producerId;
    /**
     * @see BindTypeEnum#getType()
     */
    private Integer type;

    /**
     * @see CartoonScraperTypeEnum#getType()
     */
    private Integer sourceType;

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
    @JacksonXmlProperty(localName = "thumb")
    private String thumb;


    @TableField(exist = false)
    private String thumbResourceUuid;


    @TableField(exist = false)
    private String deathday;
    @TableField(exist = false)
    private String birthday;
    @TableField(exist = false)
    private String sex;
    @TableField(exist = false)
    private String plot;
    @TableField(exist = false)
    private String alias;
    @TableField(exist = false)
    private Integer thumbVersion;
    @TableField(exist = false)
    private Integer tmdbId;

    /**
     * 原名
     */
    @TableField(exist = false)
    private String originalName;
    /**
     * 出生地
     */
    @TableField(exist = false)
    private String placeOfBirth;


    @Override
    public Integer getRetainId() {
        return producerId;
    }

    @Override
    public String getItemLabel() {
        return name;
    }

    @Override
    public Integer getItemId() {
        return producerId;
    }
}
