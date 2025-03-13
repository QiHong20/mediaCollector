package com.qihong.model.vo;

import com.qihong.model.entity.Author;
import lombok.Data;

/**
 * @TableName author
 */
@Data
public class AuthorVO extends Author {
    private Integer libraryId;

    private Integer limit;
    private String exactName;
}
