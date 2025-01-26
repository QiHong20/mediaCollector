package com.qihong.model.vo;

import lombok.Data;

@Data
public class StringSelectItem implements SelectItem<String> {
    private String value;

    public StringSelectItem(String value) {
        this.value = value;
    }

    @Override
    public String getItemLabel() {
        return value;
    }

    @Override
    public String getItemId() {
        return value;
    }
}
