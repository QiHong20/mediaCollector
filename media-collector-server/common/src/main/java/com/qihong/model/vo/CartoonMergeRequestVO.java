package com.qihong.model.vo;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class CartoonMergeRequestVO {
    /**
     * 合并的漫画
     */
    @NotEmpty
    private List<Integer> cartoonList;


}
