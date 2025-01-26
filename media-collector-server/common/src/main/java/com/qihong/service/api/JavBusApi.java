package com.qihong.service.api;

import com.qihong.model.constant.SystemKeyEnum;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.ConfigVo;
import com.qihong.model.vo.search.javlibrary.XXXSearchVo;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.service.JavMooScraperService;
import com.qihong.utils.HttpClientUtil;
import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class JavBusApi extends AbstractWebMovieScraperApi {


    private JavMooScraperService.JavMooConfigVO getConfig() {
        ConfigVo config = configService.getValue(SystemKeyEnum.SYSTEM_SCRAPER.section, "javbus");
        if (config == null || StringUtils.isEmpty(config.getValue())) {
            throw new RuntimeException("请先配置javbus");
        }

        return JsonUtils.parse(config.getValue(), JavMooScraperService.JavMooConfigVO.class);
    }


    @Override
    protected String getSearchPageUrl(String query, Integer page) {
        JavMooScraperService.JavMooConfigVO config = getConfig();
        return String.format(config.getUrl() + "/search/%s/%s", query, page);
    }


    @Override
    protected SearchPage<XXXSearchVo> searchPageToList(String body, String searchUrl) {
        JavMooScraperService.JavMooConfigVO config = getConfig();
        SearchPage<XXXSearchVo> searchPage = new SearchPage<>();
        List<XXXSearchVo> xxxSearchVoList = new ArrayList<>();


        Document document = Jsoup.parse(body);
        Elements movieListSelect = document.select("#waterfall .item .movie-box");
        for (Element element : movieListSelect) {
            XXXSearchVo xxxSearchVo = new XXXSearchVo();
            String url = element.attr("href");
            Elements select = element.select(".photo-frame img");
            String posterImgPath = select.attr("src");
            String title = select.text();

            String id = url;
            Elements select1 = element.select(".photo-info .item-tag date");
            String date = select1.get(1).text();
            try {
                xxxSearchVo.setUrl(URI.create(config.getUrl()).resolve(url).toString());
            } catch (Exception e) {
                log.error("error is ", e);
                xxxSearchVo.setUrl(url);
            }
            xxxSearchVo.setPosterUrl(posterImgPath);
            //TODO 合集
            xxxSearchVo.setId(id);
            xxxSearchVo.setPlot(title);
            xxxSearchVo.setTitle(id + " " + title);
            xxxSearchVo.setReleaseDate(date);
            xxxSearchVo.setScraperType(getScraperType());
            xxxSearchVoList.add(xxxSearchVo);
        }


        searchPage.setResults(xxxSearchVoList);
        return searchPage;
    }

    @Override
    public MovieScraperTypeEnum getScraperType() {
        return MovieScraperTypeEnum.JAVMOO;
    }

    @Override
    protected String getDetailUrl(String url) {
        return url;
    }

    @Override
    protected void getInfoEnd() {

    }

    @Override
    protected void getInfoStart(String body, String url) {

    }

    @Override
    protected List<String> getTags(String body) {

        throw new RuntimeException("暂未实现");
//        Matcher matcher = getTagsPattern.matcher(body);
//        List<String> tags = new ArrayList<>();
//        while (matcher.find()) {
//            tags.add(matcher.group(1));
//        }
//        return tags;
    }

    @Override
    protected List<String> getGenres(String body) {
        throw new RuntimeException("暂未实现");
    }

    @Override
    protected String getId(String body, String url) {

        throw new RuntimeException("暂未实现");
//        Matcher matcher = getIdPattern.matcher(body);
//        if (matcher.find()) {
//            return matcher.group(1);
//        }
//        return "";
    }

    @Override
    protected List<WebScraperActorVO> getActors(String body, String url) {

        throw new RuntimeException("暂未实现");
//        List<WebScraperActorVO> actors = new ArrayList<>();
//        Matcher matcher = getActorsPattern.matcher(body);
//        while (matcher.find()) {
//            WebScraperActorVO webScraperActorVO = new WebScraperActorVO();
//            String group = matcher.group(0);
//            Document parse = Jsoup.parse(group);
//            String imageUrl = parse.select("img").attr("src");
//            webScraperActorVO.setUrl(imageUrl);
//            webScraperActorVO.setName(matcher.group(1));
//            webScraperActorVO.setOriginalName(webScraperActorVO.getName());
//
//            //获取第三方id
//            String starHref = parse.select(".avatar-box").attr("href");
//            webScraperActorVO.setThirdId(getStarId(starHref));
//
//            actors.add(webScraperActorVO);
//        }
//        return actors;
    }

    private static String getStarId(String starHref) {
        if (StringUtils.isEmpty(starHref)) {
            return null;
        }
        if (!StringUtils.contains(starHref, "/")) {

            return starHref;
        }

        return StringUtils.substring(starHref, StringUtils.lastIndexOf(starHref, "/") + 1);
    }

    @Override
    protected List<String> getThumbs(String body) {

        throw new RuntimeException("暂未实现");
//        Matcher matcher = getThumbsPattern.matcher(body);
//        String thumbsArea = "";
//        while (matcher.find()) {
//            thumbsArea = matcher.group(1);
//        }
//        matcher = getThumbPattern.matcher(thumbsArea);
//        List<String> thumbs = new ArrayList<>();
//        while (matcher.find()) {
//            thumbs.add(matcher.group(1));
//        }
//        return thumbs;
    }

    @Override
    protected String getReleaseDate(String body) {

        throw new RuntimeException("暂未实现");
//        Matcher matcher = getReleaseDatePattern.matcher(body);
//        if (matcher.find()) {
//            return matcher.group(1);
//        }
//        return "";
    }

    @Override
    protected String getDirector(String body) {
        throw new RuntimeException("暂未实现");

//        Matcher matcher = getDirectorPattern.matcher(body);
//        if (matcher.find()) {
//            return matcher.group(1);
//        }
//        return "";
    }

    @Override
    protected String getRuntime(String body) {
        throw new RuntimeException("暂未实现");
//        Matcher matcher = getRuntimePattern.matcher(body);
//        if (matcher.find()) {
//            return matcher.group(1);
//        }
//        return "";
    }

    @Override
    protected String getStudio(String body) {
        throw new RuntimeException("暂未实现");
//        Matcher matcher = getStudioPattern.matcher(body);
//        if (matcher.find()) {
//            return matcher.group(1);
//        }
//        return "";
    }

    @Override
    protected String getSet(String body) {
        throw new RuntimeException("暂未实现");
//        Matcher matcher = getSetPattern.matcher(body);
//        if (matcher.find()) {
//            return matcher.group(1);
//        }
//        return "";
    }

    @Override
    protected String getTitle(String body, String url) {
        throw new RuntimeException("暂未实现");
//        Matcher matcher = getTitlePattern.matcher(body);
//        if (matcher.find()) {
//            return matcher.group(1);
//        }
//        return "";
    }

    @Override
    protected String getPosterImage(String body) {
        throw new RuntimeException("暂未实现");
//        Matcher matcher = getJacketImagePattern.matcher(body);
//        if (matcher.find()) {
//            return matcher.group(1);
//        }
//        return "";
    }

    @Override
    protected String getBackgroundImage(String body) {
        throw new RuntimeException("暂未实现");
    }

    @Override
    public WebScraperActorVO getActorDetail(String id) {

        WebScraperActorVO webScraperActorVO = new WebScraperActorVO();
        String url = String.format(getConfig().getUrl() + "/star/%s", id);

        String body = HttpClientUtil.get(url, getHeader());

        Document document = Jsoup.parse(body);
        Elements select = document.select(".avatar-box .photo-info p");

        for (Element element : select) {

            String html = element.html();
            try {
                if (StringUtils.contains(html, "生日")) {
                    webScraperActorVO.setBirthday(StringUtils.trim(StringUtils.remove(html, "生日: ")));
                }
                if (StringUtils.contains(html, "身高")) {
                    webScraperActorVO.setHeight(Integer.parseInt(StringUtils.trim(html.replaceAll("身高: ", "").replace("cm", ""))));
                }
                if (StringUtils.contains(html, "罩杯")) {
                    webScraperActorVO.setCup(StringUtils.trim(html.replaceAll("罩杯: ", "")));
                }
                if (StringUtils.contains(html, "胸围")) {
                    webScraperActorVO.setBust(Integer.parseInt(StringUtils.trim(html.replaceAll("胸围: ", "").replace("cm", ""))));
                }
                if (StringUtils.contains(html, "腰围")) {
                    webScraperActorVO.setWaist(Integer.parseInt(StringUtils.trim(html.replaceAll("腰围: ", "").replace("cm", ""))));
                }
                if (StringUtils.contains(html, "臀围")) {
                    webScraperActorVO.setHips(Integer.parseInt(StringUtils.trim(html.replaceAll("臀围: ", "").replace("cm", ""))));
                }
                if (StringUtils.contains(html, "出生地")) {
                    webScraperActorVO.setPlaceOfBirth(StringUtils.trim(html.replaceAll("出生地: ", "")));
                }
                if (StringUtils.contains(html, "爱好")) {
                    webScraperActorVO.setHobby(StringUtils.trim(html.replaceAll("爱好: ", "")));
                }
            } catch (Exception e) {
                log.error("error  is", e);
            }
        }

        return webScraperActorVO;

    }
}
