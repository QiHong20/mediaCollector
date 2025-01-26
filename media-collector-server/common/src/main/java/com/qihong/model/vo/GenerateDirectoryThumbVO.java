package com.qihong.model.vo;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GenerateDirectoryThumbVO {
    @NotEmpty
    private String filePath;

    @NotNull
    private Integer libraryId;
}
