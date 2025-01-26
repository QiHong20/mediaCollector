package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.MovieScraperTypeEnum;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MatchMovieBindOperateRequestVO {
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
     * @see MovieScraperTypeEnum#getType()
     */
    @NotNull
    private Integer scraperType;

    private String attach;

    @JsonIgnore
    public MovieScraperTypeEnum getType() {
        return MovieScraperTypeEnum.parse(scraperType);
    }
}
