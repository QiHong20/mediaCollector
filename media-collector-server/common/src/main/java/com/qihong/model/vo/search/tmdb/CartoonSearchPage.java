package com.qihong.model.vo.search.tmdb;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class CartoonSearchPage<T> extends SearchPage<T> {
    private String nextUrl;
}
