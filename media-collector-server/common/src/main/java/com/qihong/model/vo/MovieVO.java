package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.entity.Movie;
import com.qihong.model.enums.orderType.MovieOrderTypeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

//@JacksonXmlRootElement(localName = "movie")
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public class MovieVO extends Movie {

    private String keyword;
    private String actorName;
    private Integer actorId;
    private String genreName;
    private Integer genreId;
    private Integer collectionId;
    private Integer notId;
    private List<Integer> notIdList;

    /**
     * 排除的id
     */
    private Integer exclude;

    private Boolean isSimpleData=false;

    private List<Integer> movieIdList;
    private List<Integer> genreIdList;
    private List<Integer> notGenreIdList;

    private List<Integer> tagIdList;

    private List<Integer> notTagIdList;
    private List<Integer> actorIdList = new ArrayList<>();
    private List<Integer> notActorIdList;

    private List<String> actorList = new ArrayList<>();
    private List<String> notActorList;

    /**
     * 当前文件夹地址（可能多个，根目录library时）
     */
    private List<String> parentFilePathList;

    /**
     * 新的父文件夹地址 递归匹配
     */
    private String newParentFilePathRecursive;
    /**
     * 排序字段
     */
    private String order;
    /**
     * 是否正序
     */
    private Boolean asc = false;

    private Integer userId;

    /**
     * 是否是该目录下（间接直接）
     */
    private String childOfPath;

//    private Integer limit;

    /**
     * @see MovieOrderTypeEnum#type
     */
    private String orderType;
    /**
     * 继续观看模式
     */
    private Boolean continueMode;

    /**
     * 未看的影片模式
     */
    private Boolean unViewedMode;

    /**
     * 合集显示模式 1 资料库中隐藏合集 2 资料库中显示合集,但不显示合集中的项 3 资料库中合集和项都显示
     */
    private Integer collectionMode;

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
     * 属性2组合
     */
    private List<PropertyValueVO> queryProperty2List;


    @JsonIgnore
    public MovieOrderTypeEnum getOrderTypeEnum() {

        return MovieOrderTypeEnum.parse(this.getOrderType());
    }

}

