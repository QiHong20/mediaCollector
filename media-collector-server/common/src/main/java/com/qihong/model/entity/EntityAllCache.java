package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.config.CompressHandle;
import com.qihong.model.enums.LibraryTypeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

//@JacksonXmlRootElement(localName = "movie")
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@TableName(autoResultMap = true)
public class EntityAllCache {

    @TableId(type = IdType.AUTO)
//    @JsonIgnore
    private Integer id;

    /**
     * 库id
     */
    private Integer libraryId;

    /**
     * @see LibraryTypeEnum#getType()
     */
    private Integer type;

    /**
     * 实体id
     */
    private Integer entityId;

    /**
     * 数据
     */
    @TableField(typeHandler = CompressHandle.class)
    private String data;

    /**
     * 添加日期
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;


    @JsonIgnore
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;


}
