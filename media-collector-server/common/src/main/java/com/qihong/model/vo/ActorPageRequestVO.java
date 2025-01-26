package com.qihong.model.vo;

import com.qihong.model.enums.orderType.MovieOrderTypeEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ActorPageRequestVO extends PageRequestVO {
    private String name;
    @NotNull
    private Integer libraryId;

    /**
     * 排序字段
     */
    private String order;

    private String keyword;
    /**
     * 是否正序
     */
    private Boolean asc;

    /**
     * @see MovieOrderTypeEnum#type
     */
    private String orderType;
}
