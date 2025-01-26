package com.qihong.service;

import com.qihong.service.api.DmmApi;
import com.qihong.service.api.DmmDvdApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class DmmDvdScraperService extends DmmScraperService {


    @Autowired
    private DmmDvdApi dmmDvdApi;


    @Override
    DmmApi getApi() {
        return dmmDvdApi;
    }


}
