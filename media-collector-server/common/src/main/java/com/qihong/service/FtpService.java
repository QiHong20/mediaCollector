package com.qihong.service;

import com.qihong.ftp.VirtualFileSystemFactory;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.ftpserver.FtpServer;
import org.apache.ftpserver.FtpServerFactory;
import org.apache.ftpserver.ftplet.Authority;
import org.apache.ftpserver.ftplet.FtpException;
import org.apache.ftpserver.ftplet.Ftplet;
import org.apache.ftpserver.ftplet.UserManager;
import org.apache.ftpserver.listener.ListenerFactory;
import org.apache.ftpserver.usermanager.PropertiesUserManagerFactory;
import org.apache.ftpserver.usermanager.impl.BaseUser;
import org.apache.ftpserver.usermanager.impl.WritePermission;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

//@Service
@Slf4j
public class FtpService {


    FtpServerFactory serverFactory;
    FtpServer server;

    @PostConstruct
    public void init() {

        serverFactory = new FtpServerFactory();
        server = serverFactory.createServer();

        //检测是否打开ftp
        start();
    }

    /**
     * 打开ftp服务
     */
    public void start() {

        // 配置监听器
        ListenerFactory listenerFactory = new ListenerFactory();
        listenerFactory.setPort(9098); // 设置 FTP 服务器端口
        serverFactory.addListener("default", listenerFactory.createListener());

        // 配置用户管理器
        PropertiesUserManagerFactory userManagerFactory = new PropertiesUserManagerFactory();
        UserManager userManager = userManagerFactory.createUserManager();

        // 创建用户
        BaseUser user = new BaseUser();
        user.setName("anonymous"); // 用户名
        user.setPassword(""); // 密码
        user.setHomeDirectory("/"); // 用户的主目录
//        user.setName(""); // 用户名
//        user.setPassword(""); // 密码
//        user.setHomeDirectory("/"); // 用户的主目录


        // 设置用户权限
        //TODO 用户管理
        List<Authority> authorities = new ArrayList<>();
//        authorities.add(new WritePermission()); // 允许写操作
        user.setAuthorities(authorities);

        try {
            userManager.save(user); // 保存用户
        } catch (FtpException e) {
            log.error("error is ", e);
        }

        serverFactory.setUserManager(userManager);

        serverFactory.setFileSystem(new VirtualFileSystemFactory());
        HashMap<String, Ftplet> ftplets = new HashMap<>();
        serverFactory.setFtplets(ftplets);
        // 创建并启动 FTP 服务器
        try {
            server.start();
            System.out.println("FTP server started on port 2221");
        } catch (FtpException e) {
            log.error("error is ", e);
        }

    }

    public void stop() {

        try {
            server.stop();
            System.out.println("FTP server started on port 2221");
        } catch (Exception e) {
            log.error("error is ", e);
        }
    }
}
