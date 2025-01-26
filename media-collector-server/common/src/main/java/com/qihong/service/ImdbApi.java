package com.qihong.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.qihong.exception.ServiceException;
import com.qihong.model.vo.ImdbConfigVo;
import com.qihong.utils.HttpClientUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.script.ScriptEngine;

@Service
@Slf4j
public class ImdbApi {


    @Autowired
    protected IConfigService configService;

    private ScriptEngine engine;


    private ImdbConfigVo getConfig() {
//        ConfigVo doubanConfig = configService.getValue(SystemKeyEnum.SYSTEM_SCRAPER.section, "douban ");
//        if (doubanConfig == null || StringUtils.isEmpty(doubanConfig.getValue())) {
//            throw new RuntimeException("请先配置doubanapi");
//        }
//
//        return JsonUtils.parse(doubanConfig.getValue(), ImdbConfigVo.class);

        ImdbConfigVo imdbConfigVo = new ImdbConfigVo();

        imdbConfigVo.setUseProxy(false);
        return imdbConfigVo;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ImdbDetailVO {
        private Double rate;

        private Integer rateCount;

    }

    public ImdbDetailVO getMovieDetail(String imdbId) {
        ImdbConfigVo config = getConfig();
        HttpClientUtil.needProxy(config.getUseProxy());
        String body = HttpClientUtil.get(String.format("https://www.imdb.com/title/%s/", imdbId));
        ImdbDetailVO imdbDetailVO = new ImdbDetailVO();
        Document parse = Jsoup.parse(body);

        Elements select = parse.select(".ipc-btn__text .imUuxf");
        if (CollectionUtils.isEmpty(select)) {
            throw new ServiceException("未找到该影片信息" + imdbId);
        }
        imdbDetailVO.setRate(Double.parseDouble(select.get(0).text()));
        Elements select2 = parse.select(".ipc-btn__text .dwhNqC");
//        imdbDetailVO.setRateCount(select2.get(0).text());

        return imdbDetailVO;
    }

    public ImdbDetailVO getTvDetail(String imdbId) {
        ImdbConfigVo config = getConfig();
        HttpClientUtil.needProxy(config.getUseProxy());
        String body = HttpClientUtil.get(String.format("https://www.imdb.com/title/%s/", imdbId));
        ImdbDetailVO imdbDetailVO = new ImdbDetailVO();
        Document parse = Jsoup.parse(body);

        Elements select = parse.select(".ipc-btn__text .sc-bde20123-1");
        imdbDetailVO.setRate(Double.parseDouble(select.get(0).text()));
        Elements select2 = parse.select(".ipc-btn__text .sc-bde20123-3");
//        imdbDetailVO.setRateCount(select2.get(0).text());

        return imdbDetailVO;
    }


}
