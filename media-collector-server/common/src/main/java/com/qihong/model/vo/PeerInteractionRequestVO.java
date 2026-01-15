package com.qihong.model.vo;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PeerInteractionRequestVO {
    @NotNull
    private Long taskId;

    @NotEmpty
    private String ip;
    @NotNull
    private Integer port;
}
