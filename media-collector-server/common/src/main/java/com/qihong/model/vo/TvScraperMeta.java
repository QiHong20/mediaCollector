package com.qihong.model.vo;

import com.qihong.model.enums.TvScraperTypeEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TvScraperMeta {
    /**
     * 刮削类别
     */
    private TvScraperTypeEnum tvScraperTypeEnum;
//    /**
//     * 电影名称
//     */
//    private String tvName;
    /**
     * 平台id（TMDB ID ,IMDBID等）
     */
    private String target;

    private Integer tvId;
    /**
     * 附带的
     */
    private Object attach;

    public TvScraperMeta(TvScraperTypeEnum tvScraperTypeEnum, Integer tvId, String target) {
        this(tvScraperTypeEnum, tvId, target, null);
    }

    public TvScraperMeta(TvScraperTypeEnum tvScraperTypeEnum, Integer tvId, String target, Object attach) {
        this.tvScraperTypeEnum = tvScraperTypeEnum;
        this.target = target;
        this.tvId = tvId;
        this.attach = attach;
    }


}
