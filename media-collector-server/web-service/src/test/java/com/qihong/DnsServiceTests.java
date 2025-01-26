package com.qihong;

import com.qihong.service.DnsService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
@ActiveProfiles("qihong")
public class DnsServiceTests {


    @Autowired
    private DnsService dnsService;

    @Test
    public void sync() {
        dnsService.sync();

    }

//    @Test
//    public void getTempDomain() {
//        List<String> tempDomain = dnsService.getTempDomain("192.168.2.95");
//
//        log.info(JsonUtils.toJson(tempDomain));
//
//    }


}
