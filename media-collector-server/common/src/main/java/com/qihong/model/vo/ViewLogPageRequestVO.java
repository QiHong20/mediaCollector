package com.qihong.model.vo;

import lombok.Data;

@Data
public class ViewLogPageRequestVO extends PageRequestVO {

    private Integer movieId;

    private Integer tvId;

    private Integer tvSeasonId;

    private Integer tvEpisodeId;

    private Integer cartoonId;

    private Integer movieFileId;
}
