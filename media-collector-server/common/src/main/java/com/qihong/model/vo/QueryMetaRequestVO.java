package com.qihong.model.vo;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class QueryMetaRequestVO {
    @NotEmpty
    private String type;
    @NotNull
    private Integer libraryId;
}
