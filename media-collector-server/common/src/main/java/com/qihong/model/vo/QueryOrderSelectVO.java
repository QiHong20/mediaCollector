package com.qihong.model.vo;

import com.qihong.model.enums.orderType.*;
import lombok.Data;

@Data
public class QueryOrderSelectVO {

    private String itemId;

    private String itemLabel;

    private Boolean asc = true;


    public static QueryOrderSelectVO from(MovieOrderTypeEnum movieOrderTypeEnum) {
        QueryOrderSelectVO movieOrderSelectVO = new QueryOrderSelectVO();
        movieOrderSelectVO.setItemLabel(movieOrderTypeEnum.message);
        movieOrderSelectVO.setItemId(movieOrderTypeEnum.type);
        return movieOrderSelectVO;
    }

    public static QueryOrderSelectVO from(TvOrderTypeEnum tvOrderTypeEnum) {
        QueryOrderSelectVO movieOrderSelectVO = new QueryOrderSelectVO();
        movieOrderSelectVO.setItemLabel(tvOrderTypeEnum.message);
        movieOrderSelectVO.setItemId(tvOrderTypeEnum.type);
        return movieOrderSelectVO;
    }

    public static QueryOrderSelectVO from(CartoonOrderTypeEnum cartoonOrderTypeEnum) {
        QueryOrderSelectVO movieOrderSelectVO = new QueryOrderSelectVO();
        movieOrderSelectVO.setItemLabel(cartoonOrderTypeEnum.message);
        movieOrderSelectVO.setItemId(cartoonOrderTypeEnum.type);
        return movieOrderSelectVO;
    }

    public static QueryOrderSelectVO from(ActorOrderTypeEnum actorOrderTypeEnum) {
        QueryOrderSelectVO movieOrderSelectVO = new QueryOrderSelectVO();
        movieOrderSelectVO.setItemLabel(actorOrderTypeEnum.message);
        movieOrderSelectVO.setItemId(actorOrderTypeEnum.type);
        return movieOrderSelectVO;
    }

    public static QueryOrderSelectVO from(CollectionOrderTypeEnum actorOrderTypeEnum) {
        QueryOrderSelectVO movieOrderSelectVO = new QueryOrderSelectVO();
        movieOrderSelectVO.setItemLabel(actorOrderTypeEnum.message);
        movieOrderSelectVO.setItemId(actorOrderTypeEnum.type);
        return movieOrderSelectVO;
    }
}
