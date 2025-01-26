package com.qihong.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.qihong.common.task.DownloadTask;
import com.qihong.model.constant.SystemKeyEnum;
import com.qihong.model.entity.Author;
import com.qihong.model.entity.Cartoon;
import com.qihong.model.entity.CartoonPage;
import com.qihong.model.entity.Tag;
import com.qihong.model.enums.CartoonScraperTypeEnum;
import com.qihong.model.vo.CartoonPageDownloadItem;
import com.qihong.model.vo.CartoonScraperMeta;
import com.qihong.model.vo.CartoonSearchVO;
import com.qihong.model.vo.ConfigVo;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.utils.*;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URI;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 禁漫天堂爬虫
 */
@Service
@Slf4j
public class JmttCartoonScraperService extends CartoonScraperService {


    @Data
    public static class JmttConfigVO {
        private List<String> urlList;

        private String cookie;
    }


    private JmttConfigVO getConfig() {
        ConfigVo config = configService.getValue(SystemKeyEnum.SYSTEM_SCRAPER.section, "jmtt");
        if (config == null || StringUtils.isEmpty(config.getValue())) {
            throw new RuntimeException("请先配置禁漫天堂");
        }

        return JsonUtils.parse(config.getValue(), JmttConfigVO.class);
    }

    @Override

    public DownloadTask getDownloadPageTask(String url, OutputStream outputStream) {

        JmttConfigVO config = getConfig();
        String path = URI.create(url).getPath();
        List<String> urlList = config.getUrlList().stream().map(v -> v.replace("https://", "https://cdn-msp.")).map(v -> v + path).collect(Collectors.toList());
        Collections.shuffle(urlList);

        return new DownloadTask(urlList, outputStream, false);

    }

    @Data
    public static class ScraperData {
        private CartoonScraperMeta cartoonScraperMeta;
        private CartoonSearchVO detail;
        private Cartoon cartoon;

        private Integer jmttId;

    }

    protected ThreadLocal<JmttCartoonScraperService.ScraperData> threadLocal = new ThreadLocal<>();

    private void clear() {
        threadLocal.remove();
    }

    @Override
    protected String getUrl() {
        JmttConfigVO config = getConfig();

        return config.getUrlList().get(0);
    }

    @Override
    public CartoonScraperTypeEnum getScraperType() {
        return CartoonScraperTypeEnum.JMTT;
    }

    @Override
    List<CartoonPageDownloadItem> getCartoonPageList() {
        JmttConfigVO config = getConfig();
        List<CartoonPageDownloadItem> list = new ArrayList<>();
        int count = 1;
        for (int page = 1; page < 10; page++) {
            String detailUrl = String.format("%s/photo/%s/?page=%s", config.getUrlList().get(0), get().getDetail().getSearchId(), page);
            HttpClientUtil.notNeedProxy();
            String body = HttpClientUtil.get(detailUrl);
            Document document = Jsoup.parse(body);
            //获取一共
            Elements pageListEle = document.select("div.scramble-page");


            for (Element element : pageListEle) {
                String fileName = element.attr("id");
                String imgUrl = element.select("img").attr("data-original");
                CartoonPageDownloadItem cartoonPageDownloadItem = new CartoonPageDownloadItem();

                cartoonPageDownloadItem.setUrl(imgUrl);
                cartoonPageDownloadItem.setFileName(fileName);
                cartoonPageDownloadItem.setSort(count++);

                if (list.stream().anyMatch(v -> StringUtils.equalsIgnoreCase(getPageName(v.getUrl()), getPageName(cartoonPageDownloadItem.getUrl())))) {
                    return list;
                }
                list.add(cartoonPageDownloadItem);
            }
        }
        return list;
    }

    private static String getPageName(String url) {
        return FileUtils.getPrefixName(new File(URI.create(url).getPath()).getName());
    }


    public static int newGetNum(Integer e, String t) {
        var a = 10;
        var n = e + t;
        String s = DigestUtils.md5Hex(n + "");
        char c = s.charAt(s.length() - 1);
        c %= 8;
        switch (c) {
            case 0:
                a = 2;
                break;
            case 1:
                a = 4;
                break;
            case 2:
                a = 6;
                break;
            case 3:
                a = 8;
                break;
            case 4:
                a = 10;
                break;
            case 5:
                a = 12;
                break;
            case 6:
                a = 14;
                break;
            case 7:
                a = 16;
                break;
            case 8:
                a = 18;
                break;
            case 9:
                a = 20;
                break;
        }
        return a;
    }

