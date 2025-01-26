package com.qihong.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.qihong.model.enums.LibraryTypeEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class BatchRenameRequestVO {
    @NotNull
    private Integer libraryId;

    /**
     * library类型
     *
     * @see LibraryTypeEnum#getType()
     */
    @NotNull
    private Integer type;

    @JsonIgnore
    public LibraryTypeEnum getTypeEnum() {
        return LibraryTypeEnum.parse(this.getType());
    }


    private List<RenameEntityVO> data;

    @Data
    public static class RenameEntityVO {
        private Integer id;

        private String title;
    }
}
