package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.model.entity.Library;
import com.qihong.model.enums.LibraryTypeEnum;
import com.qihong.model.vo.enums.SearchItemTypeEnum;
import lombok.Data;

import java.util.List;
import java.util.Objects;

@Data
public class ItemVO {

    /**
     * @see SearchItemTypeEnum#getType()
     */
    private Integer type;
    /**
     * 实体Id
     */
    private Integer id;

    @JsonProperty("libraryType")
    public Integer libraryType() {
        if (Objects.equals(type, SearchItemTypeEnum.TV.getType())) {
            return LibraryTypeEnum.TV.getType();
        }
        if (Objects.equals(type, SearchItemTypeEnum.MOVIE.getType())) {
            return LibraryTypeEnum.MOVIE.getType();
        }
        if (Objects.equals(type, SearchItemTypeEnum.CARTOON.getType())) {
            return LibraryTypeEnum.CARTOON.getType();
        }
        return -1;
    }

    @JsonProperty("itemId")
    public String itemId() {
        return title + ":" + type + ":" + id;
    }

    /**
     * 来源
     */
    private List<SourceVO> sourceList;

    /**
     *  标题
     */
    private String title;

    /**
     * 备注
     */
    private String remark;
    /**
     * 备注2
     */
    private String remark2;

    /**
     * 海报版本
     */
    private Integer posterVersion;


    /**
     * 查询条件值
     */
    private Object queryProperty2Value;
    /**
     * 查询条件名
     */
    private String queryProperty2ValueName;
    /**
     * 查询条件
     */
    private String queryProperty2;

    @Data
    public static class SourceVO {
        /**
         * 库id
         */
        private Integer libraryId;
        /**
         * 库名称
         */
        private String libraryName;

        /**
         * 库类型
         * @see LibraryTypeEnum#getType()
         */
        private Integer type;

        public static SourceVO from(Library library) {
            SourceVO sourceVO = new SourceVO();
            sourceVO.setLibraryId(library.getId());
            sourceVO.setLibraryName(library.getName());
            sourceVO.setType(library.getType());
            return sourceVO;
        }
    }

}
