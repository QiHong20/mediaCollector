package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

@Data
public class WrapSelectItem<T> implements SelectItem<T> {

    @JsonIgnore
    private SelectItem<T> selectItem;

    public WrapSelectItem(SelectItem<T> selectItem) {
        this.selectItem = selectItem;
    }

    @Override
    public String getItemLabel() {
        return selectItem.getItemLabel();
    }

    @Override
    public T getItemId() {
        return selectItem.getItemId();
    }
}
