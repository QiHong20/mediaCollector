package com.qihong;
import com.qihong.ftp.VirtualFileSystemFactory;
import org.apache.ftpserver.FtpServer;
import org.apache.ftpserver.FtpServerFactory;
import org.apache.ftpserver.filesystem.nativefs.NativeFileSystemFactory;
import org.apache.ftpserver.ftplet.*;
import org.apache.ftpserver.listener.ListenerFactory;
import org.apache.ftpserver.usermanager.PropertiesUserManagerFactory;
import org.apache.ftpserver.usermanager.impl.BaseUser;
import org.apache.ftpserver.usermanager.impl.WritePermission;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class FtpLocalServerTests {

    public static void main(String[] args) {
        FtpServerFactory serverFactory = new FtpServerFactory();

        // 配置监听器
        ListenerFactory listenerFactory = new ListenerFactory();
        listenerFactory.setPort(2223); // 设置 FTP 服务器端口
        serverFactory.addListener("default", listenerFactory.createListener());

        // 配置用户管理器
        PropertiesUserManagerFactory userManagerFactory = new PropertiesUserManagerFactory();
        UserManager userManager = userManagerFactory.createUserManager();

        // 创建用户
        BaseUser user = new BaseUser();
        user.setName("anonymous"); // 用户名
        user.setPassword(""); // 密码
        user.setHomeDirectory("C:\\myfile"); // 用户的主目录


        // 设置用户权限
        List<Authority> authorities = new ArrayList<>();
        authorities.add(new WritePermission()); // 允许写操作
        user.setAuthorities(authorities);

        try {
            userManager.save(user); // 保存用户
        } catch (FtpException e) {
            e.printStackTrace();
        }

        serverFactory.setUserManager(userManager);

        serverFactory.setFileSystem(new NativeFileSystemFactory());

        HashMap<String, Ftplet> ftplets = new HashMap<>();
        ftplets.put("first", new DefaultFtplet() {

        });
        serverFactory.setFtplets(ftplets);

        // 创建并启动 FTP 服务器
        FtpServer server = serverFactory.createServer();
        try {
            server.start();
            System.out.println("FTP server started on port 2221");
        } catch (FtpException e) {
            e.printStackTrace();
        }
    }
}
