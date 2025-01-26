package com.qihong.service.api;

import com.qihong.model.enums.MovieScraperTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Slf4j
@Service
public class DmmDvdApi extends DmmApi {


    @Override
    protected String getSearchPageUrl(String query, Integer page) {
        return String.format("https://www.dmm.co.jp/mono/dvd/-/search/=/searchstr=%s/page=%s/", URLEncoder.encode(query, StandardCharsets.UTF_8), page);
    }

    @Override
    public boolean isSearchItem(String url) {
        return StringUtils.contains(url, "mono/dvd");
    }

    @Override
    protected String getDetailUrl(String url) {
        return "https://www.dmm.co.jp/mono/dvd/-/detail/=/cid=%s/?i3_ref=search&i3_ord=1".formatted(url);
    }

    @Override
    public MovieScraperTypeEnum getScraperType() {
        return MovieScraperTypeEnum.DMM_DVD;
    }

    @Override
    public String getTitle(String body, String url) {
        return handleId(super.getId(body, url)) + " " + super.getTitle(body, url);
    }
}
