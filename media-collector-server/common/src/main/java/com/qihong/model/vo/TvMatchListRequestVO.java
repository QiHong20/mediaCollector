package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.TvScraperTypeEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TvMatchListRequestVO {
    /**
     * 电影名称
     */
    private String title;
    /**
     * 影片类型
     *
     * @see TvScraperTypeEnum#getType()
     */
    @NotNull
    private Integer scraperType;

    private Integer page = 1;

    private String date;

    @JsonIgnore
    public TvScraperTypeEnum getType() {
        return TvScraperTypeEnum.parse(scraperType);
    }
}
