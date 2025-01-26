package com.qihong.model.vo;

import lombok.Data;

import java.io.File;

@Data
public class FileExplorerFileItemVO {

    /**
     * 文件夹位置
     */
    private String filePath;


    public static FileExplorerFileItemVO from(File file) {
        FileExplorerFileItemVO fileExplorerFileItemVO = new FileExplorerFileItemVO();
        fileExplorerFileItemVO.setFilePath(file.getAbsolutePath());
        File parentFile = file.getParentFile();
        return fileExplorerFileItemVO;
    }
}
