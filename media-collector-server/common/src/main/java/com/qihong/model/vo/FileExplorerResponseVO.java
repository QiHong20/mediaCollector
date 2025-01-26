package com.qihong.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class FileExplorerResponseVO {

    private String parentFilePath;

    private List<FileExplorerFileItemVO> fileList;
}
