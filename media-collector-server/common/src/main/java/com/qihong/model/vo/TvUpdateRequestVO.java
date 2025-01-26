package com.qihong.model.vo;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class TvUpdateRequestVO {
    @NotEmpty
    private List<Integer> idList;

    private String title;
    /**
     * 原始名称
     */
    private String originalTitle;
    /**
     * 总览
     */
    private String plot;

    /**
     * 标签列表
     */
    private List<String> tagList;
    /**
     * 类别列表
     */
    private List<String> genreList;
    /**
     * 收藏集列表
     */
    private List<String> collectionList;

//    /**
//     * producer列表
//     */
//    private List<String> producerList;

    /**
     * 制作商列表
     */
    private List<String> studioList;
    /**
     * 新的父文件夹地址
     */
    private String newParentFilePath;

}
