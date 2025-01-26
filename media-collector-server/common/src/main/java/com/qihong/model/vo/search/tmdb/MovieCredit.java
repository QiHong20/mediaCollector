package com.qihong.model.vo.search.tmdb;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public class MovieCredit {
    /**
     * 姓名
     */
    private String name;
    /**
     * 角色
     */
    private String role;

    public MovieCredit(String name, String role) {
        this.name = name;
        this.role = role;
    }


}
