package com.qihong.model.vo;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ActorUpdateRequestVO {

    @NotNull
    private Integer id;
    @NotEmpty
    private String name;
    private String originalName;
    private String plot;
}
