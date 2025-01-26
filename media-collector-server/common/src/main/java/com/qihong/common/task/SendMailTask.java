package com.qihong.common.task;

import com.qihong.common.task.executor.BaseTask;
import com.qihong.service.EMailService;
import com.qihong.utils.SpringContextUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.File;

/**
 * 发送邮件
 */
@Slf4j
public class SendMailTask extends BaseTask<Void> {
    /**
     * 接受者
     */
    private String receiver;
    /**
     * 主体
     */
    private String subject;
    /**
     * 主体
     */
    private String content;
    /**
     * 文件
     */
    private File attachFile;


    public SendMailTask(String receiver, String subject, String content, File attachFile) {
        this.receiver = receiver;
        this.subject = subject;
        this.content = content;
        this.attachFile = attachFile;
    }

    @Override
    public Void task() {
        EMailService EMailService = SpringContextUtils.getBean(EMailService.class);
        try {
            if (attachFile != null) {
                EMailService.sendMail(receiver, subject, content, attachFile);
            } else {
                EMailService.sendMail(receiver, subject, content);
            }
            return null;
        } catch (Exception e) {
            log.error("error is ", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public String getTaskName() {
        return "发送邮件";
    }
}
