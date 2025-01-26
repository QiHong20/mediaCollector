package com.qihong.model.vo.search.tmdb;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class TmdbMovieKeywordsVo {
    private Integer id;
    private List<Keyword> keywords = new ArrayList<>();

    @Data
    @NoArgsConstructor
    public static class Keyword {
        private Integer id;
        private String name;
    }
}
