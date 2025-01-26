package com.qihong.service;

import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.MovieScraperMeta;
import com.qihong.model.vo.search.javlibrary.XXXSearchVo;
import com.qihong.service.api.DmmAllApi;
import com.qihong.service.api.DmmApi;
import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class DmmAllScraperService extends DmmScraperService {


    @Autowired
    private DmmAllApi dmmAllApi;

    @Autowired
    private List<DmmScraperService> dmmScraperServiceList;


    @Override
    DmmApi getApi() {
        return dmmAllApi;
    }

    public boolean isSupport(String url) {
        for (DmmScraperService dmmScraperService : dmmScraperServiceList) {
            if (dmmScraperService.isSearchItem(url)) {
                return true;
            }
        }
        return false;
    }


    @Override
    public void scraper(MovieScraperMeta movieScraperMeta) {
        if (movieScraperMeta.getMovieScraperTypeEnum() == MovieScraperTypeEnum.DMM) {
            XXXSearchVo attach = JsonUtils.parse((String) movieScraperMeta.getAttach(), XXXSearchVo.class);
            String url = attach.getUrl();

            for (DmmScraperService dmmScraperService : dmmScraperServiceList) {
                if (dmmScraperService.isSearchItem(url)) {
                    MovieScraperMeta movieScraperMetaNew = new MovieScraperMeta(dmmScraperService.getScraperType(), movieScraperMeta.getMovieId(), movieScraperMeta.getTarget());
                    dmmScraperService.scraper(movieScraperMetaNew);
                    return;
                }
            }
            log.error("未知的类型：{}", url);
            throw new RuntimeException("未知的类型");
        } else {
            for (DmmScraperService dmmScraperService : dmmScraperServiceList) {
                if (dmmScraperService.getScraperType() == movieScraperMeta.getMovieScraperTypeEnum()) {
                    MovieScraperMeta movieScraperMetaNew = new MovieScraperMeta(dmmScraperService.getScraperType(), movieScraperMeta.getMovieId(), movieScraperMeta.getTarget());
                    dmmScraperService.scraper(movieScraperMetaNew);
                    return;
                }
            }
            throw new RuntimeException("未知的类型");
        }


    }


}
