package com.qihong.service;

import com.qihong.service.api.DmmApi;
import com.qihong.service.api.DmmMonthlyAnimechApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class DmmMonthlyAnimechScraperService extends DmmScraperService {


    @Autowired
    private DmmMonthlyAnimechApi dmmMonthlyAnimechApi;


    @Override
    DmmApi getApi() {
        return dmmMonthlyAnimechApi;
    }


}
