package com.qihong.model.vo;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class EntityBindCollectionRequestVO {
    @NotEmpty
    private List<Integer> entityIdList;
    @NotNull
    private Integer collectionId;

}
