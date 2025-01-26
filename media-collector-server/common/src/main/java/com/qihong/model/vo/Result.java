package com.qihong.model.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Result<T> {
    private Integer code = 0;
    private String msg;
    private T data;

    public Result(T data) {
        this.data = data;
    }

    public Result(Integer code) {
        this.code = code;
    }

    public Result(Integer code, String message) {
        this.code = code;
        this.msg = message;
    }

    public static <T> Result<T> success() {
        return new Result<>();
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(data);
    }

    public static Result<Void> error(Integer code) {
        return new Result<>(code);
    }

    public static Result<Void> error(Integer code, String message) {
        return new Result<>(code, message);
    }
}
