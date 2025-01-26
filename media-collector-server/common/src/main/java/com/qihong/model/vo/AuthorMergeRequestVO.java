package com.qihong.model.vo;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class AuthorMergeRequestVO {

    /**
     * 父author
     */
    @NotEmpty
    private String masterAuthor;

    /**
     * 子author
     */
    @NotEmpty
    private List<String> authorList;

}
