package com.qihong.model.vo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DirectoryAndEntityRequestVO {
    @NotNull
    private Integer libraryId;
    private String filePath;
}
