package com.qihong.model.vo;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class UserLoginVO {
    @NotEmpty
    private String username;
    @NotEmpty
    private String password;
}
