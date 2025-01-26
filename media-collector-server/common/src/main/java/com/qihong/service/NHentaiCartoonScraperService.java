package com.qihong.service;

import com.qihong.model.entity.Author;
import com.qihong.model.entity.Cartoon;
import com.qihong.model.entity.CartoonPage;
import com.qihong.model.entity.Tag;
import com.qihong.model.enums.CartoonScraperTypeEnum;
import com.qihong.model.vo.CartoonPageDownloadItem;
import com.qihong.model.vo.CartoonScraperMeta;
import com.qihong.model.vo.CartoonSearchVO;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.utils.HttpClientUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * nhentai
 */
@Service
@Slf4j
public class NHentaiCartoonScraperService extends CartoonScraperService {
    /**
     * 通过配置文件 todo
     */
    private String url = "https://nhentai.net";
    /**
     * 后面前端登录获取cookie
     */
    private String cookie = "csrftoken=dDqhTp3kcfd4oCtRoKu7nJPnBT7cXREKgj7pegdQOCmeja89WtisGMSHy7Mug5bm; cf_clearance=MOsCckysXHm15mpaVAMmxVsU3CEiqdrQivdQtj.xs10-1662038688-0-150";

    @Data
    public static class ScraperData {
        private CartoonScraperMeta cartoonScraperMeta;
        private CartoonSearchVO detail;
        private Cartoon cartoon;

        private String nHentaiId;

    }


    protected ThreadLocal<NHentaiCartoonScraperService.ScraperData> threadLocal = new ThreadLocal<>();

    private void clear() {
        threadLocal.remove();
    }

    @Override
    protected String getUrl() {
        return url;
    }

    @Override
    public CartoonScraperTypeEnum getScraperType() {
        return CartoonScraperTypeEnum.N_HENTAIL;
    }

    @Override
    List<CartoonPageDownloadItem> getCartoonPageList() {
        String detailUrl = String.format("%s/photo/%s", url, get().getDetail().getSearchId());
        String body = HttpClientUtil.get(detailUrl);
        Document document = Jsoup.parse(body);
        //获取一共
        Elements pageListEle = document.select("div.scramble-page");
        List<CartoonPageDownloadItem> list = new ArrayList<>();
        int count = 1;
        for (Element element : pageListEle) {
            String fileName = element.attr("id");
            String imgUrl = element.select("img").attr("data-original");
            CartoonPageDownloadItem cartoonPageDownloadItem = new CartoonPageDownloadItem();
            cartoonPageDownloadItem.setUrl(imgUrl);
            cartoonPageDownloadItem.setFileName(fileName);
            cartoonPageDownloadItem.setSort(count++);
            list.add(cartoonPageDownloadItem);
        }
        return list;
    }


    @Override
    public byte[] handleImageData(CartoonPage cartoonPage, Cartoon cartoon, byte[] imageData) {
        return imageData;
    }


    @Override
    public SearchPage<CartoonSearchVO> search(String keyword, Integer page) {
        SearchPage<CartoonSearchVO> pageResult = new SearchPage<>();
        pageResult.setPage(page);
        pageResult.setQuery(keyword);
        String searchUrl;
        if (StringUtils.isEmpty(keyword)) {
            searchUrl = String.format("%s/language/chinese/?page=%s", url, page);
        } else {
//            https://e-hentai.org/?f_search=language:chinese$+Muchi+Niku+Cosplay+de+Off-Pako
            searchUrl = String.format("%s/search/?q=chinese+%s", url, StringUtils.replace(keyword, " ", "+"));
        }

        log.info("searchUrl:{}", searchUrl);
        String body = HttpClientUtil.get(searchUrl, getHeader());

        Document document = Jsoup.parse(body);

        List<CartoonSearchVO> list = new ArrayList<>();
        pageResult.setResults(list);
        Elements elements = document.select(".container.index-container .gallery");
        for (Element element : elements) {
            CartoonSearchVO cartoonSearchVO = new CartoonSearchVO();
            String href = element.select("a").attr("href");
            cartoonSearchVO.setTitle(element.select(".caption").text());
            cartoonSearchVO.setSearchId(getNHentaiId(href));


            cartoonSearchVO.setCoverUrl(element.select("img").attr("data-src"));
            cartoonSearchVO.setType(getScraperType().getType());
            list.add(cartoonSearchVO);
        }

        return pageResult;
    }

