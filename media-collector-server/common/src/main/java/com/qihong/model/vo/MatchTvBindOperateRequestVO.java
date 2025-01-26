package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.TvScraperTypeEnum;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MatchTvBindOperateRequestVO {
    /**
     * 影片id
     */
    @NotNull
    private Integer id;
    /**
     * 匹配的影片
     */
    @NotEmpty
    private String matchId;

    /**
     * 类型
     *
     * @see TvScraperTypeEnum#getType()
     */
    @NotNull
    private Integer scraperType;

    private String attach;

    @JsonIgnore
    public TvScraperTypeEnum getType() {
        return TvScraperTypeEnum.parse(scraperType);
    }
}
