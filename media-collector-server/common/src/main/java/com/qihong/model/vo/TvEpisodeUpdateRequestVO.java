package com.qihong.model.vo;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class TvEpisodeUpdateRequestVO {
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


}
