package com.qihong.service.api;

import com.qihong.model.constant.SystemKeyEnum;
import com.qihong.model.vo.ConfigVo;
import com.qihong.model.vo.search.javlibrary.XXXSearchVo;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.utils.HttpClientUtil;
import com.qihong.utils.JsonUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.net.URI;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
public abstract class DmmApi extends AbstractWebMovieScraperApi {


    private ThreadLocal<XXXSearchVo> xxxSearchVoThreadLocal = new ThreadLocal<>();

    public abstract boolean isSearchItem(String url);

    @Data
    public static class DmmConfigVO {
        private String cookie;
    }


    private DmmConfigVO getConfig() {
        ConfigVo config = configService.getValue(SystemKeyEnum.SYSTEM_SCRAPER.section, "dmm");
        if (config == null || StringUtils.isEmpty(config.getValue())) {
            throw new RuntimeException("请先配置dmm");
        }

        return JsonUtils.parse(config.getValue(), DmmConfigVO.class);
    }

    public String handleTitle(String title) {
        String a = title.replaceAll("【.+?オフ】", "");
        a = a.replaceAll("【.+?還元】", "");
        a = a.replaceAll("【.+?%OFF】", "");
        a = a.replaceAll("【新作】", "");
        a = a.replaceAll("【独占】", "");
        a = a.replaceAll("【先行公開】", "");
        a = a.replaceAll("【予約】", "");
        a = a.replaceAll("【FANZA限定】", "");
        a = a.replaceAll("【50％OFFセール第2弾】", "");
        return a;
    }

    public String handleId(String id) {
        Pattern compile = Pattern.compile(".*?([a-zA-Z]+)(\\d+).*?");
        Matcher matcher = compile.matcher(id);
        if (matcher.find()) {
            return StringUtils.upperCase(matcher.group(1) + "-" + matcher.group(2));
        }
        return id;
    }

    @Override
    protected List<String> getGenres(String body) {
        Document parse = Jsoup.parse(body);
        Elements nwList = parse.select(".nw");
        for (Element element : nwList) {

            if (StringUtils.contains(element.text(), "ジャンル")) {
                Element parent = element.parent();
                if (parent == null) {
                    continue;
                }
                Elements select = parent.select("td a");
//                Pattern compile = Pattern.compile("id=(.+?)\\/");
                return select.stream().map(Element::text).toList();

            }

        }
        return new ArrayList<>();

    }


    @Override
    protected SearchPage<XXXSearchVo> searchPageToList(String body, String searchUrl) {
        SearchPage<XXXSearchVo> searchPage = new SearchPage<>();
        List<XXXSearchVo> xxxSearchVoList = new ArrayList<>();
        searchPage.setResults(xxxSearchVoList);
        Document document = Jsoup.parse(body);
        Elements select = document.select(".flex-1 .grid > div");
        if (select.isEmpty()) {
            return searchPage;
        }

//        Elements dSectList = document.select(".d-sect");
//        List<Elements> tmbList = new ArrayList<>();
//        for (Element element : dSectList) {
//            if (element.select(".d-capt").isEmpty()) {
//                tmbList.add(element.select(".tmb"));
//            }
//
//        }
//        select = tmbList.get(0);
        Pattern compile = Pattern.compile("cid=(.+?)\\/");
        for (Element element : select) {
            XXXSearchVo xxxSearchVo = new XXXSearchVo();
            Elements href = element.select("a.flex");
            String url = href.attr("href");
            String posterImgPath = href.select("img").attr("src");
            String title = element.select("a p.text-link").text();

            title = "[" + element.select(".space-x-1").text() + "]" + title;
            Matcher matcher = compile.matcher(url);
            if (!matcher.find()) {
                continue;
            }
            String id = matcher.group(1);
            xxxSearchVo.setPosterUrl(URI.create(searchUrl).resolve(posterImgPath).toString());
            xxxSearchVo.setId(id);
            xxxSearchVo.setPlot(title);
            xxxSearchVo.setUrl(url);
            xxxSearchVo.setTitle(id + " " + handleTitle(title));
            xxxSearchVo.setScraperType(getScraperType());
            xxxSearchVoList.add(xxxSearchVo);
        }


        return searchPage;
    }

    @Override
    protected Map<String, String> getHeader() {

        DmmConfigVO config = getConfig();
        Map<String, String> header = new HashMap<>();

        header.put("cookie", config.getCookie());
        return header;
    }


    @Override
    protected void getInfoEnd() {

    }

    @Override
    protected void getInfoStart(String body, String url) {

    }

    protected void setData(XXXSearchVo value) {
        xxxSearchVoThreadLocal.set(value);
    }

