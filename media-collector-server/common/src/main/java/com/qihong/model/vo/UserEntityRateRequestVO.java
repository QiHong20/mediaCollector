package com.qihong.model.vo;

import com.qihong.model.enums.UserEntityTypeEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Data;



@Data
public class UserEntityRateRequestVO {

    private Integer libraryId;
    @NotNull
    private Integer entityId;
    /**
     * @see UserEntityTypeEnum#getType()
     */
    private Integer type;

    public UserEntityTypeEnum getTypeEnum() {
        if (type == null) {
            return null;
        }
        return UserEntityTypeEnum.parse(type);
    }
    @NotNull
    private Double rate;
}
