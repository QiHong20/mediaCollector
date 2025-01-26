package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TmdbActorImagesVO {
    private Integer id;
    private List<ImageVO> profiles;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ImageVO {

        private Double spect_ratio;
        private Integer height;
        private String iso_639_1;
        private String file_path;
        private Double vote_average;
        private Integer vote_count;
        private Integer width;
    }
}
