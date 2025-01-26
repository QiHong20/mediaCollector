package com.qihong.model.vo;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class FileExplorerRequestVO {

    @NotEmpty
    private String filePath;
}
