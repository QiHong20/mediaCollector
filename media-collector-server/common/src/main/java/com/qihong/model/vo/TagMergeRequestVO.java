package com.qihong.model.vo;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class TagMergeRequestVO {

    /**
     * 父tag
     */
    @NotEmpty
    private String masterTag;

    /**
     * 子tag
     */
    @NotEmpty
    private List<String> tagList;

}
