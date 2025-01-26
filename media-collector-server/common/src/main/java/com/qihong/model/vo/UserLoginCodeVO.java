package com.qihong.model.vo;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserLoginCodeVO {
    @NotEmpty
    private String token;
    @NotEmpty
    private String username;
    @NotEmpty
    private String code;
}
