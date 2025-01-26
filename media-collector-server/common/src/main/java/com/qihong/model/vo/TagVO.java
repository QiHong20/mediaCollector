package com.qihong.model.vo;

import com.qihong.model.entity.Tag;
import lombok.Data;

import java.util.List;

/**
 * @TableName tag
 */
@Data
public class TagVO extends Tag {
    private Integer libraryId;

    private Integer limit;

    private List<Integer> libraryIdList;
}
