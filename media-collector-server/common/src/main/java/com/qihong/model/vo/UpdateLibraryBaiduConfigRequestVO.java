package com.qihong.model.vo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateLibraryBaiduConfigRequestVO {

    @NotNull
    private Integer id;
    /**
     * 是否上传百度云
     */
    @NotNull
    private Integer needUploadBd;

    /**
     * 上传是否需要加密
     */
    @NotNull
    private Integer uploadEncrypt;
}
