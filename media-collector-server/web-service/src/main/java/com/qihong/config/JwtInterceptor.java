package com.qihong.config;

import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.qihong.model.entity.User;
import com.qihong.model.vo.UserAuthenticationVO;
import com.qihong.service.IUserService;
import com.qihong.utils.DateUtils;
import com.qihong.utils.JWTUtils;
import com.qihong.utils.JsonUtils;
import com.qihong.utils.SubjectUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.web.servlet.error.BasicErrorController;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class JwtInterceptor implements HandlerInterceptor {


    @Autowired
    private IUserService userService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
//            log.info("Bean is {},handlerMethod is {}", handlerMethod.getBeanType().getName(), handlerMethod.getMethod().getName());
            if (handlerMethod.getMethod().getAnnotation(JwtIgnore.class) == null
                    && !(handlerMethod.getBean() instanceof BasicErrorController)) {
                return jwtHandler(request, response, handler);
            }
        }
        return true;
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

    private boolean jwtHandler(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = request.getHeader("authorization");
        if (StringUtils.isEmpty(token)) {

            log.error("未登录请求，{},Headers:{},Header:{},Method:{}", request.getRequestURI(), JsonUtils.toJson(getHeaderMap(request)), request.getHeader("authorization"), request.getMethod());
            throw new TokenExpiredException("请登录", new Date().toInstant());
        }
        //异常由异常处理器处理
        User user = JWTUtils.parse(token);
//        String uuid = redisUtils.get(RedisKeyUtils.getUserUniLoginUUID(user.getId()), String.class);
//        if (!StringUtils.equals(uuid, user.getUuid())) {
//            throw new TokenExpiredException("请登录");
//        }

        // 检测jwt过期状态，每隔十分钟续期一次（同时前端每次保存token）
        DecodedJWT decodedJWT = user.getDecodedJWT();
        //超过十分钟续期
        if (DateUtils.secondsBetween(new Date(), decodedJWT.getIssuedAt()) >= 10) {
            String jwt = JWTUtils.createJWT(user);
            response.setHeader("authorization", jwt);
        }
        //填充用户信息上下文
        UserAuthenticationVO userAuthentication = userService.getUserAuthentication(user);
        userAuthentication.setToken(token);
        SubjectUtils.init(userAuthentication);
//        log.debug("jwt pre handle");
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
//        log.debug("jwt post handle");

    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
//        log.debug("jwt after completion");
        SubjectUtils.clear();
    }
}
