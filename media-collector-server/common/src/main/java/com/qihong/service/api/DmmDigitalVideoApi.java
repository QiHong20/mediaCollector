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
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
public class DmmDigitalVideoApi extends DmmApi {
    @Override
    protected String getSearchPageUrl(String query, Integer page) {
        return String.format("https://www.dmm.co.jp/digital/videoa/-/search/=/searchstr=%s/page=%s/", URLEncoder.encode(query, StandardCharsets.UTF_8), page);
    }

    @Override
    public MovieScraperTypeEnum getScraperType() {
        return MovieScraperTypeEnum.DMM_DIGITAL_VIDEO;
    }

    @Override
    public boolean isSearchItem(String url) {
        return StringUtils.contains(url, "digital/videoa");
    }

    @Override
    protected String getDetailUrl(String url) {
        return "https://www.dmm.co.jp/digital/videoa/-/detail/=/cid=%s/?i3_ref=search&i3_ord=1".formatted(url);
    }

    @Override
    protected List<WebScraperActorVO> getActors(String body, String url) {
        Document parse = Jsoup.parse(body);
        Elements nwList = parse.select(".nw");
        for (Element element : nwList) {
            if (StringUtils.contains(element.text(), "出演者")) {
                Element parent = element.parent();
                if (parent == null) {
                    continue;
                }
                Elements actorElements = parent.select("td a");
                Pattern compile = Pattern.compile("actress=(\\d+)");
                List<WebScraperActorVO> actorList = actorElements.stream().map(v -> {
                    WebScraperActorVO webScraperActorVO = new WebScraperActorVO();
                    webScraperActorVO.setName(v.text());
                    Matcher href = compile.matcher(v.attr("href"));
                    if (href.find()) {
                        webScraperActorVO.setThirdId(href.group(1));
                    }
                    return webScraperActorVO;
                }).collect(Collectors.toList());
                Optional<WebScraperActorVO> ifShowAll = actorList.stream().filter(v -> StringUtils.containsIgnoreCase(v.getName(), "すべて表示する")).findAny();
                if (ifShowAll.isPresent()) {
//                    //重新获取
//                    String actorBody = HttpClientUtil.get("https://www.dmm.co.jp/mono/dvd/-/detail/performer/=/cid=%s".formatted(getId(body, url)), getHeader());
//                    actorList = Jsoup.parse(actorBody).select("a").stream().map(v -> {
//                        WebScraperActorVO webScraperActorVO = new WebScraperActorVO();
//                        webScraperActorVO.setName(v.text());
//                        Matcher href = compile.matcher(v.attr("href"));
//                        if (href.find()) {
//                            webScraperActorVO.setThirdId(href.group(1));
//                        } else {
//                            return null;
//                        }
//                        return webScraperActorVO;
//                    }).filter(Objects::nonNull).collect(Collectors.toList());
                    throw new RuntimeException("暂未实现");
                }
                return actorList;

            }

        }
        return new ArrayList<>();
    }


    @Override
    protected String getOutline(String body) {
        Document parse = Jsoup.parse(body);
        return parse.select("td .mg-b20.lh4").get(0).text();
    }

    @Override
    public String getTitle(String body, String url) {
        return handleId(this.getId(body, url)) + " " + super.getTitle(body, url);
    }

//    @Override
//    protected String getId(String body, String url) {
//        Document parse = Jsoup.parse(body);
//        Elements nwList = parse.select(".nw");
//        for (Element element : nwList) {
//
//            if (StringUtils.contains(element.text(), "品番")
//            ) {
//                Element parent = element.parent();
//                if (parent == null) {
//                    continue;
//                }
//                Element e = parent.select("td").get(1);
//                return e.text();
//            }
//        }
//        return null;
//    }
}
