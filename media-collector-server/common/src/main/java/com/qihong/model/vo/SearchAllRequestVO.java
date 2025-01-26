package com.qihong.model.vo;

import com.qihong.model.vo.enums.SearchItemTypeEnum;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class SearchAllRequestVO {
    private String keyword;
    /**
     * @see SearchItemTypeEnum#getType()
     */
    private Integer type;

    private Integer libraryId;

}
