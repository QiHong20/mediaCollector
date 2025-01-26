package com.qihong.model.vo;

import com.qihong.model.entity.ActorImagesResource;
import com.qihong.utils.BeanUtils;
import lombok.Data;

@Data
public class ActorImagesResponseVO {
    private Integer id;
    private Integer selected;
    private Integer type;

    public static ActorImagesResponseVO from(ActorImagesResource actorImagesResource) {
        return BeanUtils.copy(actorImagesResource, ActorImagesResponseVO.class);
    }
}
