package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName library_report
 */
@TableName(value = "library_report")
@Data
public class LibraryReport implements Serializable {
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
     * 报告时间
     */
    private String reportTime;

    /**
     * 库使用大小（数据库统计）
     */
    private Long libraryUsed;

    /**
     * 库使用大小(真实大小)
     */
    private Long libraryRealUsed;

    /**
     * 挂载点大小
     */
    private Integer mountTotal;

    /**
     * 硬盘大小
     */
    private Integer diskTotal;

    /**
     * 硬盘已使用
     */
    private Integer diskUsed;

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
    private String libraryName;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
