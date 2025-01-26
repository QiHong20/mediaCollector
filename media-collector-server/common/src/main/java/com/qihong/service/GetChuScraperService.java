package com.qihong.service;

import com.google.common.collect.Lists;
import com.qihong.model.constant.SystemKeyEnum;
import com.qihong.model.entity.Collections;
import com.qihong.model.entity.*;
import com.qihong.model.enums.MovieScraperTypeEnum;
import com.qihong.model.vo.ConfigVo;
import com.qihong.model.vo.MovieScraperMeta;
import com.qihong.model.vo.search.base.BaseMovieSearchVo;
import com.qihong.model.vo.search.javlibrary.XXXSearchVo;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.service.api.WebScraperActorVO;
import com.qihong.utils.DateUtils;
import com.qihong.utils.HttpClientUtil;
import com.qihong.utils.JsonUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.io.File;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
public class GetChuScraperService extends MovieScraperService {

    @Data
    public static class ScraperData {
        private MovieScraperMeta movieScraperMeta;
        private XXXSearchVo detail;
        private Movie movie;
        private String url;
    }


    @Data
    public static class GetchuConfigVO {
        private String url;

        private String cookie;
    }


    private GetchuConfigVO getConfig() {
        ConfigVo config = configService.getValue(SystemKeyEnum.SYSTEM_SCRAPER.section, "getchu");
        if (config == null || StringUtils.isEmpty(config.getValue())) {
            throw new RuntimeException("请先配置getchu");
        }

        return JsonUtils.parse(config.getValue(), GetchuConfigVO.class);
    }

    private String getIdByPosterUrl(String url) {
        URI uri = URI.create(url);
        File file = new File(uri.getPath());
        return file.getParentFile().getName();
    }

    private String getSearchYear(String text) {
        if (StringUtils.isEmpty(text) || !StringUtils.contains(text, "発売日")) {
            return null;
        }
        Pattern getYearPattern = Pattern.compile("発売日：(.+?)\s", Pattern.DOTALL);
        Matcher matcher = getYearPattern.matcher(text);
        while (matcher.find()) {

            return matcher.group(1);
        }
        return null;
    }

    protected String getSearchPageUrl(String query, Integer page) {

//        return String.format(apiUrl + "/php/search.phtml?search_keyword=%s&list_count=30&sort=sales&sort2=down&search_title=&search_brand=&search_person=&search_jan=&search_isbn=&genre=all&start_date=&end_date=&age=&list_type=list&search=1&pageID=%s", URLEncoder.encode(query, Charset.forName("EUC-JP")), page);

//        return String.format(apiUrl + "/php/search.phtml?search_keyword=%s&list_count=30&sort=sales&sort2=down&search_title=&search_brand=&search_person=&search_jan=&search_isbn=&genre=anime_dvd&start_date=&end_date=&age=&list_type=list&pageID=%s", URLEncoder.encode(query, Charset.forName("EUC-JP")), page);
        GetchuConfigVO config = getConfig();
        http:
//www.getchu.com
//        return String.format(config.getUrl() + "/php/search.phtml?search_keyword=&list_count=30&sort=sales&sort2=down&search_title=%s&search_brand=&search_person=&search_jan=&search_isbn=&genre=anime_dvd&start_date=&end_date=&age=&list_type=list&search=search&pageID=%s", URLEncoder.encode(query, Charset.forName("EUC-JP")), page);
        return String.format(config.getUrl() + "/php/nsearch.phtml?genre=all&search_keyword=%s&check_key_dtl=1&submit=&pageID=%s", URLEncoder.encode(query, Charset.forName("EUC-JP")), page);
    }

    private Map<String, String> getHeader() {

        GetchuConfigVO config = getConfig();

        Map<String, String> header = new HashMap<>();
        header.put("cookie", config.getCookie());
        return header;
    }

    @Override
    String getOriginalTitle() {
        XXXSearchVo detail = getDetail();
        return detail.getTitle();
    }

    @Override
    String getOriginalLanguage() {
        return "ja";
    }

