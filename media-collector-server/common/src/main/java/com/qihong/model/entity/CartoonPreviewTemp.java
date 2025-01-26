package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 漫画预览表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@Slf4j
public class CartoonPreviewTemp {
    @TableId(type = IdType.AUTO)
    private Integer id;
    /**
     * 漫画id
     */
    private Integer cartoonId;
    /**
     * page Id
     */
    private Integer cartoonPageId;
    /**
     * 文件地址
     */
    private String filePath;

    private Integer downloaded;

    private String createTime;

    private Long fileSize;
    private Integer sort;
    private Integer width;
    private Integer height;
}
