package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.ResourceSourceTypeEnum;
import com.qihong.model.enums.ResourceTypeEnum;
import com.qihong.utils.FileUtils;
import com.qihong.utils.UuidUtils;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.Serializable;
import java.util.Date;

/**
 * @TableName resource
 */
@TableName(value = "resource")
@Data
public class Resource implements Serializable {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 数据
     */
    private String uuid = UuidUtils.getStringUuid();

    /**
     * 1 数据库存储  2 文件系统存储（临时/标志位）
     * @see ResourceTypeEnum#getType()
     */
    private Integer type;


    /**
     * 来源类型
     *
     * @see ResourceSourceTypeEnum#getType()
     */
    private Integer sourceType;

    /**
     * 添加一个本地资源
     */
    public static Resource newResource(ResourceSourceTypeEnum resourceSourceTypeEnum, String uuid, File file) {
        if (StringUtils.isEmpty(uuid)) {
            throw new RuntimeException("未知的uuid");
        }
        Resource resource = new Resource();
        resource.setUuid(uuid);
        if (file != null) {
            resource.setFilePath(file.toString());
            resource.setSuffix(FileUtils.getSuffixName(file));
            if (file.exists()) {
                resource.setFileSize(file.length());

            }
        }

        resource.setType(ResourceTypeEnum.LOCAL.getType());
        resource.setSourceType(resourceSourceTypeEnum.getType());
        return resource;
    }

    @JsonIgnore
    public ResourceSourceTypeEnum getSourceTypeEnum() {
        return ResourceSourceTypeEnum.parse(this.sourceType);
    }

    /**
     * 数据
     */
    private String data;

    private Long fileSize;
    /**
     * 存储位置
     */
    private String filePath;

    /**
     * 后缀
     */
    private String suffix;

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
