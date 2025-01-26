package com.qihong.model.vo;

import com.qihong.model.enums.ResolutionEnum;
import lombok.Data;

@Data
public class ResolutionItemVO implements SelectItem<Long> {
    private String name;
    private Long resolution;

    @Override
    public String getItemLabel() {
        return name;
    }

    @Override
    public Long getItemId() {
        return resolution;
    }

    public static ResolutionItemVO from(ResolutionEnum resolutionEnum) {

        ResolutionItemVO resolutionItemVO = new ResolutionItemVO();
        resolutionItemVO.setResolution(resolutionEnum.getResolution());
        resolutionItemVO.setName(resolutionEnum.getName());
        return resolutionItemVO;
    }
}
