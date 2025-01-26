package com.qihong.exception;

/**
 * 邮件发送异常
 */
public class SendMailException extends ServiceException {
    public SendMailException(Throwable cause) {
        super(cause);
    }
}