    private SearchPage<XXXSearchVo> searchPageToList(String body) {
        SearchPage<XXXSearchVo> searchPage = new SearchPage<>();
        List<XXXSearchVo> xxxSearchVoList = new ArrayList<>();
        Document document = Jsoup.parse(body);
        URI oriUri = URI.create(getSearchPageUrl("", 1));
        Elements itemList = document.select(".display li");
        for (Element element : itemList) {
            XXXSearchVo xxxSearchVo = new XXXSearchVo();
            String url = oriUri.resolve(element.select("a").get(0).attr("href")).toString();

            String posterImgPath = element.select("img").get(0).attr("data-original");
            posterImgPath = posterImgPath.replaceAll("_ss", "");
            String title = element.select("a.blueb").get(0).text();
            String date = element.select("table tr").get(1).text();
            try {
                xxxSearchVo.setUrl(url);
            } catch (Exception e) {
                log.error("error is ", e);
                xxxSearchVo.setUrl(url);
            }
            xxxSearchVo.setPosterUrl(posterImgPath);
            xxxSearchVo.setId(url);
            xxxSearchVo.setPlot(title);
            xxxSearchVo.setTitle(title);
            xxxSearchVo.setReleaseDate(this.getSearchYear(date));
            xxxSearchVo.setScraperType(MovieScraperTypeEnum.Getchu);
            xxxSearchVoList.add(xxxSearchVo);
        }

        searchPage.setResults(xxxSearchVoList);
        return searchPage;
    }


    protected ThreadLocal<ScraperData> threadLocal = new ThreadLocal<>();

    private void clear() {
        threadLocal.remove();
    }

    @Override
    public byte[] getPosterImgBytes(String url) {
        GetchuConfigVO config = getConfig();
        Map<String, String> header = getHeader();

        header.put("referer", config.getUrl() + "/soft.phtml?id=" + getIdByPosterUrl(url));
        try {
            return HttpClientUtil.getBytes(url, header);
        } catch (Exception e) {
            log.error("url is {}", url);
            throw e;
        }
    }

    @Override
    public SearchPage<? extends BaseMovieSearchVo> searchHandle(String keyword, Integer page) {
        String body = HttpClientUtil.get(getSearchPageUrl(keyword, page), getHeader());
        SearchPage<XXXSearchVo> xxxSearchVoSearchPage = this.searchPageToList(body);
        xxxSearchVoSearchPage.setQuery(keyword);
        return xxxSearchVoSearchPage;
    }

    @Override
    List<Tag> getTagList() {
        XXXSearchVo detail = getDetail();
        return detail.getTags()
                .stream()
                .filter(StringUtils::isNoneEmpty)
                .map(Tag::from)
                .peek(v -> v.setScraperType(getScraperType().getType()))
                .peek(tagService::checkDb)
                .collect(Collectors.toList());

    }

    @Override
    List<Actor> getProducerList() {
        return Lists.newArrayList(getDetail().getDirector())
                .stream()
                .filter(StringUtils::isNoneEmpty)
                .map(Actor::from)
                .peek(v -> v.setScraperType(getScraperType().getType()))
                .peek(actorService::checkDb)
                .collect(Collectors.toList());
    }

    @Override
    List<Studio> getStudioList() {
        return Lists.newArrayList(getDetail().getStudio()).stream()
                .filter(StringUtils::isNoneEmpty)
                .map(Studio::from)
                .peek(v -> v.setScraperType(getScraperType().getType()))
                .peek(studioService::checkDb)
                .collect(Collectors.toList());
    }

    @Override
    List<Genre> getGenreList() {
        return getDetail().getGenres().stream()
                .filter(StringUtils::isNoneEmpty)
                .map(Genre::from)
                .peek(v -> v.setScraperType(getScraperType().getType()))
                .peek(genreService::checkDb).collect(Collectors.toList());
    }

    @Override
    List<Actor> getActorList() {
        return getDetail().getActors().stream()
                .filter(Objects::nonNull)
                .map(Actor::from)
                .peek(v -> v.setScraperType(getScraperType().getType()))
                .peek(actorService::checkDb).collect(Collectors.toList());
    }

    @Override
    List<Collections> getCollectionList(Integer libraryId) {
        return Lists.newArrayList(getDetail().getSet())
                .stream()
                .filter(StringUtils::isNoneEmpty)
                .map(v -> Collections.from(v, libraryId))
                .peek(v -> v.setType(1))
                .peek(collectionService::checkDb)
                .collect(Collectors.toList());
    }

    @Override
    public MovieScraperTypeEnum getScraperType() {
        return MovieScraperTypeEnum.Getchu;
    }

    @Override
    String getMatchedId() {
        return get().getMovieScraperMeta().getTarget();
    }

    @Override
    protected String getPlot() {
        return get().getDetail().getPlot();
    }

    @Override
    protected String getOutline() {
        return get().getDetail().getOutline();
    }

    private ScraperData get() {
        return threadLocal.get();
    }

    private XXXSearchVo getDetail() {
        return get().getDetail();
    }

    @Override
    void scraperStart(Movie movie, MovieScraperMeta movieScraperMeta) {
        ScraperData value = new ScraperData();
        value.setUrl(movieScraperMeta.getTarget());
        threadLocal.set(value);
        XXXSearchVo detail = getMovieDetail(movieScraperMeta.getTarget());

        String id = queryToMap(URI.create(movieScraperMeta.getTarget()).getQuery()).get("id");

        movie.setGechuId(Integer.parseInt(id));


        value.setDetail(detail);
        value.setMovie(movie);
        value.setMovieScraperMeta(movieScraperMeta);

    }

