package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.MovieScraperTypeEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class MovieMatchListRequestVO {
    /**
     * 电影名称
     */
    private String title;
    /**
     * 影片类型
     *
     * @see MovieScraperTypeEnum#getType()
     */
    @NotNull
    private Integer scraperType;

    private Integer page = 1;

    @JsonIgnore
    public MovieScraperTypeEnum getType() {
        return MovieScraperTypeEnum.parse(scraperType);
    }
}
