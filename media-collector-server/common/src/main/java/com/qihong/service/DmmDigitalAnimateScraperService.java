package com.qihong.service;

import com.qihong.service.api.DmmApi;
import com.qihong.service.api.DmmDigitalAnimateApi;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class DmmDigitalAnimateScraperService extends DmmScraperService {


    @Autowired
    private DmmDigitalAnimateApi api;


    @Override
    DmmApi getApi() {
        return api;
    }


    @Override
    String getTitle() {
        String a = StringUtils.remove(super.getTitle(), "セル版");
        a = StringUtils.remove(a, "【新作】");
        a = StringUtils.remove(a, "【アニメ】");
        return a;
    }
}
