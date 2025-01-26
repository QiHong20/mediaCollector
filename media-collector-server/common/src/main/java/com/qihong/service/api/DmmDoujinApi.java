package com.qihong.service.api;

import com.qihong.model.enums.MovieScraperTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class DmmDoujinApi extends DmmApi {


    @Override
    protected String getSearchPageUrl(String query, Integer page) {
        return String.format("https://www.dmm.co.jp/dc/doujin/-/search/=/searchstr=%s/page=%s/", URLEncoder.encode(query, StandardCharsets.UTF_8), page);
    }

    @Override
    public boolean isSearchItem(String url) {
        return StringUtils.contains(url, "dc/doujin");
    }

    @Override
    protected String getDetailUrl(String url) {
        return "https://www.dmm.co.jp/dc/doujin/-/detail/=/cid=%s/?i3_ref=search&i3_ord=1".formatted(url);
    }

    @Override
    protected String getTitle(String body, String url) {
        Document parse = Jsoup.parse(body);
        return handleTitle(parse.select(".productTitle__item .productTitle__txt").text());
    }

    @Override
    protected String getOutline(String body) {
        Document parse = Jsoup.parse(body);
        return parse.select(".summary__txt").html();
    }

    @Override
    protected String getStudio(String body) {
        Document parse = Jsoup.parse(body);
        Elements select = parse.select(".circleName__item .circleName__txt");

        if (select.isEmpty()) {
            return null;
        }
        return select.text();
    }

    @Override
    protected String getSet(String body) {
        Document parse = Jsoup.parse(body);
        Elements nwList = parse.select(".productInformation__item .informationList .informationList__ttl");
        for (Element element : nwList) {

            if (StringUtils.equalsIgnoreCase(element.text(), "シリーズ")) {
                Element parent = element.parent();
                if (parent == null) {
                    continue;
                }
                Elements actorElements = parent.select(".informationList__txt");
//                Pattern compile = Pattern.compile("id=(.+?)\\/");
                String s = actorElements.stream().map(Element::text).findAny().orElse(null);

                s = StringUtils.remove(s, "--");
                return s;
            }
        }
        return null;
    }

    @Override
    protected List<String> getGenres(String body) {
        Document parse = Jsoup.parse(body);
        Elements nwList = parse.select(".productInformation__item .informationList .informationList__ttl");
        for (Element element : nwList) {

            if (StringUtils.equalsIgnoreCase(element.text(), "ジャンル")) {
                Element parent = element.parent();
                if (parent == null) {
                    continue;
                }
                Elements actorElements = parent.select(".genreTag__item");
//                Pattern compile = Pattern.compile("id=(.+?)\\/");
                return actorElements.stream().map(Element::text).toList();
            }
        }
        return new ArrayList<>();
    }

    @Override
    protected String getReleaseDate(String body) {
        Document parse = Jsoup.parse(body);
        Elements nwList = parse.select(".productInformation__item .informationList .informationList__ttl");
        for (Element element : nwList) {

            if (StringUtils.contains(element.text(), "発売日")
                    || StringUtils.contains(element.text(), "貸出開始")
                    || StringUtils.contains(element.text(), "配信開始日")
            ) {
                Element parent = element.parent();
                if (parent == null) {
                    continue;
                }
                Element e = parent.select(".informationList__txt").get(0);
                return e.text();
            }


        }
        return null;
    }

    @Override
    protected String getPosterImage(String body) {
        Document parse = Jsoup.parse(body);

        return parse.select(".previewList .previewList__item img").get(0).attr("src");
    }

    @Override
    protected String getBackgroundImage(String body) {
        Document parse = Jsoup.parse(body);

        Elements select = parse.select(".previewList .previewList__item img");
        return select.size() > 1 ? select.get(1).attr("src") : select.get(0).attr("src");
    }

    @Override
    public MovieScraperTypeEnum getScraperType() {
        return MovieScraperTypeEnum.DMM_DOUJIN;
    }

}