    @Override
    protected List<String> getTags(String body) {
        Document parse = Jsoup.parse(body);
        Elements nwList = parse.select(".nw");
        Set<String> tags = new HashSet<>();
        for (Element element : nwList) {
            if (StringUtils.contains(element.text(), "関連タグ") || StringUtils.contains(element.text(), "レーベル")) {
                Element parent = element.parent();
                if (parent == null) {
                    continue;
                }
                Elements tagElement = parent.select("td a");
//                Pattern compile = Pattern.compile("id=(.+?)\\/");
                List<String> strings = tagElement.stream().map(Element::text).toList();
                for (String string : strings) {
                    String[] split = StringUtils.split(string, "#");

                    for (String s : split) {
                        String trim = StringUtils.trim(s);
                        if (StringUtils.isEmpty(trim)) {
                            continue;
                        }
                        tags.add(trim);

                    }
                }
            }
        }
        return tags.stream().toList();
    }

    @Override
    protected String getId(String body, String url) {
        Pattern compileId = Pattern.compile("cid=(.+?)\\/");
        Matcher matcher = compileId.matcher(url);
        if (matcher.find()) {
            String id = matcher.group(1);
            return id;
        }
        return null;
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
                Pattern compile = Pattern.compile("id=(.+?)\\/");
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
                    //重新获取
                    String actorBody = HttpClientUtil.get("https://www.dmm.co.jp/mono/dvd/-/detail/performer/=/cid=%s".formatted(getId(body, url)), getHeader());
                    actorList = Jsoup.parse(actorBody).select("a").stream().map(v -> {
                        WebScraperActorVO webScraperActorVO = new WebScraperActorVO();
                        webScraperActorVO.setName(v.text());
                        Matcher href = compile.matcher(v.attr("href"));
                        if (href.find()) {
                            webScraperActorVO.setThirdId(href.group(1));
                        } else {
                            return null;
                        }
                        return webScraperActorVO;
                    }).filter(Objects::nonNull).collect(Collectors.toList());
                }
                return actorList;

            }

        }
        return new ArrayList<>();
    }


    @Override
    protected List<String> getThumbs(String body) {
        return new ArrayList<>();
    }

    @Override
    protected String getReleaseDate(String body) {
        Document parse = Jsoup.parse(body);
        Elements nwList = parse.select(".nw");
        for (Element element : nwList) {

            if (StringUtils.contains(element.text(), "発売日")
                    || StringUtils.contains(element.text(), "貸出開始")
                    || StringUtils.contains(element.text(), "配信開始日")
            ) {
                Element nextElementSibling = element.nextElementSibling();
                if (nextElementSibling == null) {
                    continue;
                }
                return nextElementSibling.text();
            }


        }
        return null;
    }

    @Override
    protected String getDirector(String body) {
        Document parse = Jsoup.parse(body);
        Elements nwList = parse.select(".nw");
        for (Element element : nwList) {
            if (StringUtils.contains(element.text(), "監督")) {
                Element parent = element.parent();
                if (parent == null) {
                    continue;
                }
                Elements actorElements = parent.select("td a");
                return actorElements.stream().map(Element::text).findAny().orElse(null);
            }

        }
        return null;
    }

    @Override
    protected Double getRate(String body) {
        Document parse = Jsoup.parse(body);
        try {
            Elements select = parse.select(".dcd-review__average strong");
            if (!select.isEmpty()) {
                return Double.parseDouble(select.get(0).text());
            }
        } catch (Exception e) {
            log.error("error is ", e);
        }

        Elements select = parse.select(".d-review__average strong");
        if (!select.isEmpty()) {
            try {
                return NumberUtils.toDouble(StringUtils.remove(select.text(), "点"));
            } catch (Exception e) {
                log.error("error is ", e);
                return null;
            }
        }

        return null;
    }

    @Override
    protected String getRuntime(String body) {
        Document parse = Jsoup.parse(body);
        Elements nwList = parse.select(".nw");
        for (Element element : nwList) {


            if (StringUtils.contains(element.text(), "収録時間")) {
                Element parent = element.parent();
                if (parent == null) {
                    continue;
                }
                Element e = parent.select("td").get(1);
                return StringUtils.remove(e.text(), "分");
            }

        }
        return null;
    }

    @Override
    protected String getStudio(String body) {
        Document parse = Jsoup.parse(body);
        Elements nwList = parse.select(".nw");
        for (Element element : nwList) {


            if (StringUtils.contains(element.text(), "メーカー")) {
                Element parent = element.parent();
                if (parent == null) {
                    continue;
                }
                Elements actorElements = parent.select("td a");
//                Pattern compile = Pattern.compile("id=(.+?)\\/");
                return actorElements.stream().map(Element::text).findAny().orElse(null);
            }
        }
        return null;
    }

    @Override
    protected String getSet(String body) {
        Document parse = Jsoup.parse(body);
        Elements nwList = parse.select(".nw");
        for (Element element : nwList) {


            if (StringUtils.contains(element.text(), "シリーズ")) {
                Element parent = element.parent();
                if (parent == null) {
                    continue;
                }
                Elements actorElements = parent.select("td a");
//                Pattern compile = Pattern.compile("id=(.+?)\\/");
                return actorElements.stream().map(Element::text).findAny().orElse(null);
            }

        }
        return null;
    }


    @Override
    protected String getOutline(String body) {
        Document parse = Jsoup.parse(body);
        return parse.select(".mg-b20 p.mg-b20").get(0).text();
    }

    @Override
    protected String getPosterImage(String body) {


//        Document parse = Jsoup.parse(body);
//        String src = parse.select("#sample-image1 img").attr("data-lazy");
//        if (StringUtils.isNotEmpty(src)) {
//            src = src.replaceAll("-1\\.jpg", "jp-1\\.jpg");
//        } else {
//            src = getBackgroundImage(body);
//            src = src.replaceAll("pl\\.jpg", "ps\\.jpg");
//        }
//
//
//        return src;

        return getBackgroundImage(body);

    }

    @Override
    protected String getBackgroundImage(String body) {


        Document parse = Jsoup.parse(body);
        String src = parse.select("#package-image1 img").attr("data-lazy");
//        if (StringUtils.isEmpty(src)) {
//             src = parse.select("#sample-video img").attr("src");
//        }

        if (src.contains("ps.jpg")) {
            src = src.replaceAll("ps\\.jpg", "pl\\.jpg");
        }

        if (StringUtils.isEmpty(src)) {

            Elements select = parse.select("#sample-video a[name='package-image']");
            if (!select.isEmpty()) {
                return select.attr("href");
            } else {
                return parse.select("#sample-video img").attr("src");
            }
        }
        return src;

    }

    @Override
    protected String getTitle(String body, String url) {
        Document parse = Jsoup.parse(body);
        return handleTitle(parse.select(".hreview #title").text());
    }


    @Override
    public WebScraperActorVO getActorDetail(String thirdId) {

//TODO   搜索     https://actress.dmm.co.jp/-/search/=/searchstr=%E9%AB%98%E7%BE%8E%E3%81%AF%E3%82%8B%E3%81%8B/

        WebScraperActorVO webScraperActorVO = new WebScraperActorVO();

        String body = HttpClientUtil.get(String.format("https://actress.dmm.co.jp/-/detail/=/actress_id=%s/", thirdId), getHeader());
        Document parse = Jsoup.parse(body);
        String headUrl = parse.select(".p-section-profile__image img").attr("src");
        webScraperActorVO.setUrl(headUrl);
        Elements select = parse.select(".p-list-profile .p-list-profile__heading");
        for (Element element : select) {
            if (StringUtils.contains(element.text(), "生年月")) {
                webScraperActorVO.setBirthday(StringUtils.trim(element.nextElementSibling().text()));
            }

            if (StringUtils.contains(element.text(), "星座")) {
                webScraperActorVO.setConstellation(StringUtils.trim(element.nextElementSibling().text()));
            }

            if (StringUtils.contains(element.text(), "血液型")) {
                webScraperActorVO.setBlood(StringUtils.trim(element.nextElementSibling().text()));
            }

            if (StringUtils.contains(element.text(), "出身地")) {
                webScraperActorVO.setPlaceOfBirth(StringUtils.trim(element.nextElementSibling().text()));
            }

            if (StringUtils.contains(element.text(), "サイズ")) {
                String val = StringUtils.trim(element.nextElementSibling().text());
                try {
                    Pattern compileH = Pattern.compile("T(\\d+?)cm");
                    Matcher matcher = compileH.matcher(val);
                    if (matcher.find()) {
                        webScraperActorVO.setHeight(Integer.parseInt(matcher.group(1)));
                    }
                } catch (Exception e) {
                    log.error("error is ", e);
                }
                try {
                    Pattern compileH = Pattern.compile("W(\\d+?)cm");
                    Matcher matcher = compileH.matcher(val);
                    if (matcher.find()) {
                        webScraperActorVO.setWaist(Integer.parseInt(matcher.group(1)));
                    }
                } catch (Exception e) {
                    log.error("error is ", e);
                }
                try {
                    Pattern compileH = Pattern.compile("H(\\d+?)cm");
                    Matcher matcher = compileH.matcher(val);
                    if (matcher.find()) {
                        webScraperActorVO.setHips(Integer.parseInt(matcher.group(1)));
                    }
                } catch (Exception e) {
                    log.error("error is ", e);
                }
                try {
                    Pattern compileH = Pattern.compile("B(\\d+?)cm");
                    Matcher matcher = compileH.matcher(val);
                    if (matcher.find()) {
                        webScraperActorVO.setBust(Integer.parseInt(matcher.group(1)));
                    }
                } catch (Exception e) {
                    log.error("error is ", e);
                }

                try {
                    Pattern compileH = Pattern.compile("(\\w)カップ");
                    Matcher matcher = compileH.matcher(val);
                    if (matcher.find()) {
                        webScraperActorVO.setCup(matcher.group(1));
                    }
                } catch (Exception e) {
                    log.error("error is ", e);
                }
            }


            if (StringUtils.contains(element.text(), "趣味")) {
                webScraperActorVO.setHobby(StringUtils.trim(element.nextElementSibling().text()));
            }


        }


        return webScraperActorVO;

    }


}
