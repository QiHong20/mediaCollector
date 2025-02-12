package com.qihong.model.vo;

import com.qihong.model.entity.Genre;
import lombok.Data;

import java.util.List;

/**
 * @TableName genre
 */
@Data
public class GenreVO extends Genre {
    private Integer libraryId;

    private String keyword;

    private String exactGenre;
    private List<Integer> libraryIdList;
}
