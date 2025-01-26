package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.entity.Tv;
import com.qihong.model.enums.orderType.TvOrderTypeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

//@JacksonXmlRootElement(localName = "movie")
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public class TvVO extends Tv {

    private String keyword;
    private String actorName;
    private Integer actorId;
    private String genreName;
    private Integer genreId;
    private Integer notId;

    /**
     * 排除的id
     */
    private Integer exclude;

    private List<Integer> tvIdList;
    private List<Integer> genreIdList;
    private List<Integer> notGenreIdList;

    private List<Integer> tagIdList;

    private List<Integer> notTagIdList;
    private List<Integer> actorIdList = new ArrayList<>();
    private List<String> actorList = new ArrayList<>();
    private List<Integer> notActorIdList;

    /**
     * 当前文件夹地址（可能多个，根目录library时）
     */
    private List<String> parentFilePathList;
    /**
     * 排序字段
     */
    private String order;
    /**
     * 是否正序
     */
    private Boolean asc = false;

    private Boolean isSimpleData = false;

    private Integer userId;

    /**
     * 是否是该目录下（间接直接）
     */
    private String childOfPath;

    private Integer limit;

    /**
     * @see TvOrderTypeEnum#type
     */
    private String orderType;


    private Boolean continueMode;

    private Boolean unViewedMode;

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
    public TvOrderTypeEnum getOrderTypeEnum() {

        return TvOrderTypeEnum.parse(this.getOrderType());
    }

}

