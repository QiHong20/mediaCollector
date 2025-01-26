package com.qihong.model.vo;

import lombok.Data;

import java.io.File;

@Data
public class FilePathListResponseVO {

    private String title;

    private String filePath;
    /**
     * 略缩图uuid
     */
    private String uuid;

    private Boolean isFilePath = true;

    public static FilePathListResponseVO from(String filePath) {
        FilePathListResponseVO filePathListResponseVO = new FilePathListResponseVO();

        filePathListResponseVO.setTitle(new File(filePath).getName());
        filePathListResponseVO.setFilePath(filePath);

        return filePathListResponseVO;

    }
}
