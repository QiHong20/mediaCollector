package com.qihong.service;

import com.qihong.service.api.DmmAnimateApi;
import com.qihong.service.api.DmmApi;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class DmmAnimateScraperService extends DmmScraperService {


    @Autowired
    private DmmAnimateApi dmmAnimateApi;


    @Override
    DmmApi getApi() {
        return dmmAnimateApi;
    }


    @Override
    String getTitle() {
        String a = StringUtils.remove(super.getTitle(), "セル版");
        a = StringUtils.remove(a, "【新作】");
        a = StringUtils.remove(a, "【アニメ】");
        return a;
    }
}
