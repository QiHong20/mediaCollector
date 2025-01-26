package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.MovieScraperTypeEnum;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

@Data
@NoArgsConstructor
public class MatchFileBase64RequestVO {
    private String url;

    /**
     * 影片类型
     *
     * @see MovieScraperTypeEnum#getType()
     */
    @NotNull
    private Integer scraperType;

    @JsonIgnore
    public MovieScraperTypeEnum getType() {
        return MovieScraperTypeEnum.parse(scraperType);
    }

}
