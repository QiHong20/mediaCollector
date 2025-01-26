package com.qihong.interceptor;


import com.qihong.utils.JsonUtils;
import com.qihong.utils.SpringContextUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StopWatch;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.lang.annotation.*;
import java.lang.reflect.Method;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

/**
 * 用于输出每个请求的会话时间
 */
@Slf4j
public class LogInterceptor implements HandlerInterceptor {

    @Value("${http.response.print:true}")
    private boolean responsePrint = false;

    private static final ThreadLocal<RequestContextVO> requestContextThreadLocal = new ThreadLocal<>();

    public static class RequestContextVO {
        @Setter
        @Getter
        private String url;
        @Setter
        @Getter
        private String query;
        private StopWatch stopWatch = new StopWatch();
        @Setter
        @Getter
        private double totalTimeSeconds = 0.0;
        @Setter
        @Getter
        private String request;
        @Setter
        @Getter
        private String response;
        @Setter
        @Getter
        private Map<String, Object> header;

        public void start() {
            stopWatch.start();
        }

        public void stop() {
            stopWatch.stop();
            totalTimeSeconds = (double) stopWatch.getLastTaskTimeMillis() / 1000;
        }

    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Documented
    public @interface NoNeedLog {


    }

    public static void startRequest(HttpServletRequest request) {
        RequestContextVO requestContextVO = new RequestContextVO();
        requestContextThreadLocal.set(requestContextVO);
        requestContextVO.setUrl(request.getRequestURI());
        requestContextVO.setQuery(request.getQueryString());
        requestContextVO.setHeader(getHeaderMap(request));
        requestContextVO.start();
    }

    public static void startWebsocketImgRequest(String url, String query) {
        RequestContextVO requestContextVO = new RequestContextVO();
        requestContextThreadLocal.set(requestContextVO);
        requestContextVO.setUrl(url);
        requestContextVO.start();
    }

    public static String getUrl() {
        if (requestContextThreadLocal.get() != null) {
            return requestContextThreadLocal.get().getUrl();
        }

        HttpServletRequest request = SpringContextUtils.getRequest();
        if (request != null) {
            return request.getRequestURI();
        }

        throw new RuntimeException("未找到上下文");
    }

    public static String getQuery() {
        if (requestContextThreadLocal.get() != null) {
            return requestContextThreadLocal.get().getQuery();
        }

        HttpServletRequest request = SpringContextUtils.getRequest();
        if (request != null) {
            return request.getQueryString();
        }

        throw new RuntimeException("未找到上下文");
    }

    private static Map<String, Object> getHeaderMap(HttpServletRequest request) {
        Map<String, Object> map = new HashMap<>();
        Enumeration<String> headerNames = request.getHeaderNames();

        while (headerNames.hasMoreElements()) {
            String key = headerNames.nextElement();
            map.put(key, request.getHeader(key));
        }
        return map;
    }

    public static RequestContextVO completeRequest() {
        RequestContextVO requestContextVO = requestContextThreadLocal.get();
        requestContextVO.stop();
        requestContextThreadLocal.remove();
        return requestContextVO;
    }

    public static void setRequest(String requestBody) {
        RequestContextVO requestContextVO = requestContextThreadLocal.get();
        if (requestContextVO != null) {
            requestContextVO.setRequest(requestBody);
        }
    }

    public static void setResponse(String response) {
        RequestContextVO requestContextVO = requestContextThreadLocal.get();
        if (requestContextVO != null) {
            requestContextVO.setResponse(response);

        }
    }


    @Override
    public boolean preHandle(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object handler) {
        if (handler instanceof HandlerMethod handlerMethod) {
            Method method = handlerMethod.getMethod();

            if (method.isAnnotationPresent(NoNeedLog.class)) {
                return true;
            }

            log.info("请求地址:{}", httpServletRequest.getRequestURI());
            startRequest(httpServletRequest);
        }
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest httpServletRequest,
                           HttpServletResponse httpServletResponse,
                           Object o, ModelAndView modelAndView) throws Exception {
    }


    @Override
    public void afterCompletion(HttpServletRequest httpServletRequest,
                                HttpServletResponse httpServletResponse,
                                Object handler, Exception e) throws Exception {
        if (handler instanceof HandlerMethod handlerMethod) {
            Method method = handlerMethod.getMethod();

            if (method.isAnnotationPresent(NoNeedLog.class)) {
                return;
            }
            RequestContextVO requestContextVO = completeRequest();
            log.debug("请求：{} 完成，总共花费了{}秒", requestContextVO.getUrl(), requestContextVO.getTotalTimeSeconds());
            if (responsePrint) {
                log.info("header ：{} ", JsonUtils.toJson(requestContextVO.getHeader()));
                log.info("requestBody ：{} ", StringUtils.substring(requestContextVO.getRequest(), 0, 1000) + (StringUtils.length(requestContextVO.getRequest()) > 1000 ? "..." : ""));
                log.info("response ：{} ", StringUtils.substring(requestContextVO.getResponse(), 0, 3000));
            }
        }

    }

}


