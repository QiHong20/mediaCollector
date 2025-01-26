package com.qihong.task;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.qihong.model.entity.CartoonPage;
import com.qihong.model.entity.Library;
import com.qihong.model.enums.CartoonPageSourceEnum;
import com.qihong.model.enums.DownloadedEnum;
import com.qihong.model.enums.LibraryTypeEnum;
import com.qihong.service.AsyncHandleService;
import com.qihong.service.ICartoonPageService;
import com.qihong.service.ICartoonService;
import com.qihong.service.ILibraryService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.List;

@Component
@Slf4j
public class CartoonPageDownloadTask {

    @Autowired
    private ICartoonService cartoonService;

    @Autowired
    private ICartoonPageService cartoonPageService;

    @Autowired
    private ILibraryService libraryService;


    @Autowired
    private AsyncHandleService asyncHandleService;


    @Value("${spring.profiles.active}")
    private String active;


    @PostConstruct
    public void init() {

        if (!StringUtils.equalsIgnoreCase(active, "home")) {
            return;
        }

        List<Library> list = libraryService.selectByType(LibraryTypeEnum.CARTOON);

        for (Library library : list) {
            List<String> filePathList = library.getFilePathList();
            boolean isNotExist = false;
            for (String filePath : filePathList) {
                if (!new File(filePath).exists()) {
                    isNotExist = true;
                    break;
                }
            }
            if (isNotExist) {
                continue;
            }
            LambdaUpdateWrapper<CartoonPage> wrapper = new LambdaUpdateWrapper<>();

            wrapper.eq(CartoonPage::getDownloaded, DownloadedEnum.DOWNLOADING.getType());
            wrapper.eq(CartoonPage::getLibraryId, library.getId());
            wrapper.set(CartoonPage::getDownloaded, DownloadedEnum.WAIT.getType());

            cartoonPageService.update(wrapper);
        }


    }

    @Scheduled(cron = "*/55 * * * * *")
    public void checkPageFileSize() {
        List<CartoonPage> list = cartoonPageService.list(new QueryWrapper<CartoonPage>().eq("downloaded", 1).isNull("file_size"));

        for (CartoonPage cartoonPage : list) {
            try {
                File file = new File(cartoonPage.getFilePath());
                if (!file.exists()) {
                    continue;
                }

                cartoonPage.setFileSize(file.length());
                cartoonPageService.updateById(cartoonPage);
            } catch (Exception e) {

            }

        }
    }

    @Scheduled(cron = "*/55 * * * * *")
    public void downloadPage() {
        log.debug("downloadPage start");
        List<Library> libraryList = libraryService.selectByType(LibraryTypeEnum.CARTOON);
        for (Library library : libraryList) {
            List<String> filePathList = library.getFilePathList();
            boolean isNotExist = false;
            for (String filePath : filePathList) {
                if (!new File(filePath).exists()) {
                    isNotExist = true;
                    break;
                }
            }
            if (isNotExist) {
                continue;
            }
            List<CartoonPage> cartoonPageList = cartoonPageService.list(new QueryWrapper<CartoonPage>()
                    .eq("source", CartoonPageSourceEnum.NETWORK.getType())
                    .eq("library_id", library.getId())
                    .eq("downloaded", DownloadedEnum.WAIT.getType()));

            cartoonPageList.forEach(v -> cartoonPageService.download(v.getId()));
        }


        log.debug("downloadPage end");
    }

    /**
     * 检测是否有正在下载的漫画并通知前端
     */
    @Scheduled(cron = "*/5 * * * * *")
    public void checkDownloading() {


        List<CartoonPage> cartoonPageList = cartoonPageService.list(new QueryWrapper<CartoonPage>()
                .eq("source", CartoonPageSourceEnum.NETWORK.getType())
                .eq("downloaded", DownloadedEnum.DOWNLOADING.getType()));

//        cartoonPageList.forEach(v -> cartoonPageService.download(v.getId()));

    }


}
