package com.qihong.model.vo;

import com.qihong.model.entity.Actor;
import com.qihong.utils.BeanUtils;
import lombok.Data;

@Data
public class ActorSearchListResponseVO implements SelectItem<Integer> {
    private String name;

    private String originalName;

    private Integer id;

    public static ActorSearchListResponseVO from(Actor actor) {
        ActorSearchListResponseVO copy = BeanUtils.copy(actor, ActorSearchListResponseVO.class);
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
