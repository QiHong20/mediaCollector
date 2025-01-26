package com.qihong.model.vo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MovieFileBindRequestVO {

    private Integer movieId;

    private Integer tvEpisodeId;
    /**
     * 文件id
     */
    @NotNull
    private Integer movieFileId;
}
