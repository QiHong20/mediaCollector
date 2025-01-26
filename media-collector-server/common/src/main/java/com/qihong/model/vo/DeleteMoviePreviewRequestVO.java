package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeleteMoviePreviewRequestVO {
    @NotNull
    private Integer id;


    @JsonIgnore
    private Integer userId;
}
