package com.qihong.service.api;

import com.qihong.model.enums.MovieScraperTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Slf4j
@Service
public class DmmRentalApi extends DmmApi {
    @Override
    protected String getSearchPageUrl(String query, Integer page) {
        return String.format("https://www.dmm.co.jp/rental/ppr/-/search/=/searchstr=%s/page=%s/", URLEncoder.encode(query, StandardCharsets.UTF_8), page);
    }

    @Override
    public MovieScraperTypeEnum getScraperType() {
        return MovieScraperTypeEnum.DMM_RENTAL;
    }

    @Override
    public boolean isSearchItem(String url) {
        return StringUtils.contains(url, "rental/ppr");
    }

    @Override
    protected String getDetailUrl(String url) {
        return "https://www.dmm.co.jp/rental/ppr/-/detail/=/cid=%s/?i3_ref=search&i3_ord=1".formatted(url);
    }

    @Override
    protected String getTitle(String body, String url) {
        Document parse = Jsoup.parse(body);
        return handleId(this.getId(body, url)) + " " + handleTitle(parse.select(".hreview .item").text());
    }
}
