package com.qihong.config;

import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.exceptions.SignatureVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.qihong.exception.ServiceException;
import com.qihong.model.vo.Result;
import com.qihong.utils.SpringContextUtils;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;

import java.util.Set;

/**
 * 全局异常处理器
 */
@RestControllerAdvice
@Slf4j
@SuppressWarnings("unchecked")
public class MyExceptionHandler {
    /**
     * 400 - Bad Request
     */
    // @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> handleServiceException(ConstraintViolationException e) {
        log.error("ConstraintViolationException");
        log.error("参数验证失败");
        Set<ConstraintViolation<?>> violations = e.getConstraintViolations();
        ConstraintViolation<?> violation = violations.iterator().next();
        String message = violation.getMessage();
        return Result.error(400, "parameter:" + message);
    }

    /**
     * 400 - Bad Request
     */
    // @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        log.error("参数验证失败");
        BindingResult result = e.getBindingResult();
        FieldError error = result.getFieldError();
        String field = error.getField();
        String code = error.getDefaultMessage();
        String message = String.format("%s:%s", field, code);
        return Result.error(400, message);
    }

    @ExceptionHandler(ServiceException.class)
    public Result<Void> handleServiceException(ServiceException e) {
        return Result.error(e.getErrorCode(), e.getMessage());
    }

//    @ExceptionHandler(ClientAbortException.class)
//    public Result handleClientAbortException(ClientAbortException e) {
//        return Result.error(200, e.getMessage());
//    }

    @ExceptionHandler({SignatureVerificationException.class, TokenExpiredException.class, JWTDecodeException.class})
    @JwtIgnore
    public Result<Void> handle403Exception(Exception e) {
        log.error("error is ", e);
        log.info("error is ", e);
        return Result.error(403, "权限过期，请重新登录");
    }


    /**
     * 其他异常
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> errorHandler(Exception ex, HttpServletResponse response) {
//        Map<String, Object> map = new HashMap<>();
        // 根据不同错误获取错误信息

//        String message = ex.getMessage();
//        map.put("code", 10500);
//        map.put("msg", "unknown error");
        log.error("error is ", ex);
//        // 支持跨域
//        response.setHeader("Access-Control-Allow-Origin", "*");
//        response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS, DELETE");
//        response.setHeader("Access-Control-Max-Age", "3600");
//        response.setHeader("Access-Control-Allow-Headers", "Content-Type, x-requested-with, X-Custom-Header, Authorization");

        return Result.error(10500, ex.getMessage());
    }

    /**
     * 其他异常
     */
    @ExceptionHandler(AsyncRequestNotUsableException.class)
    public void AsyncRequestNotUsableException(Exception ex, HttpServletResponse response) {
        log.error("AsyncRequestNotUsableException:{}", SpringContextUtils.getRequest().getRequestURI());
    }

    /**
     * 其他异常
     */
    @ExceptionHandler(HttpMessageNotWritableException.class)
    public void HttpMessageNotWritableException(Exception ex, HttpServletResponse response) {
        log.error("HttpMessageNotWritableException");
    }

}
