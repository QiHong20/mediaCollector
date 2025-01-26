package com.qihong.model.vo;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateCartoonEpisodeNameRequestVO {
    @NotNull
    private Integer id;
    @NotEmpty
    private String episodeName;
}
