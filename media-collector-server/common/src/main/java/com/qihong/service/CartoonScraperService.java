package com.qihong.service;

import com.qihong.common.task.DownloadTask;
import com.qihong.model.entity.*;
import com.qihong.model.enums.CartoonScraperTypeEnum;
import com.qihong.model.enums.CartoonSourceEnum;
import com.qihong.model.enums.CartoonTypeEnum;
import com.qihong.model.enums.DownloadedEnum;
import com.qihong.model.vo.CartoonPageDownloadItem;
import com.qihong.model.vo.CartoonScraperMeta;
import com.qihong.model.vo.CartoonSearchVO;
import com.qihong.model.vo.search.tmdb.SearchPage;
import com.qihong.utils.FileUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.OutputStream;
import java.net.URI;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 漫画爬虫抽象类
 */
@Slf4j
public abstract class CartoonScraperService {

    @Autowired
    protected ICartoonService cartoonService;

    @Autowired
    protected ITagService tagService;

    @Autowired
    protected ICartoonTagService cartoonTagService;

    @Autowired
    protected ICartoonAuthorService cartoonAuthorService;

    @Autowired
    protected IConfigService configService;

    @Autowired
    protected IAuthorService authorService;

    @Autowired
    protected ILibraryService libraryService;

    @Autowired
    protected IMovieFileService movieFileService;

    @Autowired
    protected AsyncHandleService asyncHandleService;


    /**
     * 搜索
     */
    public abstract SearchPage<CartoonSearchVO> search(String keyword, Integer page);


    public abstract CartoonScraperTypeEnum getScraperType();


    @NotNull
    private Cartoon checkCartoon(Integer libraryId, CartoonScraperMeta cartoonScraperMeta) {
        Cartoon cartoon;
        if (cartoonScraperMeta.getCartoonId() == null) {
            File downloadDirectory;
            Library library = libraryService.getById(libraryId);
            //检测是否重复

            if (countCartoon(library.getId(), cartoonScraperMeta.getTarget()) > 0) {

                throw new RuntimeException("已有该漫画");
            }

            if (!StringUtils.isEmpty(library.getDownloadFilePath())) {
                downloadDirectory = new File(library.getDownloadFilePath());
            } else {
                downloadDirectory = new File(new File(library.getFilePath()), "download");
            }

            File cartoonFilePath = new File(downloadDirectory, FileUtils.getCanSaveFileName(cartoonScraperMeta.getTarget()));
            FileUtils.mkdirDirectory(cartoonFilePath);
            cartoon = new Cartoon();
            cartoon.setSource(CartoonSourceEnum.NETWORK.getType());
            cartoon.setDownloaded(DownloadedEnum.WAIT.getType());
            cartoon.wrap(cartoonFilePath);
            cartoon.setLibraryId(libraryId);
            cartoonService.save(cartoon);

        } else {
            cartoon = cartoonService.getById(cartoonScraperMeta.getCartoonId());
            FileUtils.mkdirDirectory(cartoon.getFilePath());
        }
        //刮削信息
        cartoonScraperMeta.setCartoonId(cartoon.getId());
        return cartoon;
    }

    protected abstract long countCartoon(Integer libraryId, String thirdId);

    /**
     * 刮削信息
     *
     * @param cartoonScraperMeta 刮削数据
     * @param needDownload       是否下载
     */
    @Transactional
    public Cartoon scraper(CartoonScraperMeta cartoonScraperMeta, Boolean needDownload) {
        throw new RuntimeException("暂未支持");
//        //新增漫画对象
//        Cartoon cartoon = this.checkCartoon(cartoonScraperMeta.getLibraryId(), cartoonScraperMeta);
//        this.scraperStart(cartoon, cartoonScraperMeta, needDownload);
//        CartoonSearchVO spiderCartoonDetailVO = this.getCartoonDetail();
//        cartoon.setDesc(spiderCartoonDetailVO.getDesc());
//        cartoon.setTitle(spiderCartoonDetailVO.getTitle());
//        cartoon.setEpisodeName(cartoonScraperMeta.getEpisodeName());
//        cartoon.setEpisode(cartoonScraperMeta.getEpisodeIndex());
//
//        List<Tag> tagList = this.getTagList().stream().peek(tagService::checkDb).collect(Collectors.toList());
//        cartoonTagService.bind(cartoon.getId(), tagList, getScraperType());
//        List<Author> authorList = this.getAuthor().stream().peek(authorService::checkDb).collect(Collectors.toList());
//        cartoonAuthorService.bind(cartoon.getId(), authorList, getScraperType());
//
//
//        if (needDownload) {
//            //保存页
//            CartoonPageDownloadItem cartoonCoverPageDownloadItem = this.getCoverPage();
//            //获取漫画页列表
//            List<CartoonPageDownloadItem> cartoonPageList = this.getCartoonPageList();
//
//            List<MovieFile> pageList = cartoonPageList.stream()
//                    .map(v -> MovieFile.from(v, cartoon))
//                    .peek(v -> v.setSourceType(this.getScraperType().getType()))
//                    .collect(Collectors.toList());
//            CartoonPage cover = CartoonPage.from(cartoonCoverPageDownloadItem, cartoon);
//            cover.setSourceType(this.getScraperType().getType());
//            pageList.add(cover);
//
//            cartoonPageService.checkAndSave(cartoon.getId(), pageList);
//        }
//        this.scraperFinish(cartoonScraperMeta, needDownload);
//        cartoon.setMatched(1);
////        cartoon.setNeedAnalysisSimilarity(1);
//        cartoonService.updateOneAndClearCache(cartoon);
//
//        if (Objects.equals(cartoon.getType(), CartoonTypeEnum.MAIN.getType())) {
//            List<Cartoon> cartoonList = cartoonService.selectByParentId(cartoon.getId());
//
//            for (Cartoon episodeCartoon : cartoonList) {
//                cartoonService.copyCartoonProperty(cartoon, episodeCartoon);
//            }
//
//        }
//
//
//        return cartoon;
    }

    abstract List<Author> getAuthor();

    abstract List<Tag> getTagList();

    public CartoonSearchVO getInfo(CartoonScraperMeta cartoonScraperMeta) {
        this.scraperStart(null, cartoonScraperMeta, false);
        CartoonSearchVO spiderCartoonDetailVO = this.getCartoonDetail();
        this.scraperFinish(cartoonScraperMeta, false);
        return spiderCartoonDetailVO;
    }

    abstract void scraperStart(Cartoon cartoon, CartoonScraperMeta cartoonScraperMeta, Boolean needDownload);

    abstract void scraperFinish(CartoonScraperMeta cartoonScraperMeta, Boolean needDownload);


    public abstract byte[] handleImageData(MovieFile cartoonPage, Cartoon cartoon, byte[] imageData);

    abstract CartoonSearchVO getCartoonDetail();

    abstract CartoonPageDownloadItem getCoverPage();

    abstract List<CartoonPageDownloadItem> getCartoonPageList();

    public String getUrl(String url) {
        return URI.create(this.getUrl()).resolve(url).toString();
    }

    protected abstract String getUrl();


    public DownloadTask getDownloadPageTask(String url, OutputStream outputStream) {
        return new DownloadTask(url, outputStream);
    }

}
