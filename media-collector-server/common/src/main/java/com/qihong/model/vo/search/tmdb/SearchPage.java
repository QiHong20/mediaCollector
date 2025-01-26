package com.qihong.model.vo.search.tmdb;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class SearchPage<T> {
    private String query;
    private Integer page = 1;
    @JsonProperty("total_results")
    private Long totalResults = 0L;
    @JsonProperty("total_pages")
    private Integer totalPages = 0;
    private List<T> results = new ArrayList<>();

    public void computeTotalPage() {
        //TODO 计算总页数
    }
}
