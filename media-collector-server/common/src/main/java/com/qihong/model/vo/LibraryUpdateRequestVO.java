package com.qihong.model.vo;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class LibraryUpdateRequestVO {
    @NotNull
    private Integer id;

    private String name;

    @NotEmpty
    private List<String> filePathList;

    /**
     * 下载位置
     */
    private String downloadFilePath;

    /**
     * 上传文件夹
     */
    private String uploadFilePath;
    /**
     * 缓存文件夹
     */
    private String cacheFilePath;
    /**
     * 封面比例，默认为150
     */
    private Integer posterRate;

    /**
     * 合集显示模式 1 资料库中隐藏合集 2 资料库中显示合集,但不显示合集中的项 3 资料库中合集和项都显示
     */
    private Integer collectionMode;


}
