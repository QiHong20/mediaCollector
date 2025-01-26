package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.qihong.model.enums.BackupFileTypeEnum;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName baidu_delete_file_task
 */
@TableName(value = "baidu_delete_file_task")
@Data
public class BaiduDeleteFileTask implements Serializable {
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
     * 类型 1 影片文件 2 pdf漫画 3 漫画图片
     */
    private Integer type;

    private String uuid;
    /**
     * @see BackupFileTypeEnum#getType()
     */
    private Integer fileType;

    /**
     * 文件路径
     */
    private String filePath;

    private String baiduyunFilePath;


//    /**
//     * 百度云文件唯一id
//     */
//    private Long baiduyunFsId;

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
