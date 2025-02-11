package com.qihong.webdav;

import com.qihong.model.entity.User;
import com.qihong.service.IConfigService;
import com.qihong.service.IUserService;
import com.qihong.service.impl.SysConfigServiceImpl;
import io.milton.http.Auth;
import io.milton.http.ReadOnlySecurityManager;
import io.milton.http.Request;
import io.milton.http.http11.auth.DigestGenerator;
import io.milton.http.http11.auth.DigestResponse;
import io.milton.resource.Resource;
import org.springframework.beans.factory.annotation.Autowired;

public class SecurityManager extends ReadOnlySecurityManager {

    private DigestGenerator digestGenerator = new DigestGenerator();

    @Autowired
    private IUserService userService;

    @Autowired
    private IConfigService configService;

    @Override
    public Object authenticate(String user, String password) {
//        throw new RuntimeException("密码错误");
        //TODO 判断是否需要用户鉴权
//        configService.getValue()

        return "ok";
//        try {
//            User login = userService.login(user, password);
//            return "ok";
//        } catch (Exception e) {
//            return null;
//        }

    }

    @Override
    public Object authenticate(DigestResponse digestRequest) {


        String serverResponse = digestGenerator.generateDigest(digestRequest, "1");
        String clientResponse = digestRequest.getResponseDigest();
        if (serverResponse.equals(clientResponse)) {
            return "ok";
        } else {
            return null;
        }
    }

    @Override
    public boolean authorise(Request request, Request.Method method, Auth auth, Resource resource) {
        //TODO 判断是否需要用户鉴权
//        configService.getValue()
//        if (auth == null) {
//            return false;
//        }
//        return super.authorise(request, method, auth, resource);
        return true;
    }
}
