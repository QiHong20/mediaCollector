package com.qihong.model.vo.search.tmdb;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class TmdbTvKeywordsVo {
    private Integer id;
    private List<Keyword> results = new ArrayList<>();

    @Data
    @NoArgsConstructor
    public static class Keyword {
        private Integer id;
        private String name;
    }
}
