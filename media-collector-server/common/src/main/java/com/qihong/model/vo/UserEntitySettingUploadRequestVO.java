package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserEntitySettingUploadRequestVO {

    @NotNull
    private Integer libraryId;
    @NotNull
    private Integer entityId;

    @NotNull
    private UserEntityViewConfigVO config;

    @JsonIgnore
    private Integer userId;
}
