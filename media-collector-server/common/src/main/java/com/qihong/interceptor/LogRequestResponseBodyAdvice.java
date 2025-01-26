package com.qihong.interceptor;

import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.MethodParameter;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdviceAdapter;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.lang.reflect.Type;

/**
 * 统一解密请求数据
 */
@ControllerAdvice
@Slf4j
public class LogRequestResponseBodyAdvice extends RequestBodyAdviceAdapter implements ResponseBodyAdvice {

    @Value("${http.response.print:true}")
    private boolean responsePrint;

    @Override
    public boolean supports(MethodParameter methodParameter, Class aClass) {
        return responsePrint;
    }

    @Override
    public boolean supports(MethodParameter methodParameter, Type type, Class<? extends HttpMessageConverter<?>> aClass) {
        return responsePrint;
    }


    @Override
    public Object afterBodyRead(Object body, HttpInputMessage httpInputMessage, MethodParameter methodParameter, Type type, Class<? extends HttpMessageConverter<?>> aClass) {
        String json = JsonUtils.toJson(body);
        LogInterceptor.setRequest(json);
//        log.info("request is {}", json);
        return body;
    }


    @Override
    public Object beforeBodyWrite(Object body, MethodParameter methodParameter, MediaType mediaType, Class aClass, ServerHttpRequest serverHttpRequest, ServerHttpResponse serverHttpResponse) {
        if (body instanceof byte[] || body instanceof Resource) {
            LogInterceptor.setResponse("二进制流");
        } else {
            try {
                String json = JsonUtils.toJson(body);
                LogInterceptor.setResponse(json);
            } catch (Exception e) {
                LogInterceptor.setResponse(e.getMessage());
            }
        }
//        log.info("response is {}", json);
        return body;

    }

}
