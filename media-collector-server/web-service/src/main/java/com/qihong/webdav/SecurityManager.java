package com.qihong.webdav;

import com.qihong.model.constant.SystemKeyEnum;
import com.qihong.model.vo.ConfigVo;
import com.qihong.model.vo.ShareWebDavConfigVO;
import com.qihong.service.IConfigService;
import com.qihong.service.IUserService;
import com.qihong.utils.JsonUtils;
import io.milton.http.Auth;
import io.milton.http.ReadOnlySecurityManager;
import io.milton.http.Request;
import io.milton.http.http11.auth.DigestGenerator;
import io.milton.http.http11.auth.DigestResponse;
import io.milton.resource.Resource;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;

public class SecurityManager extends ReadOnlySecurityManager {

    private DigestGenerator digestGenerator = new DigestGenerator();

    @Autowired
    private IUserService userService;

    @Autowired
    private IConfigService configService;

    private boolean needAuth = true;
    private boolean enable = true;

    @PostConstruct
    public void init() {
        ConfigVo webdav = configService.getValue(SystemKeyEnum.SHARE.section, "webdav");
        this.needAuth = true;
        this.enable = true;
        if (webdav != null) {
            ShareWebDavConfigVO parse = JsonUtils.parse(webdav.getValue(), ShareWebDavConfigVO.class);
            if(parse != null) {
                this.needAuth = parse.getUserAuth();
                this.enable = parse.getEnabled();
            }
        }
    }

    @Override
    public Object authenticate(String user, String password) {
        // 判断是否需要用户鉴权
        if (!enable) {
            return null;
        }
        if (!needAuth) {
            return "ok";
        }
        try {
            userService.login(user, password);
            return "ok";
        } catch (Exception e) {
            return null;
        }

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
        if (!enable) {
            return false;
        }
        if (!needAuth) {
            return true;
        }
        if (auth == null) {
            return false;
        }
        return super.authorise(request, method, auth, resource);
    }
}