    /**
     * e=漫画id
     * t=图片编号
     */
    public static int getNum(Integer e, String t) {
        if (e >= 421926) {
            return newGetNum(e, t);
        }

        var a = 10;
        if (e >= 268850) {
            var n = e + t;
//            switch (n = (n = (n = md5(n)).substr(-1)).charCodeAt(),
            String s = DigestUtils.md5Hex(n + "");
            char c = s.charAt(s.length() - 1);

            int i = (int) c;

            i %= 10;

            switch (i) {
                case 0:
                    a = 2;
                    break;
                case 1:
                    a = 4;
                    break;
                case 2:
                    a = 6;
                    break;
                case 3:
                    a = 8;
                    break;
                case 4:
                    a = 10;
                    break;
                case 5:
                    a = 12;
                    break;
                case 6:
                    a = 14;
                    break;
                case 7:
                    a = 16;
                    break;
                case 8:
                    a = 18;
                    break;
                case 9:
                    a = 20;
            }
        }/*else{
            return 0;
        }*/
        return a;
    }

    @Override
    public byte[] handleImageData(CartoonPage cartoonPage, Cartoon cartoon, byte[] imageData) {

        return imageData;

    }


//    public static void main(String[] args) throws IOException {
//        byte[] bytes = FileUtils.toBytes("F:\\xxx\\2.webp");
////        byte[] bytes = FileUtils.toBytes("F:\\xxx\\1.webp");
////        byte[] bytes = FileUtils.toBytes("F:\\xxx\\1-jpg.jpg");
//
//
////       FileUtils.write(ImageUtils.getImageJpgByte(new File("F:\\xxx\\1.webp")),new File("F:\\xxx\\1-jpg.jpg")); ;
//
//        byte[] bytes1 = reComposeImage(bytes, 10);
//
//        FileUtils.write(bytes1,new File("F:\\xxx\\dest1.jpg"));
//
//        bytes = FileUtils.toBytes("F:\\xxx\\dest1.jpg");
//
//        bytes1 = reComposeImage(bytes, 10);
//
//        FileUtils.write(bytes1,new File("F:\\xxx\\dest2.jpg"));
//    }

//    public static void main(String[] args) throws IOException {
//        byte[] bytes = FileUtils.toBytes("F:\\xxx\\2.webp");
////        byte[] bytes = FileUtils.toBytes("F:\\xxx\\1.webp");
////        byte[] bytes = FileUtils.toBytes("F:\\xxx\\1-jpg.jpg");
//
//
//       FileUtils.write(ImageUtils.getImageJpgByte(new File("F:\\xxx\\2.webp")),new File("F:\\xxx\\2-jpg.jpg")); ;
//
//        byte[] bytes1 = reComposeImage(bytes, 12);
//
//        FileUtils.write(bytes1,new File("F:\\xxx\\dest1.jpg"));
//
//        bytes = FileUtils.toBytes("F:\\xxx\\dest1.jpg");
//
//        bytes1 = reComposeImage(bytes, 12);
//
//        FileUtils.write(bytes1,new File("F:\\xxx\\dest2.jpg"));
//    }

