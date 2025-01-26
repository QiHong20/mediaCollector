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
import com.qihong.utils.BeanUtils;
import com.qihong.utils.HttpClientUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 禁漫天堂爬虫
 */
@Service
@Slf4j
public class EHentaiCartoonScraperService extends CartoonScraperService {
    /**
     * 通过配置文件 todo
     */
    private String url = "https://e-hentai.org";

    @Data
    public static class ScraperData {
        private CartoonScraperMeta cartoonScraperMeta;
        private CartoonSearchVO detail;
        private Cartoon cartoon;
        /**
         * https://e-hentai.org/g/aaaaa/bbbbbb/
         * aaaaaaa|bbbbbbbbbb
         */
        private EHentaiId eHentaiId;

    }

    @Override
    protected long countCartoon(Integer libraryId, String thirdId) {
        return 0;
    }

    protected ThreadLocal<EHentaiCartoonScraperService.ScraperData> threadLocal = new ThreadLocal<>();

    private void clear() {
        threadLocal.remove();
    }

    @Override
    protected String getUrl() {
        return url;
    }

    @Override
    public CartoonScraperTypeEnum getScraperType() {
        return CartoonScraperTypeEnum.E_HENTAIL;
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
            searchUrl = String.format("%s/tag/language:chinese/%s", url, page);
        } else {
//            https://e-hentai.org/?f_search=language:chinese$+Muchi+Niku+Cosplay+de+Off-Pako
            searchUrl = String.format("%s/?f_search=language:chinese$+%s", url, StringUtils.replace(keyword, " ", "+"));
        }

        log.info("searchUrl:{}", searchUrl);
        HttpClientUtil.notNeedProxy();
        String body = HttpClientUtil.get(searchUrl);

        Document document = Jsoup.parse(body);
        //获取一共
        Elements pageDataEle = document.select("p.ip");
        pageResult.setQuery(keyword);
        if (pageDataEle.size() > 1) {
            try {
                String[] s = StringUtils.split(pageDataEle.get(0).text(), " ");
                pageResult.setTotalResults(Long.parseLong(s[1]));
                pageResult.computeTotalPage();
            } catch (Exception e) {
                log.error("error is ", e);
            }
        }

        List<CartoonSearchVO> list = new ArrayList<>();
        pageResult.setResults(list);
        Elements elements = document.select("table.itg tr td.glname");
        for (Element element : elements) {
            CartoonSearchVO cartoonSearchVO = new CartoonSearchVO();
            String href = element.select("a").attr("href");
            EHentaiId eHentaiId = getEHentaiId(href);
            cartoonSearchVO.setTitle(element.select("div.glink").text());
            cartoonSearchVO.setSearchId(eHentaiId.toId());


            cartoonSearchVO.setCoverUrl(document.select("#it" + eHentaiId.getId() + " img").attr("src"));
            cartoonSearchVO.setType(getScraperType().getType());
            list.add(cartoonSearchVO);
        }

