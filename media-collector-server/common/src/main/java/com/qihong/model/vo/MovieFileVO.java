package com.qihong.model.vo;

import com.qihong.model.entity.MovieFile;
import lombok.Data;

import java.util.List;

@Data
public class MovieFileVO extends MovieFile {
    private List<Integer> idList;

    private Integer userId;
}
