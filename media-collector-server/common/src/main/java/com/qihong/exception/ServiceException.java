package com.qihong.exception;

import lombok.Data;

@Data
public class ServiceException extends RuntimeException {
    private int errorCode = 500;

    private ErrorCodeEnum codeType;

    public ServiceException() {
    }

    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }

    public ServiceException(ErrorCodeEnum errorCodeEnum) {
        super(errorCodeEnum.getMessage());
        this.errorCode = errorCodeEnum.getCode();
        this.codeType = errorCodeEnum;
    }

    public ServiceException(int code, String msg) {
        super(msg);
        this.errorCode = code;
    }


    public ServiceException(Throwable cause) {
        super(cause);
    }

    public ServiceException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
