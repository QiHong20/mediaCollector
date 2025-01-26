package com.qihong.model.vo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LibrarySortRequestVO {
    @NotNull
    private Integer libraryId;
    private Integer preId;
    private Integer nextId;
}