    public static void main(String[] args) {
        URI uri = URI.create("http://www.getchu.com/soft.phtml?id=14505");
        System.out.println(queryToMap(uri.getQuery()));


    }

    private static Map<String, String> queryToMap(String query) {
        Map<String, String> map = new HashMap<>();
        String[] split = StringUtils.split(query, "&");

        if (split == null) {
            return map;
        }
        for (String item : split) {

            String[] keyvalue = StringUtils.split(item, "=");

            if (keyvalue == null) {
                continue;
            }

            if (StringUtils.isEmpty(keyvalue[0]) || ArrayUtils.getLength(keyvalue) < 2) {
                continue;
            }


            map.put(keyvalue[0], keyvalue[1]);

        }

        return map;


    }

    /**
     * 获取影片详情
     *
     * @param url url
     */
    public XXXSearchVo getMovieDetail(String url) {
        XXXSearchVo xxxSearchVo = new XXXSearchVo();
        String body = HttpClientUtil.get(url, getHeader());
        Document document = Jsoup.parse(body);
        xxxSearchVo.setReleaseDate(this.getReleaseDate(document));
        xxxSearchVo.setId(this.getId(document));
        xxxSearchVo.setTitle(this.getTitle(document));
        xxxSearchVo.setPlot(this.getOverview(document));
        xxxSearchVo.setOutline(this._getOutline(document));
        xxxSearchVo.setOriginalTitle(this.getTitle(document));
        xxxSearchVo.setStudio(this._getStudio(document));
        xxxSearchVo.setBackgroundUrl(this.getPosterImage(document));
        xxxSearchVo.setActors(this._getActorList(document));
        xxxSearchVo.setTags(this._getTagList(document));
        return xxxSearchVo;
    }

    private List<String> _getTagList(Document document) {
        Elements elements = document.select("#soft_table tr").get(1).select("table tbody tr");
        List<String> tagList = new ArrayList<>();
        for (Element element : elements) {
            if (StringUtils.contains(element.text(), "サブジャンル")) {
                String tags = element.select("td").get(1).text();
                String[] split = StringUtils.split(tags, "、");

                if (split != null) {
                    for (String ttag : split) {
                        tagList.add(ttag.replaceAll("\\[一覧\\]", ""));
                    }
                }
            }
            if (StringUtils.contains(element.text(), "カテゴリ")) {
                String tags = element.select("td").get(1).text();
                String[] split = StringUtils.split(tags, "、");

                if (split != null) {
                    for (String ttag : split) {
                        tagList.add(ttag.replaceAll("\\[一覧\\]", ""));
                    }
                }
            }


        }
        return tagList;
    }

    @Override
    String getTitle() {
        XXXSearchVo detail = getDetail();
        return detail.getTitle();
    }

    @Override
    String getRelease() {
        XXXSearchVo detail = getDetail();
        return detail.getReleaseDate();
    }

    @Override
    void fillMovieCustomProperty(Movie movie) {
        XXXSearchVo detail = getDetail();
        if (!StringUtils.isEmpty(detail.getRuntime())) {
            movie.setRuntime(Integer.parseInt(detail.getRuntime()));
        }
        movie.setVideoId(detail.getId());
        movie.setOriginalTitle(detail.getOriginalTitle());

        movie.setOutline(detail.getOutline());
        try {
            movie.setYear(DateUtils.format(DateUtils.parse(detail.getReleaseDate(), "yyyy/MM/dd"), "yyyy"));
        } catch (Exception e) {
            log.error("日期转换失败,value:{}", detail.getReleaseDate(), e);
            movie.setYear("unknown");
        }
        movie.setSortTitle(detail.getTitle());
        movie.setMatched(1);
    }

    @Override
    String getPosterUrl() {
        return getDetail().getBackgroundUrl();
    }

    @Override
    void scraperEnd() {
        clear();
    }


    private String getId(Document document) {
        Elements elements = document.select("#soft_table tr").get(1).select("table tbody tr");

        for (Element element : elements) {
            if (StringUtils.contains(element.text(), "品番")) {
                return element.select("td").get(1).text();
            }
        }
        return "0";
    }

    private String getReleaseDate(Document document) {
        Elements elements = document.select("#soft_table tr").get(1).select("table tbody tr");

        for (Element element : elements) {
            if (StringUtils.contains(element.text(), "発売日")) {
                return element.select("td").get(1).text();
            }
        }
        return "0";
    }

    private String getTitle(Document document) {
        return document.select("#soft-title").first().ownText();
    }