    @NotNull
    private Map<String, String> getHeader() {
        Map<String, String> map = new HashMap<>();
        map.put("cookie", cookie);
        return map;
    }

    /**
     * 获取nhentai 联合id
     */
    private String getNHentaiId(String href) {
        String[] split = StringUtils.split(href, "\\/");
        return split[split.length - 1];
    }

    @Override
    protected long countCartoon(Integer libraryId, String thirdId) {
        return 0;
    }

    @Override
    void scraperStart(Cartoon cartoon, CartoonScraperMeta cartoonScraperMeta, Boolean needDownload) {

        ScraperData scraperData = new ScraperData();
        String bodyUrl = String.format("%s/g/%s/", url, cartoonScraperMeta.getTarget());

        String body = HttpClientUtil.get(bodyUrl, getHeader());
        log.info("infoUrl is {}", bodyUrl);
        Document document = Jsoup.parse(body);

        CartoonSearchVO cartoonSearchVO = new CartoonSearchVO();

        cartoonSearchVO.setType(getScraperType().getType());

        Elements tagEle = document.select("#tags .tag-container ").get(2).select(".tags .name");
        List<String> tagList = new ArrayList<>();
        for (Element element : tagEle) {
            tagList.add(element.text());
        }
        cartoonSearchVO.setTagList(tagList);
        Elements authorEle = document.select("#tags .tag-container ").get(3).select(".tags .name");
        List<String> authorList = new ArrayList<>();
        for (Element element : authorEle) {
            authorList.add(element.text());
        }
        cartoonSearchVO.setAuthorList(authorList);

        String text = document.select("#info h2.title").text();
        cartoonSearchVO.setTitle(text);
        if (StringUtils.isEmpty(text)) {
            cartoonSearchVO.setTitle(document.select("#info h1.title").text());
        }

        cartoonSearchVO.setCoverUrl(document.select("#cover img").attr("data-src"));

        cartoonSearchVO.setSearchId(cartoonScraperMeta.getTarget());
        if (cartoon != null) {
            cartoon.setNhentaiId(Integer.parseInt(cartoonSearchVO.getSearchId()));
        }
        scraperData.setCartoon(cartoon);

        scraperData.setCartoonScraperMeta(cartoonScraperMeta);
        scraperData.setDetail(cartoonSearchVO);
        scraperData.setNHentaiId(cartoonScraperMeta.getTarget());
        threadLocal.set(scraperData);
    }

    @Override
    void scraperFinish(CartoonScraperMeta cartoonScraperMeta, Boolean needDownload) {
        clear();

    }

    @Override
    CartoonSearchVO getCartoonDetail() {
        return get().getDetail();
    }

    @Override
    CartoonPageDownloadItem getCoverPage() {
        CartoonPageDownloadItem cartoonPageDownloadItem = CartoonPageDownloadItem.fromUrl(get().getDetail().getCoverUrl());
        cartoonPageDownloadItem.setIsCover(1);
//        cartoonPageDownloadItem.setFileName("cover" + FileUtils.getSuffixName(cartoonPageDownloadItem.getFileName()));
        cartoonPageDownloadItem.setSort(0);
        return cartoonPageDownloadItem;
    }


    @Override
    List<Author> getAuthor() {
        return get().getDetail().getAuthorList().stream().map(Author::from).collect(Collectors.toList());
    }

    @Override
    List<Tag> getTagList() {
        return get().getDetail().getTagList().stream().map(Tag::from).collect(Collectors.toList());
    }

    private NHentaiCartoonScraperService.ScraperData get() {
        return threadLocal.get();
    }


}
