package com.qihong.model.vo;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class CartoonUpdateRequestVO {

    @NotEmpty
    private List<Integer> idList;


    private String title;

    private String desc;

    /**
     * 新的文件夹目录
     */
    private String newParentFilePath;

    private List<String> tagList;

    private List<String> authorList;
    /**
     * 收藏集列表
     */
    private List<String> collectionList;
}
