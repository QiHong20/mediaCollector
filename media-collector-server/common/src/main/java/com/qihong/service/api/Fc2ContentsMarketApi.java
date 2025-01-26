package com.qihong.service.api;

import com.qihong.model.constant.SystemKeyEnum;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.ConfigVo;
import com.qihong.model.vo.Fc2ContentsMarketConfigVO;
import com.qihong.model.vo.search.javlibrary.XXXSearchVo;
import com.qihong.model.vo.search.tmdb.SearchPage;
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

@Service
@Slf4j
public class Fc2ContentsMarketApi extends AbstractWebMovieScraperApi {

    private Fc2ContentsMarketConfigVO getConfig() {
        ConfigVo config = configService.getValue(SystemKeyEnum.SYSTEM_SCRAPER.section, "fc2ContentsMarket");
        if (config == null || StringUtils.isEmpty(config.getValue())) {
            throw new RuntimeException("请先配置fc2ContentsMarket");
        }

        return JsonUtils.parse(config.getValue(), Fc2ContentsMarketConfigVO.class);
    }


    @Override
    protected String getSearchPageUrl(String query, Integer page) {
        String url = getConfig().getUrl() + "/article/" + query + "/";
        log.info("search url is {}", url);
        return url;
    }


    private String getIdFromUrl(String detailUrl) {
        Pattern getTitle = Pattern.compile(".+?(\\d+).+?", Pattern.DOTALL);
        Matcher matcher = getTitle.matcher(detailUrl);

        if (matcher.find()) {
            return StringUtils.trim(matcher.group(1));
        }
        return detailUrl;
    }

    private String getFc2Title(String title, String id) {
        return id + " " + title;
    }

    @Override
    protected SearchPage<XXXSearchVo> searchPageToList(String body, String searchUrl) {
        SearchPage<XXXSearchVo> searchPage = new SearchPage<>();
        List<XXXSearchVo> xxxSearchVoList = new ArrayList<>();

        if (Jsoup.parse(body).select(".items_article_headerInfo").size() > 0) {
            XXXSearchVo xxxSearchVo = new XXXSearchVo();
            xxxSearchVo.setPosterUrl(getPosterImage(body));
            String idFromUrl = getIdFromUrl(searchUrl);
            xxxSearchVo.setId(idFromUrl);
            xxxSearchVo.setUrl(idFromUrl);
            xxxSearchVo.setPlot(getTitle(body, searchUrl));
            xxxSearchVo.setTitle(getTitle(body, searchUrl));
            xxxSearchVo.setReleaseDate(getReleaseDate(body));
            xxxSearchVo.setScraperType(getScraperType());
            xxxSearchVoList.add(xxxSearchVo);


        }
        searchPage.setResults(xxxSearchVoList);
        return searchPage;
    }

    @Override
    public MovieScraperTypeEnum getScraperType() {
        return MovieScraperTypeEnum.Fc2ContentsMarket;
    }

    @Override
    protected String getDetailUrl(String url) {
        return getConfig().getUrl() + "/article/" + url + "/";
    }

    @Override
    protected void getInfoEnd() {

    }

    @Override
    protected void getInfoStart(String body, String url) {

    }

    @Override
    protected List<String> getTags(String body) {
        Document document = Jsoup.parse(body);
        Elements tag = document.select(".tag");
        return tag.stream().map(Element::text).toList();
    }

    @Override
    protected List<String> getGenres(String body) {
        return new ArrayList<>();
    }


    @Override
    protected String getId(String body, String url) {
        Pattern getTitle = Pattern.compile("(FC2-PPV-\\d+)", Pattern.DOTALL);
        String title = Jsoup.parse(body).select("title").text();
        Matcher matcher = getTitle.matcher(title);

        if (matcher.find()) {
            return StringUtils.trim(matcher.group(1));
        }

        throw new RuntimeException("未找到id");
    }

    @Override
    protected List<WebScraperActorVO> getActors(String body, String url) {
        return new ArrayList<>();
    }

    @Override
    protected List<String> getThumbs(String body) {
        return new ArrayList<>();
    }

    @Override
    protected String getReleaseDate(String body) {
        Document document = Jsoup.parse(body);
        Elements tag = document.select(".items_article_Releasedate");
        try {
            String[] split = StringUtils.split(tag.text(), ":");
            return StringUtils.trim(split[1]);
        } catch (Exception e) {
            return tag.text();
        }

    }

    @Override
    protected Double getRate(String body) {
        Document document = Jsoup.parse(body);
        Elements select = document.select(".items_article_headerInfo .items_article_Star1");
        if (select.size() > 0) {
            return 1d;
        }
        select = document.select(".items_article_headerInfo .items_article_Star2");
        if (select.size() > 0) {
            return 2d;
        }
        select = document.select(".items_article_headerInfo .items_article_Star3");
        if (select.size() > 0) {
            return 3d;
        }
        select = document.select(".items_article_headerInfo .items_article_Star4");
        if (select.size() > 0) {
            return 4d;
        }
        select = document.select(".items_article_headerInfo .items_article_Star5");
        if (select.size() > 0) {
            return 5d;
        }
        return null;
    }

    @Override
    protected String getDirector(String body) {
        return "";
    }

    @Override
    protected String getRuntime(String body) {
        return "";
    }

    @Override
    protected String getStudio(String body) {
        return "";
    }

    @Override
    protected String getSet(String body) {
        return "";
    }

    @Override
    protected String getTitle(String body, String url) {
        Document document = Jsoup.parse(body);
        Element element = document.select(".items_article_headerInfo h3").get(0);

        String normalTitle = getNormalTitle(element.text());
        return getFc2Title(normalTitle, getId(body, url));
    }

    private String getNormalTitle(String text) {
        Pattern getTitle = Pattern.compile("^(.+?まで限定\\d+→\\d+)(.+)$", Pattern.DOTALL);
        Matcher matcher = getTitle.matcher(text);

        if (matcher.find()) {
            return StringUtils.trim(matcher.group(2));
        }

        return StringUtils.trim(text);
    }


    @Override
    protected String getPosterImage(String body) {

        Document document = Jsoup.parse(body);
        Elements tag = document.select(".items_article_MainitemThumb img");

        String src = tag.attr("src");

        URI resolve = URI.create(getConfig().getUrl()).resolve(src);
        return resolve.toString();
    }

    @Override
    protected String getBackgroundImage(String body) {
        Document document = Jsoup.parse(body);
        Elements tag = document.select(".items_article_MainitemThumb img");

        String src = tag.attr("src");

        URI resolve = URI.create(getConfig().getUrl()).resolve(src);
        return resolve.toString();
    }

    @Override
    public WebScraperActorVO getActorDetail(String thirdId) {
        throw new RuntimeException("暂未实现");
    }
}
