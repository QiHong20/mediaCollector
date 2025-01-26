package com.qihong.model.vo;

import com.qihong.model.entity.RetainItem;
import com.qihong.model.entity.TvProducer;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 制作人
 *
 * @TableName tv_producer
 */
@Data
public class TvProducerVO extends TvProducer implements RetainItem, SelectItem<Integer> {

    private List<String> isNull = new ArrayList<>();

    @Override
    public Integer getRetainId() {
        return getProducerId();
    }

    @Override
    public String getItemLabel() {
        return getName();
    }

    @Override
    public Integer getItemId() {
        return getProducerId();
    }
}
