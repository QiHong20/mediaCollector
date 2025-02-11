package com.qihong.config;

import com.qihong.webdav.SecurityManager;
import com.qihong.webdav.VirtualFileSystemResourceFactory;
import io.milton.config.HttpManagerBuilder;
import io.milton.http.HttpManager;
import io.milton.http.ResourceFactory;
import io.milton.http.fs.FileSystemResourceFactory;
import io.milton.servlet.MiltonServlet;
import io.milton.servlet.SpringMiltonFilter;
import jakarta.servlet.Filter;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.File;
import java.util.HashMap;

@Configuration
public class WebDavConfig {
    //本地
//    @Bean
//    public ResourceFactory resourceFactory() {
//        // 创建虚拟文件系统的根目录
//
//        FileSystemResourceFactory fileSystemResourceFactory = new FileSystemResourceFactory();
//        fileSystemResourceFactory.setRoot(new File("C:\\myfile"));
//        return fileSystemResourceFactory;
//    }
    @Bean
    public ResourceFactory resourceFactory(SecurityManager  securityManager) {
        // 创建虚拟文件系统的根目录
        return new VirtualFileSystemResourceFactory(securityManager);
    }
    @Bean
    public SecurityManager  securityManager() {
        // 创建虚拟文件系统的根目录
        return new SecurityManager ();
    }

    @Bean(name = "milton.http.manager")
    public HttpManager httpManager(ResourceFactory resourceFactory) {
//        return new HttpManager(resourceFactory);

        HttpManagerBuilder configurer = new HttpManagerBuilder();
        configurer.setMainResourceFactory(resourceFactory);
//        configurer.setWebdavResponseHandler();
        return configurer.buildHttpManager();
    }

    @Bean
    public MiltonServlet webDavServlet(HttpManager httpManager) {
        MiltonServlet servlet = new MiltonServlet();
//        servlet.setHttpManager(httpManager);
        return servlet;
    }

    @Bean
    public ServletRegistrationBean<MiltonServlet> webDavServletRegistration(MiltonServlet webDavServlet) {
        // 将 WebDAV Servlet 注册到 Spring Boot 中，并映射到 /webdav/*
        return new ServletRegistrationBean<>(webDavServlet, "/webdav/*");
    }

    @Bean
    public FilterRegistrationBean<Filter> myFilterRegistration() {
        FilterRegistrationBean<Filter> registration = new FilterRegistrationBean<>();
        SpringMiltonFilter filter = new SpringMiltonFilter();
        registration.setFilter(filter);
//        registration.addUrlPatterns("/api/webdav/*"); // 设置过滤器拦截的URL模式
        registration.addUrlPatterns("/webdav/*"); // 设置过滤器拦截的URL模式
        registration.setName("webdav"); // 设置过滤器名称
        HashMap<String, String> initParameters = new HashMap<>();
        initParameters.put("milton.exclude.paths", "/api");
        registration.setInitParameters(initParameters);

        registration.setOrder(1); // 设置过滤器顺序
        return registration;
    }
}
