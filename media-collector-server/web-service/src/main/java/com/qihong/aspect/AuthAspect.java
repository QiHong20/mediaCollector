package com.qihong.aspect;


import com.qihong.annotations.ModifyData;
import com.qihong.model.vo.UserAuthenticationVO;
import com.qihong.utils.SpringContextUtils;
import com.qihong.utils.SubjectUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@Aspect
@Slf4j
public class AuthAspect {


    @Around("@annotation(modifyData)")
    public Object doAround(ProceedingJoinPoint pjp, ModifyData modifyData) throws Throwable {
        //获取请求上下文
        HttpServletRequest request = SpringContextUtils.getRequest();
        if (request == null) {
            return pjp.proceed();
        }
        String url = request.getRequestURI();
        //获取请求相关信息，暂时没用
        UserAuthenticationVO user = SubjectUtils.getUser();

        if (!Objects.equals(user.getType(), 1)) {
            throw new RuntimeException("没有权限");
        }
        //继续执行
        return pjp.proceed();
    }

}