    private String getPosterImage(Document document) {
        String href = document.select("#soft_table a").get(0).attr("href");
        return URI.create(get().getUrl()).resolve(href).toString();
    }

    private String getOverview(Document document) {

        Elements areaList = document.select(".tabletitle");
        for (Element element : areaList) {
            if (StringUtils.contains(element.text(), "ストーリー")) {
                Element next = element.nextElementSibling();
                if (next == null) {
                    continue;
                }
                next.select("br").append("\\n");
                next.select("p").prepend("\\n\\n");
                return next.text().replaceAll("\\\\n", "\n");
            }
        }

        return null;
    }

    private String _getOutline(Document document) {
        Elements areaList = document.select(".tabletitle");
        for (Element element : areaList) {
            if (StringUtils.contains(element.text(), "商品紹介")) {
                Element next = element.nextElementSibling();
                if (next == null) {
                    continue;
                }
                next.select("br").append("\\n");
                next.select("p").prepend("\\n\\n");
                return next.text().replaceAll("\\\\n", "\n");
            }
        }

        return null;
    }

    private String _getStudio(Document document) {
        return document.select("#brandsite.glance").text();
    }

    private List<WebScraperActorVO> _getActorList(Document document) {

        List<WebScraperActorVO> actorList = new ArrayList<>();

        Elements elements = document.select("#soft_table tr").get(1).select("table tbody tr");
        for (Element element : elements) {
            if (StringUtils.contains(element.text(), "原画") ||
                    StringUtils.contains(element.text(), "シナリオ") ||
                    StringUtils.contains(element.text(), "アーティスト") ||
                    StringUtils.contains(element.text(), "作詞") ||
                    StringUtils.contains(element.text(), "作曲") ||
                    StringUtils.contains(element.text(), "作家") ||
                    StringUtils.contains(element.text(), "キャラデザイン") ||
                    StringUtils.contains(element.text(), "監督")
            ) {

                String role = element.select("td").get(0).text();
                String tags = element.select("td").get(1).text();
                String[] split = StringUtils.split(tags, "");

                if (split != null) {
                    for (String name : split) {
                        WebScraperActorVO webScraperActorVO = new WebScraperActorVO();
                        webScraperActorVO.setName(name);
                        webScraperActorVO.setRole(role.replaceAll("：", ""));
                        actorList.add(webScraperActorVO);
                    }
                }
            }
        }


        Elements areaList = document.select(".tabletitle");
        for (Element element : areaList) {
            if (StringUtils.contains(element.text(), "スタッフ") || StringUtils.contains(element.text(), "キャスト")) {
                Element next = element.nextElementSibling();
                if (next == null) {
                    continue;
                }

                next.select("br").append("\\n");
                next.select("p").prepend("\\n\\n");
                String text = next.text().replaceAll("\\\\n", "\n");

                log.info(text);

                String[] split = StringUtils.split(text, "\n");

                if (split == null) {
                    continue;

                }
                List<String> collect = Arrays.stream(split).filter(StringUtils::isNotEmpty).map(StringUtils::trim).toList();
                boolean isHandleStaff = false;
                boolean isHandleCv = false;


                for (String line : collect) {
                    if (isHandleStaff) {
                        String[] staffArr = StringUtils.split(line, "／");
                        if (staffArr != null) {

                            List<String> staffList = Arrays.stream(staffArr).toList();
                            for (String staff : staffList) {

                                String[] work2Name = StringUtils.split(staff, "：");
                                if (ArrayUtils.getLength(work2Name) == 2) {
                                    WebScraperActorVO actor = new WebScraperActorVO();
                                    actor.setName(work2Name[1]);
                                    actor.setRole(work2Name[0].replaceAll("：", ""));
                                    actorList.add(actor);
                                }
                            }
                        }
                        isHandleStaff = false;
                    }

                    if (isHandleCv) {
                        String[] staffArr = StringUtils.split(line, "／");
                        if (staffArr != null) {

                            List<String> staffList = Arrays.stream(staffArr).toList();
                            for (String staff : staffList) {

                                String[] work2Name = StringUtils.split(staff, "：");
                                if (ArrayUtils.getLength(work2Name) == 2) {
                                    WebScraperActorVO actor = new WebScraperActorVO();
                                    actor.setName(work2Name[1]);
                                    actor.setRole(work2Name[0].replaceAll("：", ""));
                                    actorList.add(actor);
                                }
                            }
                        }
                        isHandleCv = false;
                    }


                    if (StringUtils.contains(line, "スタッフ")) {
                        isHandleStaff = true;
                        continue;
                    }
                    if (StringUtils.contains(line, "キャスト")) {
                        isHandleCv = true;
                        continue;
                    }


                }

                log.info(JsonUtils.toJson(actorList));
                return actorList;

            }
        }


        return actorList;
    }


}
