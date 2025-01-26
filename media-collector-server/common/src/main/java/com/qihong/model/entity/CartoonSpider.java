package com.qihong.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

/**
 * 漫画爬虫正则
 * <p>
 * 定义几个正则捕获名
 * 搜索列表
 * item
 * 漫画名：title
 * 日期：date
 * 作者：author
 * 漫画主页：cartoonUrl
 * 下一页url：nextUrl
 * 漫画内容
 * 图片地址：imgUrl
 */
@Data
public class CartoonSpider {
    @TableId(type = IdType.AUTO)
    @JsonIgnore
    private Integer id;
    /**
     * 漫画列表网站
     */
    private String cartoonSite;
    private String title;
    /**
     * 漫画item正则 title:漫画名；date:日期；author：作者；cartoonUrl：漫画主页
     */
    private String itemPattern;
    /**
     * 下一页正则
     */
    private String nextPattern;

    /**
     * 漫画图片容器 imgContent:漫画图片容器
     */
    private String imageContentPattern;

    /**
     * 图片下一页正则 nextImagePageUrl
     */
    private String imageNextPattern;

    /**
     * 漫画网站类型（onePage ； multiPage）
     */
    private Integer cartoonSiteType;

    /**
     * 数据保存地址
     */
    private String dataSaveFilePath;

    /**
     * image排除
     */
    private String imageExceptPattern;
}
