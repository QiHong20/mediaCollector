package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.qihong.common.task.executor.DataUpdateTaskManager;
import com.qihong.model.entity.Cartoon;
import com.qihong.model.entity.Library;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.enums.CartoonFileTypeEnum;
import com.qihong.model.enums.CartoonSourceEnum;
import com.qihong.service.AsyncHandleService;
import com.qihong.service.ICartoonService;
import com.qihong.service.IMovieFileService;
import com.qihong.service.MessageService;
import com.qihong.utils.FileUtils;
import com.qihong.utils.PdfUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

/**
 * @author qihong
 */
@Service
@Slf4j
public class CartoonScanService {

    // 用于存储文件夹级别的锁对象
    private final ConcurrentHashMap<String, Lock> folderLocks = new ConcurrentHashMap<>();
    private final ReentrantLock globalLock = new ReentrantLock();

    @Autowired
    private IMovieFileService movieFileService;


    @Autowired
    private MovieFileCreatorService movieFileCreatorService;


    @Autowired
    private MessageService messageService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private CartoonScanService cartoonScanService;


    @Autowired
    private ICartoonService cartoonService;


    @Autowired
    private DataUpdateTaskManager dataUpdateTaskManager;

    private void newPdfCartoon(Integer libraryId, File cartoonDirectory) {
        Cartoon cartoonDb = cartoonService.getByFilePath(cartoonDirectory.getAbsolutePath());
        if (cartoonDb != null) {
            return;
        }
        //漫画名称通过文件夹获取
        Cartoon cartoon = new Cartoon();
        cartoon.setSource(CartoonSourceEnum.LOCAL.getType());
        cartoon.wrap(cartoonDirectory);
        cartoon.setLibraryId(libraryId);

        File[] files = cartoonDirectory.getParentFile().listFiles(FileUtils::isCartoonInfoFile);
        //检测统计目录是否存在info文件
        if (Objects.equals(ArrayUtils.getLength(files), 1)) {
            assert files != null;
            cartoon.setInfoFilePath(files[0].getAbsolutePath());
        }
        cartoon.setFileType(CartoonFileTypeEnum.PDF.type);
        cartoonService.save(cartoon);

        cartoonService.updateFromNfo(cartoon.getId(), false);


        PdfUtils.PdfDataVO analysis = PdfUtils.analysis(cartoonDirectory);
        for (int i = 1; i <= analysis.getList().size(); i++) {
            PdfUtils.PdfDataVO.PdfImageInfoVO pdfImageInfoVO = analysis.getList().get(i - 1);

            MovieFile movieFile = movieFileCreatorService.newPdfCartoonPageFile(cartoon.getId(), i, pdfImageInfoVO, analysis, libraryId);
            asyncHandleService.waitTimeAsyncHandle((o) -> dataUpdateTaskManager.addTask(movieFileService.updateCartoonPageInfo(movieFile.getId())), 10000);
        }


        log.info("添加一个漫画：{}", cartoon.getTitle());

        asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyAddEntity("cartoon", cartoon.getId()), 3000);

    }

    private void newDirectoryCartoon(Integer libraryId, File cartoonDirectory) {
        Cartoon cartoonDb = cartoonService.getByFilePath(cartoonDirectory.getAbsolutePath());
        if (cartoonDb != null) {
            this.setMovieFileBelonged(cartoonDirectory, cartoonDb.getId());
            return;
        }
        //漫画名称通过文件夹获取
        Cartoon cartoon = new Cartoon();
        cartoon.setFileType(CartoonFileTypeEnum.IMAGE.type);

        cartoon.setSource(CartoonSourceEnum.LOCAL.getType());
        cartoon.wrap(cartoonDirectory);
        cartoon.setLibraryId(libraryId);

        File[] files = cartoonDirectory.listFiles(FileUtils::isCartoonInfoFile);
        //检测统计目录是否存在info文件
        if (Objects.equals(ArrayUtils.getLength(files), 1)) {
            assert files != null;
            cartoon.setInfoFilePath(files[0].getAbsolutePath());
        }
        cartoonService.save(cartoon);

        cartoonService.updateFromNfo(cartoon.getId(), false);


        this.setMovieFileBelonged(cartoonDirectory, cartoon.getId());
        log.info("添加一个漫画：{}", cartoon.getTitle());
        asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyAddEntity("cartoon", cartoon.getId()), 3000);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void newCartoon(Integer libraryId, File cartoonDirectory) {

        if (FileUtils.isDirectory(cartoonDirectory)) {
            //图片漫画
            this.newDirectoryCartoon(libraryId, cartoonDirectory);
        } else if (FileUtils.isPdf(cartoonDirectory)) {
            //pdf漫画
            this.newPdfCartoon(libraryId, cartoonDirectory);
        }


    }

    private Integer getCartoonId(File cartoonPageFile) {
        Cartoon cartoon = cartoonService.getByFilePath(cartoonPageFile.getParentFile().getAbsolutePath());

        if (cartoon == null) {
            return null;
        }
        return cartoon.getId();


    }

    public void newCartoonPage(Integer libraryId, File cartoonPageFile) {
        MovieFile cartoonPageDb = movieFileService.getByFilePath(cartoonPageFile.getAbsolutePath());
        if (cartoonPageDb != null && cartoonPageDb.getCartoonId() != null) {
            //已存在 则退出
            return;
        }
        Integer cartoonId = this.getCartoonId(cartoonPageFile);
        if (cartoonId == null) {
            Lock folderLock = getFolderLock(cartoonPageFile.getParentFile().getAbsolutePath());
            boolean isGetLock = false;
            try {
                isGetLock = folderLock.tryLock(1, TimeUnit.MINUTES);
                cartoonId = this.getCartoonId(cartoonPageFile);
                if (cartoonId == null) {
                    cartoonScanService.newCartoon(libraryId, cartoonPageFile.getParentFile());
                    cartoonId = this.getCartoonId(cartoonPageFile);
                }
            } catch (Exception e) {
                log.error("error is ", e);
            } finally {
                if (isGetLock) {
                    folderLock.unlock();
                    folderLocks.remove(cartoonPageFile.getParentFile().getAbsolutePath());
                }
            }
        }


        if (cartoonPageDb == null) {
            //保存漫画页
            MovieFile movieFile = movieFileCreatorService.newLocalCartoonFile(cartoonId, cartoonPageFile, libraryId);
            asyncHandleService.waitTimeAsyncHandle((o) -> dataUpdateTaskManager.addTask(movieFileService.updateCartoonPageInfo(movieFile.getId())), 10000);
            log.info("保存成功 {}", cartoonPageFile.getName());
        } else {
            this.setMovieFileBelonged(cartoonPageFile.getParentFile(), cartoonId);
        }
    }

    private Lock getFolderLock(String folderPath) {
        return folderLocks.computeIfAbsent(folderPath, k -> new ReentrantLock());
    }

    private void cleanupFolderLock(String folderPath) {
        globalLock.lock();
        try {
            Lock lock = folderLocks.get(folderPath);
            if (lock != null && !((ReentrantLock) lock).hasQueuedThreads()) {
                folderLocks.remove(folderPath);
            }
        } finally {
            globalLock.unlock();
        }
    }

    private void setMovieFileBelonged(File cartoonDirectory, Integer cartoonId) {
        List<Integer> collect = movieFileService.list(new QueryWrapper<MovieFile>()
                        .isNull("cartoon_id")
                        .eq("parent_file_path", cartoonDirectory.getAbsolutePath()))
                .stream().map(MovieFile::getId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(collect)) {
            return;
        }
        movieFileService.update(new LambdaUpdateWrapper<MovieFile>().in(MovieFile::getId, collect).set(MovieFile::getCartoonId, cartoonId));
    }


    public void scanCartoon(Integer id, Library library) {
        //预热所有的漫画图片
        List<String> pageFilePathList = movieFileService.list(new QueryWrapper<MovieFile>()
                        .select("file_path")
                        .eq("library_id", id)
                        .isNotNull("cartoon_id")
                )
                .stream()
                .filter(Objects::nonNull).map(MovieFile::getFilePath)
                .filter(Objects::nonNull).toList();
        //预热所有pdf
        List<String> cartoonPdfPathList = cartoonService.list(new QueryWrapper<Cartoon>()
                        .select("file_path")
                        .eq("file_type", 2)
                        .eq("library_id", id))
                .stream()
                .map(Cartoon::getFilePath).toList();

        for (String filePath : StringUtils.split(library.getFilePath(), ",")) {
            //扫描漫画
            asyncHandleService.scan(filePath, (file) -> {
                if (StringUtils.containsIgnoreCase(file.getAbsolutePath(), "@eaDir")) {
                    return;
                }
                //漫画图片
                if (FileUtils.isImage(file.getFile()) || FileUtils.isVideo(file.getFile())) {
                    //已收录
                    if (pageFilePathList.contains(file.getFile().getAbsolutePath())) {
                        return;
                    }
                    asyncHandleService.newCartoonPage(library.getId(), file.getFile());
                }
                //pdf漫画
                else if (FileUtils.isPdf(file.getFile())) {
                    //已收录
                    if (cartoonPdfPathList.contains(file.getFile().getAbsolutePath())) {
                        return;
                    }
                    cartoonScanService.newCartoon(library.getId(), file.getFile());
                }
            });
        }
    }
}
