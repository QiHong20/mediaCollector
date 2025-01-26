package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.qihong.model.enums.LibraryTypeEnum;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

@Data
@Slf4j
public abstract class EntityListResponseVO {
    private Integer id;

    /**
     * 标题
     */
    private String title;

    /**
     * @see LibraryTypeEnum#getType()
     */
    @JsonProperty("libraryType")
    public abstract Integer getLibraryType();

}
