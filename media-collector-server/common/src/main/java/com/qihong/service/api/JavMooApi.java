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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
public class JavMooApi extends AbstractWebMovieScraperApi {
    private static final Pattern getTagsPattern = Pattern.compile("<span class=\"genre\"><a href=\".+?\">(.+?)</a></span>", Pattern.DOTALL);
    private static final Pattern getIdPattern = Pattern.compile("<p><span class=\"header\">识别码:</span> <span style=\".+?\">(.+?)</span></p>", Pattern.DOTALL);
    private static final Pattern getActorsPattern = Pattern.compile("<a class=\"avatar-box\" href=\".+?\">.+?<span>(.+?)</span>", Pattern.DOTALL);
    private static final Pattern getThumbsPattern = Pattern.compile("<h4>样品图像</h4>(.+?)<h4>推荐</h4>", Pattern.DOTALL);
    private static final Pattern getThumbPattern = Pattern.compile("<div class=\"photo-frame\">.+?<img src=\"(.+?)\">", Pattern.DOTALL);
    private static final Pattern getReleaseDatePattern = Pattern.compile("<p><span class=\"header\">发行时间:</span> (.+?)</p>", Pattern.DOTALL);
    private static final Pattern getDirectorPattern = Pattern.compile("<p><span class=\"header\">导演:</span> <a href=\".+?\">(.+?)</a></p>", Pattern.DOTALL);
    private static final Pattern getRuntimePattern = Pattern.compile("<p><span class=\"header\">长度:</span> (.+?)分钟</p>", Pattern.DOTALL);
    private static final Pattern getStudioPattern = Pattern.compile("<p class=\"header\">制作商: </p>.+?<p><a href=\".+?\">(.+?)</a></p>", Pattern.DOTALL);
    private static final Pattern getSetPattern = Pattern.compile("<p class=\"header\">系列:</p>.+?<p><a href=\".+?\">(.+?)</a></p>.+?", Pattern.DOTALL);
    private static final Pattern getTitlePattern = Pattern.compile("<div class=\"container\">.+?<h3>(.+?)</h3>.+?", Pattern.DOTALL);
    private static final Pattern getJacketImagePattern = Pattern.compile("<div class=\"container\">.+?<a class=\"bigImage\" href=\"(.+?)\" title=\".+?\">", Pattern.DOTALL);


    private JavMooScraperService.JavMooConfigVO getConfig() {
        ConfigVo config = configService.getValue(SystemKeyEnum.SYSTEM_SCRAPER.section, "javmoo");
        if (config == null || StringUtils.isEmpty(config.getValue())) {
            throw new RuntimeException("请先配置javmoo");
        }

        return JsonUtils.parse(config.getValue(), JavMooScraperService.JavMooConfigVO.class);
    }


    @Override
    protected String getSearchPageUrl(String query, Integer page) {
        JavMooScraperService.JavMooConfigVO config = getConfig();
        return String.format(config.getUrl() + "/cn/search/%s/page/%s", query, page);
    }


    @Override
    protected SearchPage<XXXSearchVo> searchPageToList(String body, String searchUrl) {
        JavMooScraperService.JavMooConfigVO config = getConfig();
        SearchPage<XXXSearchVo> searchPage = new SearchPage<>();
        List<XXXSearchVo> xxxSearchVoList = new ArrayList<>();
        Pattern p = Pattern.compile("<a class=\"movie-box\" href=\"(.+?)\">.+?" +
                "<img src=\"(.+?)\" title=\"(.+?)\">.+?" +
                "<span>.+?<br><date>(.+?)</date> / <date>(.*?)</date></span>", Pattern.DOTALL);
        Matcher matcher = p.matcher(body);
        while (matcher.find()) {
            XXXSearchVo xxxSearchVo = new XXXSearchVo();
            String url = matcher.group(1);
            String posterImgPath = matcher.group(2);
            String title = matcher.group(3);
            String id = matcher.group(4);
            String date = matcher.group(5);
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

        Matcher matcher = getTagsPattern.matcher(body);
        List<String> tags = new ArrayList<>();
        while (matcher.find()) {
            tags.add(matcher.group(1));
        }
        return tags;
    }

    @Override
    protected List<String> getGenres(String body) {
        return null;
    }

    @Override
    protected String getId(String body, String url) {
        Matcher matcher = getIdPattern.matcher(body);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "";
    }

    @Override
    protected List<WebScraperActorVO> getActors(String body, String url) {
        List<WebScraperActorVO> actors = new ArrayList<>();
        Matcher matcher = getActorsPattern.matcher(body);
        while (matcher.find()) {
            WebScraperActorVO webScraperActorVO = new WebScraperActorVO();
            String group = matcher.group(0);
            Document parse = Jsoup.parse(group);
            String imageUrl = parse.select("img").attr("src");
            webScraperActorVO.setUrl(imageUrl);
            webScraperActorVO.setName(matcher.group(1));
            webScraperActorVO.setOriginalName(webScraperActorVO.getName());

            //获取第三方id
            String starHref = parse.select(".avatar-box").attr("href");
            webScraperActorVO.setThirdId(getStarId(starHref));

            actors.add(webScraperActorVO);
        }
        return actors;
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
        Matcher matcher = getThumbsPattern.matcher(body);
        String thumbsArea = "";
        while (matcher.find()) {
            thumbsArea = matcher.group(1);
        }
        matcher = getThumbPattern.matcher(thumbsArea);
        List<String> thumbs = new ArrayList<>();
        while (matcher.find()) {
            thumbs.add(matcher.group(1));
        }
        return thumbs;
    }

    @Override
    protected String getReleaseDate(String body) {
        Matcher matcher = getReleaseDatePattern.matcher(body);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "";
    }

    @Override
    protected String getDirector(String body) {
        Matcher matcher = getDirectorPattern.matcher(body);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "";
    }

    @Override
    protected String getRuntime(String body) {
        Matcher matcher = getRuntimePattern.matcher(body);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "";
    }

    @Override
    protected String getStudio(String body) {
        Matcher matcher = getStudioPattern.matcher(body);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "";
    }

    @Override
    protected String getSet(String body) {
        Matcher matcher = getSetPattern.matcher(body);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "";
    }

    @Override
    protected String getTitle(String body, String url) {
        Matcher matcher = getTitlePattern.matcher(body);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "";
    }

    @Override
    protected String getPosterImage(String body) {
        Matcher matcher = getJacketImagePattern.matcher(body);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "";
    }

    @Override
    protected String getBackgroundImage(String body) {
        Matcher matcher = getJacketImagePattern.matcher(body);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "";
    }

    @Override
    public WebScraperActorVO getActorDetail(String thirdId) {

        WebScraperActorVO webScraperActorVO = new WebScraperActorVO();
        String url = String.format(getConfig().getUrl() + "/cn/star/%s", thirdId);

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
