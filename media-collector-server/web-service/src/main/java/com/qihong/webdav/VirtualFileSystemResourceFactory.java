package com.qihong.webdav;

import com.qihong.model.entity.Library;
import com.qihong.service.*;
import com.qihong.utils.SpringContextUtils;
import io.milton.http.ResourceFactory;
import io.milton.http.exceptions.BadRequestException;
import io.milton.http.exceptions.NotAuthorizedException;
import io.milton.http.fs.NullSecurityManager;
import io.milton.resource.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
public class VirtualFileSystemResourceFactory implements ResourceFactory {

    @Autowired
    private ThirdFileSystemService thirdFileSystemService;

    protected io.milton.http.SecurityManager securityManager;

    public VirtualFileSystemResourceFactory() {
//        log.debug("setting default configuration...");
//        String sRoot = System.getProperty("user.home");
        this.securityManager = new NullSecurityManager();
//        init(sRoot, sm);
    }

    public io.milton.http.SecurityManager getSecurityManager() {
        return securityManager;
    }

    public String getRealm(String host) {
        String s = securityManager.getRealm(host);
        if (s == null) {
            throw new NullPointerException("Got null realm from securityManager: " + securityManager + " for host=" + host);
        }
        return s;
    }

    @Override
    public Resource getResource(String host, String path) throws NotAuthorizedException, BadRequestException {
        //root 根目录
        if (StringUtils.equalsIgnoreCase(path, "/webdav")) {
//            return new VirtualDirectoryResource(host, this, "/");
            return new VirtualDirectoryResource(host, this, thirdFileSystemService.getResource("/"));
        }
        //按照库
        //文件夹 演员、年份、导演、标签、年代、国家、文件夹（存储的文件）、
        //文件 电影、字幕、海报
        path = StringUtils.remove(path, "/webdav");

        if (path.endsWith(".nomedia")) {
            return null;
        }

        log.info("返回文件:{}", path);
        ThirdFileResource resource = thirdFileSystemService.getResource(path);
        if (resource == null) {
            return null;
        }
        if (resource.getIsDirectory()) {
            return new VirtualDirectoryResource(host, this,resource);
        }
        else{
            return new VirtualFileResource(host, this, resource);
        }


    }

}
