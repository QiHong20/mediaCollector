package com.qihong.model.vo;

import com.qihong.model.enums.CartoonScraperTypeEnum;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class CartoonSearchVO {
    /**
     * 漫画名称
     */
    private String title;
    /**
     * 搜索id 用户确认页面返回
     */
    private String searchId;
    /**
     * 图片地址
     */
    private String coverUrl;
    /**
     * @see CartoonScraperTypeEnum#getType()
     */
    private Integer type;



    private String desc;

    private Integer index = 1;
    private List<String> tagList = new ArrayList<>();

    private List<String> authorList = new ArrayList<>();

    private List<String> previewUrlList = new ArrayList<>();

    /**
     * 章节列表
     */
    private List<CartoonSearchVO> episodeList = new ArrayList<>();
}
