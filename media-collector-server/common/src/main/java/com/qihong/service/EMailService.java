package com.qihong.service;

import com.qihong.exception.SendMailException;
import com.qihong.model.constant.SystemKeyEnum;
import jakarta.annotation.PostConstruct;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
@Slf4j
public class EMailService {

    @Autowired
    private JavaMailSender javaMailSender;

    @Autowired
    private IConfigService configService;

    private String sender;

    /**
     * 通过ini文件配置邮件
     */
    @PostConstruct
    public void init() {
        String host = configService.getValue(SystemKeyEnum.SYSTEM_EMAIL.section, "host", "").getValue();

        if (StringUtils.isEmpty(host)) {
            return;
        }

        Integer port = Integer.parseInt(configService.getValue(SystemKeyEnum.SYSTEM_EMAIL.section, "port", "").getValue());
        String username = configService.getValue(SystemKeyEnum.SYSTEM_EMAIL.section, "username", "").getValue();
        String password = configService.getValue(SystemKeyEnum.SYSTEM_EMAIL.section, "password", "").getValue();
        if (StringUtils.isEmpty(host) || StringUtils.isEmpty(username) || StringUtils.isEmpty(password)) {
            log.warn("请设置邮件");
        } else {
            setMailSetting(host, port, username, password);
        }
    }

    /**
     * @param host     smtp.qq.com
     * @param username 发送方的邮箱
     * @param password 密码，该处的密码是邮箱开启SMTP的授权码而非密码
     */
    public void setMailSetting(String host, Integer port, String username, String password) {
        if (javaMailSender instanceof JavaMailSenderImpl) {
            JavaMailSenderImpl javaMailSender = (JavaMailSenderImpl) this.javaMailSender;
            javaMailSender.setHost(host);
            javaMailSender.setPort(port);
            javaMailSender.setUsername(username);
            sender = username;
            javaMailSender.setPassword(password);
//            javaMailSender.setPort(25);
        }
    }

    /**
     * 发送邮件
     *
     * @param receiver   接收人
     * @param subject    主体
     * @param content    内容
     * @param attachFile 发送的文件
     */
    public void sendMail(String receiver, String subject, String content, File attachFile) {
        sendMail(receiver, subject, content, attachFile, null);
    }

    /**
     * 发送邮件
     *
     * @param receiver   接收人
     * @param subject    主体
     * @param content    内容
     * @param attachFile 发送的文件
     */
    public void sendMail(String receiver, String subject, String content, File attachFile, String fileName) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            //发送方
            helper.setFrom(sender);
            //接收方
            helper.setTo(receiver);
            //邮件主题
            helper.setSubject(subject);
            //邮件内容
            helper.setText(content, true);
            if (attachFile != null) {
                //邮件的附件
                FileSystemResource fileSystemResource = new FileSystemResource(attachFile);
                //获取附件的文件名
                if (StringUtils.isEmpty(fileName)) {
                    fileName = fileSystemResource.getFilename();
                }
                helper.addAttachment(fileName, fileSystemResource);
            }
            javaMailSender.send(message);
        } catch (Exception e) {
            throw new SendMailException(e);
        }
    }

    public void sendMail(String receiver, String title, String text) {
        //建立邮件消息
        SimpleMailMessage mainMessage = new SimpleMailMessage();
        //发送方
        mainMessage.setFrom(sender);
        //接收方
        mainMessage.setTo(receiver);
        //发送的标题
        mainMessage.setSubject(title);
        //发送的内容
        mainMessage.setText(text);
        javaMailSender.send(mainMessage);
    }
}
