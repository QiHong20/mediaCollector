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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
public class DmmMonthlyAnimechApi extends DmmApi {


    @Override
    protected String getSearchPageUrl(String query, Integer page) {
        return String.format("https://www.dmm.co.jp/monthly/animech/-/search/=/searchstr=%s/page=%s/", URLEncoder.encode(query, StandardCharsets.UTF_8), page);
    }

    @Override
    public boolean isSearchItem(String url) {
        return StringUtils.contains(url, "monthly/animech");
    }

    @Override
    protected String getDetailUrl(String url) {
        return "https://www.dmm.co.jp/monthly/animech/-/detail/=/cid=%s/?i3_ref=search&i3_ord=1".formatted(url);
    }

    @Override
    protected String getTitle(String body, String url) {
        Document parse = Jsoup.parse(body);
        return handleTitle(parse.select(".ttl-sectDetail.ttl-product").text());
    }

    @Override
    protected String getOutline(String body) {
        Document parse = Jsoup.parse(body);
        return parse.select(".tx-productComment").html();
    }

    @Override
    protected String getStudio(String body) {
        Document parse = Jsoup.parse(body);
        Elements nwList = parse.select(".inner-productInfo-column td");
        for (Element element : nwList) {


            if (StringUtils.contains(element.text(), "メーカー")) {
                Element nextElement = element.nextElementSibling();
                if (nextElement == null) {
                    continue;
                }
                Elements actorElements = nextElement.select("a");
//                Pattern compile = Pattern.compile("id=(.+?)\\/");
                return actorElements.stream().map(Element::text).findAny().orElse(null);
            }
        }
        return null;
    }

    @Override
    protected List<String> getTags(String body) {
        Document parse = Jsoup.parse(body);
        Elements nwList = parse.select(".inner-productInfo-column td");
        Set<String> tags = new HashSet<>();

        for (Element element : nwList) {


            if (StringUtils.contains(element.text(), "レーベル") || StringUtils.contains(element.text(), "関連タグ")) {
                Element nextElement = element.nextElementSibling();
                if (nextElement == null) {
                    continue;
                }
                Elements actorElements = nextElement.select("a");
//                Pattern compile = Pattern.compile("id=(.+?)\\/");
                tags.addAll(actorElements.stream().map(Element::text).toList());
            }
        }
        return tags.stream().toList();

    }


    @Override
    protected String getRuntime(String body) {
        Document parse = Jsoup.parse(body);
        Elements nwList = parse.select(".inner-productInfo-column td");
        for (Element element : nwList) {


            if (StringUtils.contains(element.text(), "収録時間")) {
                Element nextElement = element.nextElementSibling();
                if (nextElement == null) {
                    continue;
                }
                String text = nextElement.text();
                text = StringUtils.remove(text, "分");
                return text;
            }
        }
        return null;
    }

    @Override
    protected String getSet(String body) {
        Document parse = Jsoup.parse(body);
        Elements nwList = parse.select(".inner-productInfo-column td");
        for (Element element : nwList) {


            if (StringUtils.contains(element.text(), "シリーズ")) {
                Element nextElement = element.nextElementSibling();
                if (nextElement == null) {
                    continue;
                }
                Elements actorElements = nextElement.select("a");
//                Pattern compile = Pattern.compile("id=(.+?)\\/");
                return actorElements.stream().map(Element::text).findAny().orElse(null);
            }
        }
        return null;
    }

    @Override
    protected List<String> getGenres(String body) {
        Document parse = Jsoup.parse(body);
        Elements nwList = parse.select(".inner-productInfo-column td");
        for (Element element : nwList) {


            if (StringUtils.contains(element.text(), "ジャンル")) {
                Element nextElement = element.nextElementSibling();
                if (nextElement == null) {
                    continue;
                }
                Elements actorElements = nextElement.select("a");
//                Pattern compile = Pattern.compile("id=(.+?)\\/");
                return actorElements.stream().map(Element::text).toList();
            }
        }
        return null;
    }

    @Override
    protected String getReleaseDate(String body) {
        Document parse = Jsoup.parse(body);
        Elements nwList = parse.select(".inner-productInfo-column td");
        for (Element element : nwList) {


            if (StringUtils.contains(element.text(), "発売日")
                    || StringUtils.contains(element.text(), "貸出開始")
                    || StringUtils.contains(element.text(), "配信開始日")
            ) {
                Element nextElement = element.nextElementSibling();
                if (nextElement == null) {
                    continue;
                }
                String text = nextElement.text();

                text = text.replaceAll("～", "");
                text = StringUtils.trim(text);
                return text;
            }
        }
        return null;

    }

    @Override
    protected String getPosterImage(String body) {
        return getBackgroundImage(body);
    }

    @Override
    protected String getBackgroundImage(String body) {
        Document parse = Jsoup.parse(body);

        Elements select = parse.select(".bx-productTop-package a");
        return select.attr("href");
    }

    @Override
    public MovieScraperTypeEnum getScraperType() {
        return MovieScraperTypeEnum.DMM_MonthlyAnimech;
    }

}
