package com.qihong.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class TvLastPlayInfoResponseVO extends LastPlayInfoResponseVO {
    /**
     * 集列表
     */
    private List<TvEpisodeSimpleInfoResponseVO> episodes;
}
