package com.qihong.model.vo;

import com.qihong.model.enums.orderType.MovieOrderTypeEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class MovieListRequestVO extends PageRequestVO {


    /**
     * 库id
     */
    @NotNull
    private Integer libraryId;
    /**
     * 关键词
     */
    private String keyword;

    private String title;
    /**
     * 演员
     */
    private String actorName;

    private Integer actorId;

    private String genreName;

    private Integer genreId;
    /**
     * 排除的id
     */
    private Integer exclude;

    private List<Integer> genreIdList;

    private List<Integer> tagIdList;

    private List<Integer> actorIdList = new ArrayList<>();

    private List<Integer> notActorIdList = new ArrayList<>();

    private List<String> actorList = new ArrayList<>();

    private List<String> notActorList = new ArrayList<>();

    private List<Integer> notGenreIdList;

    private List<Integer> notTagIdList;

    /**
     * 排序字段
     */
    private String order;
    /**
     * 是否正序
     */
    private Boolean asc;

    /**
     * 合集显示模式 1 资料库中隐藏合集 2 资料库中显示合集,但不显示合集中的项 3 资料库中合集和项都显示
     */
    private Integer queryMode;

    /**
     * 是否是该目录下（间接直接）
     */
    private String childOfPath;

    /**
     * @see MovieOrderTypeEnum#type
     */
    private String orderType;

    /**
     * 新的父文件夹地址
     */
    private String newParentFilePath;
    /**
     * 新的父文件夹地址(多级匹配)
     */
    private String newParentFilePathRecursive;

    /**
     * 属性1
     */
    private String queryProperty1;
    /**
     * 属性2
     */
    private String queryProperty2;
    /**
     * 属性2 Value
     */
    private String queryProperty2Value;
    /**
     * 集合id
     */
    private Integer collectionId;


    /**
     * 属性2组合
     */
    private List<PropertyValueVO> queryProperty2List;


}
