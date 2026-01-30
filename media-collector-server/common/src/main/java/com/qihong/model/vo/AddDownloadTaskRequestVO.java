package com.qihong.model.vo;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class AddDownloadTaskRequestVO {
    /**
     * magnet
     */
    private String magnetUrl;

    /**
     * torrent file base64
     */
    private String torrentData;
    /**
     * 需要下载的文件列表，为空表示下载所有文件
     */
    @NotEmpty
    private List<Integer> fileList;
    /**
     * 库id
     */
    @NotNull
    private Integer libraryId;
    /**
     * 下载路径
     */
//    @NotEmpty
    private String downloadPath;
}
