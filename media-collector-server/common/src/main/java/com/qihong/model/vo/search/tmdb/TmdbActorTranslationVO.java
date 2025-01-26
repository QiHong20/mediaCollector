package com.qihong.model.vo.search.tmdb;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class TmdbActorTranslationVO {
    private Integer id;

    private List<TranslateVO> translations;

    private TranslateVO langTranslations;


    @Data
    public static class TranslateVO {
        @JsonProperty("iso_3166_1")
        private String iso31661;
        @JsonProperty("iso_639_1")
        private String iso6391;
        private String name;
        @JsonProperty("english_name")
        private String englishName;
        public DataVO data;

        @Data
        public static class DataVO {
            private String biography;
        }

    }


}
