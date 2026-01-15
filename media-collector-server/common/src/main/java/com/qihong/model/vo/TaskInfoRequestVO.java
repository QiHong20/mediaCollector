package com.qihong.model.vo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TaskInfoRequestVO {
    @NotNull
    private Long taskId;

    private Boolean needPeers = false;

    private Boolean needAllPeers = false;
}
