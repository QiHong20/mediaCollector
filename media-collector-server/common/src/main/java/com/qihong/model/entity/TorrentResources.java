package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 磁力链资源信息表
 * @TableName torrent_resources
 */
@TableName(value ="torrent_resources")
@Data
public class TorrentResources {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 磁力链的info_hash，40字符SHA1值
     */
    private String infoHash;

    /**
     * 资源名称
     */
    private String name;

    /**
     * 文件列表JSON格式
     */
    private String files;

    /**
     * 总大小(字节)
     */
    private Long totalSize;

    /**
     * 文件数量
     */
    private Integer fileCount;

    /**
     * 资源描述
     */
    private String description;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}
