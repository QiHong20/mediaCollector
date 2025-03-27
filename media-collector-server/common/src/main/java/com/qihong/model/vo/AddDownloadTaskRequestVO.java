package com.qihong.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class AddDownloadTaskRequestVO {
    private String url;

    private List<String> fileList;
}
