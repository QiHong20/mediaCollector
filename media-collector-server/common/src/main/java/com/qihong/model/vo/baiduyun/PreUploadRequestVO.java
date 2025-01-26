package com.qihong.model.vo.baiduyun;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class PreUploadRequestVO {
    /**
     * 文件大小
     */
    private Long size;

    private String path;

    /**
     * 是否为目录，0 文件，1 目录
     */
    private Integer isdir = 0;

    @JsonProperty("block_list")
    private String blockList;

    private Integer autoinit = 1;
    /**
     * 文件命名策略。
     * 1 表示当path冲突时，进行重命名
     * 2 表示当path冲突且block_list不同时，进行重命名
     * 3 当云端存在同名文件时，对该文件进行覆盖
     */
    private Integer rtype = 3;

    private String uploadid;
}
