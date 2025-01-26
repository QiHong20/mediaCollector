package com.qihong.model.vo;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class StringStringSelectItem implements SelectItem<String> {

    private String string;


    @Override
    public String getItemLabel() {
        return string;
    }

    @Override
    public String getItemId() {
        return string;
    }
}
