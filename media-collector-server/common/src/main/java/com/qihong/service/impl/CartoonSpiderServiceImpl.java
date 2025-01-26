package com.qihong.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.common.task.executor.AbstractTaskManager;
import com.qihong.common.task.executor.DownloadTaskManager;
import com.qihong.model.entity.CartoonSpider;
import com.qihong.model.mapper.CartoonSpiderMapper;
import com.qihong.service.ICartoonPageService;
import com.qihong.service.ICartoonService;
import com.qihong.service.ICartoonSpiderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author qihong
 */
@Service
@Slf4j
public class CartoonSpiderServiceImpl extends ServiceImpl<CartoonSpiderMapper, CartoonSpider> implements ICartoonSpiderService {

    @Autowired
    private ICartoonPageService cartoonPageService;

    @Autowired
    private ICartoonService cartoonService;

    @Autowired
    private DownloadTaskManager downloadTaskManager;


    @Override
    public AbstractTaskManager getDownloadTaskManager() {
        return downloadTaskManager;
    }


    /**
     * 获取并保存网站漫画地址
     *
     * @param cartoonId
     */
    @Override
    public void getCartoonPages(Integer cartoonId) {
//        Cartoon cartoon = cartoonService.getById(cartoonId);
//        if (Objects.equals(cartoon.getSource(), CartoonSourceEnum.LOCAL.getType())) {
//            return;
//        }
//        CartoonSpider cartoonSpider = getThis().getById(cartoon.getSpiderId());
//        File directory = new File(cartoon.getFilePath());
//        String body = HttpClientUtil.get(cartoon.getUrl());
//        List<String> imageUrlList = CartoonApi.getDetail((String) body, cartoon.getUrl(), cartoonSpider);
//        List<CartoonPage> cartoonPageList = new ArrayList<>();
//        int sort = 1;
//        for (String imageUrl : imageUrlList) {
//            CartoonPage cartoonPage = cartoonPageService.getByUrl(cartoon.getId(), imageUrl);
//            if (cartoonPage != null) {
//                continue;
//            }
//            cartoonPage = new CartoonPage();
//            cartoonPage.setCartoonId(cartoon.getId());
//            cartoonPage.setDownloaded(DownloadedEnum.WAIT.getType());
//            File imageFile = null;
//            imageFile = new File(directory, CartoonUtils.getCartoonPageFileName(cartoon.getTitle(), sort, imageUrl));
//            cartoonPage.setFilePath(imageFile.getAbsolutePath());
//            cartoonPage.setFileName(imageFile.getName());
//            cartoonPage.setUrl(imageUrl);
//            cartoonPage.setLibraryId(cartoon.getLibraryId());
//            cartoonPage.setSort(sort);
//            cartoonPageService.save(cartoonPage);
//            cartoonPageList.add(cartoonPage);
//            sort += 1;
//        }
    }


//    @Override
//    public void getSiteCartoons(String itemSourceUrl, CartoonSpider cartoonSpider, Handler<Cartoon> getOneHandler) {
//        log.info("正在爬取{}的数据", itemSourceUrl);
//        getDownloadTaskManager().addTask(new HttpTask(itemSourceUrl, body -> {
//            CartoonSearchPage<CartoonApi.CartoonItem> cartoonItemCartoonSearchPage = CartoonApi.getCartoonList((String) body, itemSourceUrl, cartoonSpider);
//            if (StringUtils.isEmpty(cartoonItemCartoonSearchPage.getNextUrl())) {
//                log.info("搜索完成：{}", cartoonSpider.getCartoonSite());
//            } else {
//                getThis().getSiteCartoons(cartoonItemCartoonSearchPage.getNextUrl(), cartoonSpider, getOneHandler);
//            }
//            File spiderDataSaveFilePath = new File(cartoonSpider.getDataSaveFilePath());
//            for (CartoonApi.CartoonItem cartoonItem : cartoonItemCartoonSearchPage.getResults()) {
//                String cartoonUrl = cartoonItem.getUrl();
//                long url = cartoonService.count(new QueryWrapper<Cartoon>().eq("url", cartoonUrl));
//                if (url > 0) {
//                    continue;
//                }
//                Cartoon cartoon = new Cartoon();
//                cartoon.setSource(CartoonSourceEnum.NETWORK.getType());
//                cartoon.setTitle(cartoonItem.getTitle());
//                //通过爬虫数据保存地址拼合而成
//                cartoon.setFilePath(new File(spiderDataSaveFilePath, cartoonItem.getTitle()).getAbsolutePath());
//                cartoon.setCreateTime(new Date());
//                cartoon.setSourceUrl(itemSourceUrl);
//                cartoon.setUrl(cartoonItem.getUrl());
//                //TODO libraryId
//                cartoon.setAuthor(cartoonItem.getAuthor());
//                cartoon.setDownloaded(DownloadedEnum.WAIT.getType());
//                cartoon.setSpiderId(cartoonSpider.getId());
//                //TODO 保存及校验是否存在等脏逻辑
//                cartoonService.save(cartoon);
//                if (getOneHandler != null) {
//                    getOneHandler.handle(cartoon);
//                }
//            }
//        }));
//    }
}
