package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.model.entity.Collections;
import com.qihong.model.entity.Library;
import com.qihong.utils.BeanUtils;
import lombok.Data;

import java.util.Date;

@Data
public class CollectionListResponseVO implements SelectItem<Integer> {

    private Integer id;
    /**
     * 合集名称
     */
    private String name;

    @JsonProperty("title")
    public String title() {
        return name;
    }

    private Long movieAmount;

    /**
     * 海报版本
     */
    private Integer posterVersion;
    /**
     * 背景版本
     */
    private Integer backgroundVersion;

    /**
     * 是否自动收集
     */
    private Integer isAutoCollect;

    /**
     * 规则
     */
    private CollectionRuleDataVO rule;
    /**
     *
     */
    private Date createTime;

    /**
     * 1 刮削 2 用户自定义 3 文件夹
     */
    private Integer type;

    /**
     * 用户评分
     */
    private Double userRate;
    /**
     * 是否一看
     */
    private Integer viewed;


    /**
     * 上一次观看的点
     */
    private Double lastViewPoint;

    /**
     * 上一次观看时间
     */
    private Date lastViewTime;

    private Integer viewCount;

    private Double viewedPercent;
    /**
     * 库id
     */
    private Integer libraryId;

    /**
     * 库类型
     */
    private Integer libraryType;


    /**
     * 额外的参数
     */
    private Object extendProperty;
    private String extendPropertyType;


    public static CollectionListResponseVO from(Collections collections) {
        CollectionListResponseVO copy = BeanUtils.copy(collections, CollectionListResponseVO.class);
        return copy;
    }

    public static CollectionListResponseVO from(Collections collections, Library library, CollectionRuleDataVO rule) {
        CollectionListResponseVO copy = BeanUtils.copy(collections, CollectionListResponseVO.class);
        copy.setRule(rule);
        copy.setLibraryType(library.getType());
        return copy;
    }


    @Override
    public String getItemLabel() {
        return name;
    }

    @Override
    public Integer getItemId() {
        return id;
    }
}
