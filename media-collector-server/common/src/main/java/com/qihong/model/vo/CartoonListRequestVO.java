package com.qihong.model.vo;

import com.qihong.model.enums.orderType.CartoonOrderTypeEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CartoonListRequestVO extends PageRequestVO {


    /**
     * 库id
     */
    @NotNull
    private Integer libraryId;

    private Integer collectionId;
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
    private List<Integer> authorIdList;
    private List<Integer> notGenreIdList;

    private List<Integer> notTagIdList;
    private List<Integer> notAuthorIdList;

    /**
     * 排序字段
     */
    private String order;
    /**
     * 是否正序
     */
    private Boolean asc;


    private String newParentFilePath;

    /**
     * @see CartoonOrderTypeEnum#type
     */
    private String orderType;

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

}
