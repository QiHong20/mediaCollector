package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.entity.Actor;
import com.qihong.model.enums.orderType.ActorOrderTypeEnum;
import com.qihong.model.enums.orderType.MovieOrderTypeEnum;
import lombok.Data;

/**
 * @TableName genre
 */
@Data
public class ActorVO extends Actor {
    private Integer libraryId;

    private Integer limit;

    /**
     * @see MovieOrderTypeEnum#type
     */
    private String orderType;

    /**
     * 是否正序
     */
    private Boolean asc;

    private String keyword;
    /**
     * 是导演
     */
    private Boolean isDirector;
    /**
     * 是制作人
     */
    private Boolean isProducer;
    /**
     * 是编剧
     */
    private Boolean isWriter;
    /**
     * 是演员
     */
    private Boolean isCast;

    @JsonIgnore
    private Integer userId;
    /**
     * 是员工
     */
    private Boolean isCrew;

    @JsonIgnore
    public ActorOrderTypeEnum getOrderTypeEnum() {

        return ActorOrderTypeEnum.parse(this.getOrderType());
    }
}
