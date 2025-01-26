package com.qihong.model.vo;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @TableName baiduyun_log
 */
@TableName(value = "baiduyun_log")
@Data
public class BaiduyunLogVO implements Serializable {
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
     * 操作类型 1 上传 2 移动 3 删除
     */
    private Integer type;

    /**
     * 本地地址
     */
    private String localPath;

    /**
     * 文件大小
     */
    private Long fileSize;

    /**
     * 远程地址
     */
    private String remotePath;
    private String oldRemotePath;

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
    private List<Integer> libraryIdList;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
