package com.qihong.model.vo;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class AddDownloadTaskRequestVO {
    @NotEmpty
    private String url;

    private List<String> fileList;
}
