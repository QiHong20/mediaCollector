package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserEntityViewingRequestVO {

    @NotNull
    private Integer libraryId;
    @NotNull
    private Integer entityId;
    @NotNull
    private String viewPoint;

    @JsonIgnore
    private Integer userId;
}
