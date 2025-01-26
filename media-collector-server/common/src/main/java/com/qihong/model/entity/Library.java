package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.LibraryTypeEnum;
import com.qihong.model.vo.LibraryBaiduUploadCondition;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * @TableName library
 */
@TableName(value = "library")
@Data
public class Library implements Serializable {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 库名称
     */
    private String name;

    /**
     * 库类型
     * @see LibraryTypeEnum#getType()
     */
    private Integer type;
    /**
     * 是否需要数据分析
     */
    private Integer dataAnalyse;
    /**
     * 合集显示模式 1 资料库中隐藏合集 2 资料库中显示合集,但不显示合集中的项 3 资料库中合集和项都显示
     */
    private Integer collectionMode;

    @JsonIgnore
    public LibraryTypeEnum getTypeEnum() {
        return LibraryTypeEnum.parse(this.getType());
    }

    /**
     * nsfw 1 是 0 否
     */
    private Integer nsfw;



    /**
     * 库位置
     */
    private String filePath;

    /**
     * 上传文件夹
     */
    private String uploadFilePath;
    /**
     * 缓存文件夹
     */
    private String cacheFilePath;
    /**
     * 是否上传百度云
     */
    private Integer needUploadBd;

    /**
     * 上传是否需要加密
     */
    private Integer uploadEncrypt;
    /**
     * 封面比例，默认为150
     */
    private Integer posterRate;

    @JsonIgnore
    public List<String> getFilePathList() {
        if (StringUtils.isEmpty(filePath)) {
            return new ArrayList<>();
        }

        String[] split = StringUtils.split(this.filePath, ",");

        if (split != null) {
            return Arrays.stream(split).toList();
        }
        return new ArrayList<>();

    }

    /**
     * 下载位置
     */
    private String downloadFilePath;

    /**
     * 默认刮削器
     */
    private Integer defaultScraperType;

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
    private LibraryBaiduUploadCondition libraryBaiduUploadCondition;


    @JsonIgnore
    public File getDestUploadFilePath() {
        if (!StringUtils.isEmpty(this.getUploadFilePath())) {
            return new File(this.getUploadFilePath());
        }
        return new File(new File(this.getFilePathList().get(0)), "upload");
    }

    @TableField(exist = false)
    private Integer sort;
}
