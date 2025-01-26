package com.qihong.model.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class MoreAuthorCartoonList {
    private Integer authorId;

    private String authorName;

    private List<CartoonListResponseVO> cartoonList = new ArrayList<>();
}