    public byte[] reComposeImage(Cartoon cartoon, CartoonPage cartoonPage, byte[] imageData) {
        //   webp转换会失真,保存原图
        try {
            int num = getNum(cartoon.getJmttId(), FileUtils.getPrefixName(cartoonPage.getFileName()));
            return reComposeImage(imageData, num);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public byte[] reComposeImage(Cartoon cartoon, CartoonPage cartoonPage, File imageFile) {
        return reComposeImage(cartoon, cartoonPage, FileUtils.toBytes(imageFile));
    }

    @NotNull
    private static byte[] reComposeImage(byte[] imageData, int num) throws IOException {
        ByteArrayInputStream inputStream = new ByteArrayInputStream(imageData);
        BufferedImage read = ImageIO.read(inputStream);


//        BufferedImage read = Thumbnails.of(inputStream).scale(1.0).outputQuality(1.0f).asBufferedImage();
        log.debug("碎片数量：{}", num);
        int height = read.getHeight();
        int width = read.getWidth();
        //先%碎片数量，然后减去取的余 ，再整除 ，多出的添加至最后一块
        int more = height % num;


        int everyHeight = (height - more) / num;

        log.debug("每块碎片高度：{}", everyHeight);
        log.debug("最后一块碎片高度：{}", everyHeight + more);
        int fragmentHeight = 0;

        List<BufferedImage> data = new ArrayList<>();


        for (int i = 0; i < num; i++) {
            fragmentHeight = everyHeight;

            if (i == num - 1) {
                fragmentHeight += more;
            }
            data.add(read.getSubimage(0, i * everyHeight, width, fragmentHeight));
        }

        Collections.reverse(data);

        BufferedImage bufferedImage = ImageUtils.verticalJoin(width, data);
        ByteArrayOutputStream imageOutputStream = new ByteArrayOutputStream();

        ImageIO.write(bufferedImage, "jpg", imageOutputStream);

        return imageOutputStream.toByteArray();

//        Thumbnails.of(bufferedImage)
//                .outputFormat("png")
//                .scale(1.0)
//                .outputQuality(1.0f)
//                .toOutputStream(imageOutputStream);
//        return imageOutputStream.toByteArray();
//        ByteArrayOutputStream imageOutputStream2 = new ByteArrayOutputStream();
//        Thumbnails.of(new ByteArrayInputStream(imageOutputStream.toByteArray()))
//                .outputFormat("jpeg")
//                .scale(1.0)
//                .outputQuality(1.0f)
//                .toOutputStream(imageOutputStream2);
//        return imageOutputStream2.toByteArray();
    }

    private Map<String, String> getHeader() {
        JmttConfigVO config = getConfig();
        Map<String, String> map = new HashMap<>();
        map.put("cookie", config.getCookie());
        return map;
    }


    public static void main(String[] args) {

        String s = HttpClientUtil.get("https://jmcomic1.win/albums?o=mr&page=1");

        System.out.println(s);

    }

    @Override
    public SearchPage<CartoonSearchVO> search(String keyword, Integer page) {
        JmttConfigVO config = getConfig();
        SearchPage<CartoonSearchVO> pageResult = new SearchPage<>();
        pageResult.setPage(page);
        pageResult.setQuery(keyword);
        String searchUrl;
        if (StringUtils.isEmpty(keyword)) {
            searchUrl = String.format("%s/albums?o=mr&page=%s", config.getUrlList().get(0), page);
        } else {
            searchUrl = String.format("%s/search/photos?main_tag=0&search_query=%s&page=%s&o=tf", config.getUrlList().get(0), keyword, page);
        }

        log.info("searchUrl:{}", searchUrl);
        HttpClientUtil.notNeedProxy();
        String body = HttpClientUtil.get(searchUrl, getHeader());

        Document document = Jsoup.parse(body);
        //获取一共
        Elements pageDataEle = document.select(".well-sm .text-white");
        if (pageDataEle.size() == 4) {
            pageResult.setTotalResults(Long.parseLong(pageDataEle.get(3).html()));
            pageResult.setQuery(keyword);
            pageResult.computeTotalPage();
        } else if (pageDataEle.size() == 3) {
            pageResult.setTotalResults(Long.parseLong(pageDataEle.get(2).html()));
            pageResult.setQuery(keyword);
            pageResult.computeTotalPage();
        } else {
            return pageResult;
        }

        List<CartoonSearchVO> list = new ArrayList<>();
        pageResult.setResults(list);
        Elements elements = document.select(StringUtils.isEmpty(keyword) ? "div.thumb-overlay-albums img" : "div.thumb-overlay img");
        for (Element element : elements) {
            CartoonSearchVO cartoonSearchVO = new CartoonSearchVO();
            Element hrefEle = element.parent();
            String href = hrefEle.attr("href");
            Integer jmttId = getJmttId(href);
            cartoonSearchVO.setTitle(hrefEle.parent().parent().select(".video-title").html());
            cartoonSearchVO.setSearchId(jmttId.toString());
            String src = element.attr("src");
            if (StringUtils.containsIgnoreCase(src, "blank") || StringUtils.isEmpty(src)) {
                src = element.attr("data-original");
            }
            cartoonSearchVO.setCoverUrl(src);
            cartoonSearchVO.setType(getScraperType().getType());
            list.add(cartoonSearchVO);
        }

        return pageResult;
    }

    /**
     * 获取禁漫天堂id
     *
     * @param href 搜索时的href
     */
    private Integer getJmttId(String href) {
        Matcher matcher = Pattern.compile("^\\/album\\/(\\d+?)\\/(.*?)$", Pattern.DOTALL).matcher(href);
        while (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        log.error("未找到id：{}", href);
        throw new RuntimeException("未找到id");
    }


    @Override
    void scraperFinish(CartoonScraperMeta cartoonScraperMeta, Boolean needDownload) {
        //检测是否拥有多话。如果是则接着刮削剩下的几话
        if (needDownload && !cartoonScraperMeta.getIsChildCartoon() && cartoonScraperMeta.getLibraryId() != null) {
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
                Cartoon cartoon = cartoonService.getById(cartoonScraperMeta.getCartoonId());
                if (cartoon.getParentId() == null) {
                    cartoonService.merge(cartoonIdList, null);
                }
            }
        }
        clear();

    }

    @Override
    protected long countCartoon(Integer libraryId, String thirdId) {
        return cartoonService.count(new QueryWrapper<Cartoon>().eq("library_id", libraryId).eq("jmtt_id", thirdId));
    }

    @Override
    void scraperStart(Cartoon cartoon, CartoonScraperMeta cartoonScraperMeta, Boolean needDownload) {
        JmttConfigVO config = getConfig();
        ScraperData scraperData = new ScraperData();
        String bodyUrl = String.format("%s/album/%s", config.getUrlList().get(0), cartoonScraperMeta.getTarget());
        HttpClientUtil.notNeedProxy();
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
        scraperData.setJmttId(Integer.parseInt(cartoonScraperMeta.getTarget()));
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

    private JmttCartoonScraperService.ScraperData get() {
        return threadLocal.get();
    }


}
