package com.qihong.model.vo;

import lombok.Data;

import java.io.File;

@Data
public class FileCompareObj {
    private File file;
    private long lastModified;

    public static FileCompareObj from(File file) {

        FileCompareObj fileCompareObj = new FileCompareObj();
        fileCompareObj.setFile(file);
        fileCompareObj.setLastModified(file.lastModified());
        return fileCompareObj;
    }
}