        return pageResult;
    }

    @Data
    public static class EHentaiId {

        private String id;
        private String uuid;

        public static EHentaiId from(String target) {
            EHentaiId eHentaiId = new EHentaiId();

            String[] split = StringUtils.split(target, "|");


            eHentaiId.setId(split[0]);
            eHentaiId.setUuid(split[1]);

            return eHentaiId;

        }

        public String toId() {
            return id + "|" + uuid;
        }
    }


    /**
     * 获取ehentai 联合id
     * https://e-hentai.org/g/aaaaaaa/bbbbbbbb/
     *
     * @param href 搜索时的href
     * @return aaaaa|bbbbbb
     */
    private EHentaiId getEHentaiId(String href) {
        String path = URI.create(href).getPath();
        EHentaiId eHentaiId = new EHentaiId();

        String[] split = StringUtils.split(path, "\\/");
        eHentaiId.setId(split[split.length - 2]);
        eHentaiId.setUuid(split[split.length - 1]);
        return eHentaiId;
    }


    @Override
    void scraperFinish(CartoonScraperMeta cartoonScraperMeta, Boolean needDownload) {
        //检测是否拥有多话。如果是则接着刮削剩下的几话
        if (needDownload && !cartoonScraperMeta.getIsChildCartoon()) {
            List<CartoonSearchVO> episodeList = get().getDetail().getEpisodeList();
            String searchId = get().getDetail().getSearchId();

            if (CollectionUtils.size(episodeList) > 1) {
                List<Integer> cartoonIdList = new ArrayList<>();
                int episodeIndex = 1;
                for (CartoonSearchVO cartoonSearchVO : episodeList) {
                    if (StringUtils.equalsIgnoreCase(cartoonSearchVO.getSearchId(), searchId)) {
                        Cartoon cartoonUpdate = new Cartoon();
                        cartoonUpdate.setId(cartoonScraperMeta.getCartoonId());
                        cartoonUpdate.setEpisodeName(cartoonSearchVO.getTitle());
                        cartoonUpdate.setEpisode(episodeIndex++);
                        cartoonService.updateOneAndClearCache(cartoonUpdate);
                        continue;
                    }
                    CartoonScraperMeta episodeCartoonScraperMeta = BeanUtils.copy(cartoonScraperMeta, CartoonScraperMeta.class);
                    episodeCartoonScraperMeta.setCartoonId(null);
                    episodeCartoonScraperMeta.setIsChildCartoon(true);
                    episodeCartoonScraperMeta.setTarget(cartoonSearchVO.getSearchId());
                    episodeCartoonScraperMeta.setEpisodeName(cartoonSearchVO.getTitle());
                    episodeCartoonScraperMeta.setEpisodeIndex(episodeIndex++);
                    Cartoon scraper = this.scraper(episodeCartoonScraperMeta, true);
                    cartoonIdList.add(scraper.getId());
                }
                cartoonIdList.add(cartoonScraperMeta.getCartoonId());
                cartoonService.merge(cartoonIdList, null);
            }
        }
        clear();

    }

    @Override
    void scraperStart(Cartoon cartoon, CartoonScraperMeta cartoonScraperMeta, Boolean needDownload) {

        ScraperData scraperData = new ScraperData();
        String bodyUrl = String.format("%s/album/%s", url, cartoonScraperMeta.getTarget());
        String body = HttpClientUtil.get(bodyUrl);
        log.info("infoUrl is {}", bodyUrl);
        Document document = Jsoup.parse(body);

        CartoonSearchVO cartoonSearchVO = new CartoonSearchVO();

        cartoonSearchVO.setType(getScraperType().getType());

        //内容块
        Elements infoEle = document.select(".visible-lg .panel-body .col-lg-7>div:first-child");

        cartoonSearchVO.setDesc(infoEle.select("div.p-t-5").get(1).text());


        Elements select = infoEle.select(".tag-block");
        Elements tagEle = select.select("span[data-type=tags] a");
        List<String> tagList = new ArrayList<>();
        for (Element element : tagEle) {
            tagList.add(element.text());
        }
        cartoonSearchVO.setTagList(tagList);
        Elements authorEle = select.select("span[data-type=author] a");
        List<String> authorList = new ArrayList<>();
        for (Element element : authorEle) {
            authorList.add(element.text());
        }
        cartoonSearchVO.setAuthorList(authorList);


        cartoonSearchVO.setTitle(document.select(".panel-heading h1").html());

        cartoonSearchVO.setCoverUrl(document.select(".visible-lg .panel-body #album_photo_cover .thumb-overlay img").attr("src"));

        // 章节
        Elements episodeListEle = document.select(".visible-lg .panel-body .col-lg-7 .episode a");
        List<CartoonSearchVO> episodeList = new ArrayList<>();
        int index = 1;
        for (Element element : episodeListEle) {
            CartoonSearchVO cartoonSearchVOItem = new CartoonSearchVO();
            cartoonSearchVOItem.setSearchId(element.attr("data-album"));
            cartoonSearchVOItem.setTitle(Objects.requireNonNull(element.select("li").first()).ownText());
            cartoonSearchVOItem.setType(cartoonSearchVO.getType());
            cartoonSearchVOItem.setIndex(index++);
            episodeList.add(cartoonSearchVOItem);
        }

        cartoonSearchVO.setEpisodeList(episodeList);

        cartoonSearchVO.setSearchId(cartoonScraperMeta.getTarget());
        if (cartoon != null) {
            cartoon.setJmttId(Integer.parseInt(cartoonSearchVO.getSearchId()));
        }
        scraperData.setCartoon(cartoon);

        scraperData.setCartoonScraperMeta(cartoonScraperMeta);
        scraperData.setDetail(cartoonSearchVO);
        scraperData.setEHentaiId(EHentaiId.from(cartoonScraperMeta.getTarget()));
        threadLocal.set(scraperData);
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

    private EHentaiCartoonScraperService.ScraperData get() {
        return threadLocal.get();
    }


}
