package com.qihong.task;

import com.qihong.service.DnsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 域名解析任务
 */
@Slf4j
@Component
public class DomainTask {

    @Autowired
    private DnsService dnsService;
    @Value("${ddns.stop:false}")
    private Boolean stopSync;

    @Scheduled(cron = "0 0/30 * * * *")
    public void refreshDomain() {
        if (stopSync) {
            return;
        }
        dnsService.sync();
    }




}
