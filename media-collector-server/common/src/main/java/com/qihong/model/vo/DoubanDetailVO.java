package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoubanDetailVO {
    private String name;
    private String image;

    private AggregateRatingVO aggregateRating;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AggregateRatingVO {
        private Integer ratingCount;

        private Double bestRating;

        private Double worstRating;

        private Double ratingValue;
    }
}
