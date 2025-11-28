package com.qihong.service;

import com.qihong.common.Handler;
import com.qihong.common.task.DownloadTask;
import com.qihong.common.task.FfmpegTask;
import com.qihong.common.task.executor.*;
import com.qihong.model.vo.Directory;
import com.qihong.model.vo.UserAuthenticationVO;
import com.qihong.service.impl.CartoonScanService;
import com.qihong.service.impl.MovieScanService;
import com.qihong.utils.FileUtils;
import com.qihong.utils.SubjectUtils;
import com.qihong.utils.UuidUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
public class AsyncHandleService {

    @Autowired
    @Lazy
    private IMovieService movieService;

    @Autowired
    @Lazy
    private MovieScanService movieScanService;


    @Autowired
    @Lazy
    private ITvService tvService;

    @Autowired
    @Lazy
    private ICartoonService cartoonService;

    @Autowired
    @Lazy
    private CartoonScanService cartoonScanService;


    @Autowired
    @Lazy
    private IMovieFileService movieFileService;


    @Autowired
    @Lazy
    private IMoviePreviewService moviePreviewService;


    @Autowired
    @Lazy
    private DataUpdateTaskManager dataUpdateTaskManager;

    @Autowired
    @Lazy
    private CartoonSingleTaskManager cartoonSingleTaskManager;

    @Autowired
    @Lazy
    private MovieSingleTaskManager movieSingleTaskManager;

    @Autowired
    @Lazy
    private TvSingleTaskManager tvSingleTaskManager;

    @Autowired
    @Lazy
    private FastFfmpegTaskManager fastFfmpegTaskManager;

    @Autowired
    @Lazy
    private SlowFfmpegTaskManager slowFfmpegTaskManager;

    @Autowired
    @Lazy
    private SqlMaxTaskManager sqlMaxTaskManager;

    @Autowired
    @Lazy
    private DownloadTaskManager downloadTaskManager;

    @Autowired
    @Lazy
    private BaiDuYunService baiDuYunService;

    @Autowired
    @Lazy
    private TaskService taskService;

    @Autowired
    @Lazy
    private IMusicService musicService;


    public void newMovie(Integer libraryId, File videoFile) {
        this.runDataUpdateFfmpegTask(o -> movieScanService.newMovie(libraryId, videoFile));
    }

    public void newMovieFile(Integer libraryId, File file) {
        this.runDataUpdateFfmpegTask(o -> movieScanService.newMovieFile(libraryId, file));
    }

    public void newMusicFile(Integer libraryId, File file) {
        this.runDataUpdateFfmpegTask(o -> musicService.newMusicFile(libraryId, file));
    }

    public void newMusic(Integer libraryId, File file) {
        this.runDataUpdateFfmpegTask(o -> musicService.newMusic(libraryId, file));
    }




    public void newCartoonPage(Integer libraryId, File file) {
        this.runDataUpdateFfmpegTask(o -> cartoonScanService.newCartoonPage(libraryId, file));
    }

    public void newCartoon(Integer libraryId, File cartoonDirectoryOrFile) {

        String absolutePath = cartoonDirectoryOrFile.getAbsolutePath();
        // 去除重复的任务
        if (this.cartoonSingleTaskManager.isExistKey(absolutePath)) {
            return;
        }
        this.runCartoonSingleQueueTask(new BaseTask<Void>() {
            @Override
            public Void task() {
                cartoonScanService.newCartoon(libraryId, cartoonDirectoryOrFile);
                return null;
            }

            @Override
            public String getTaskName() {
                return "添加漫画";
            }

            @Override
            public void taskFinish() {
                super.taskFinish();
                cartoonSingleTaskManager.deleteTaskKey(absolutePath);
            }
        });

    }

    public void guessAndSetCartoonCover(Integer cartoonId) {
        this.runCartoonSingleQueueTask(o -> cartoonService.guessAndSetCartoonCover(cartoonId));
    }

    public void updateFileInfo(Integer movieFileId) {
        //TODO 加锁
        this.runDataUpdateFfmpegTask(o -> movieFileService.updateFileInfo(movieFileId));

    }


//    /**
//     * 生成预览图
//     */
//    public void generatePreview(Integer moviePreviewId, MoviePreviewTypeEnum moviePreviewTypeEnum, Handler<Void> handler, Handler<Void> errorHandler) {
//
//
//        FfmpegTask ffmpegTask = (FfmpegTask) moviePreviewService.getGeneratePreviewTask(moviePreviewId, moviePreviewTypeEnum)
//                .successHandle(handler)
//                .errorHandle(errorHandler);
//
//        MoviePreview moviePreview = moviePreviewService.getById(moviePreviewId);
//        MoviePreviewRoleEnum previewRoleEnum = MoviePreviewRoleEnum.parse(moviePreview.getRole());
//        switch (previewRoleEnum) {
//            case PART -> this.runFastFfmpegTask(ffmpegTask);
//            case PREVIEW -> this.runSlowFfmpegTask(ffmpegTask);
//        }
//
//    }

    public void convertVideoAddMetadata(Integer movieFileId) {
        FfmpegTask ffmpegTask = movieService.convertVideoAddMetadata(movieFileId);
        this.runSlowFfmpegTask(ffmpegTask);
    }

    public void scan(String path, Handler<Directory.FileDomain> fileHandle) {
        scan(path, fileHandle, null);
    }

    /**
     * @param path          路径
     * @param fileHandle    单个文件的回调
     * @param allFileHandle 所有文件的回调
     */
    public void scan(String path, Handler<Directory.FileDomain> fileHandle, Handler<List<Directory.FileDomain>> allFileHandle) {
        this.runDataUpdateFfmpegTask(o -> {
            log.info("正在扫描文件 path is {}", path);
            //去重
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            List<Directory.FileDomain> allFileDomainList = new ArrayList<>();
            Directory directory = FileUtils.getDirectoryFiles(new File(path), FileUtils::isFileOrDirectory, domain -> {
                allFileDomainList.add(domain);
                fileHandle.handle(domain);
            });
            if (allFileHandle != null) {
                allFileHandle.handle(allFileDomainList);
            }

            stopWatch.stop();
            log.info("检索目录{}共花费{}秒，共{}个文件", path, stopWatch.getTotalTimeSeconds(), directory.getAllFile().size());
        });
    }

    @Async
    public void asyncHandle(Handler<Void> handler) {
        if (handler != null) {
            try {
                handler.handle(null);
            } catch (Exception e) {
                log.error("error is ", e);
            }
        }
    }


    @Async
    public void waitTimeAsyncHandle(Handler<Void> handler) {
        this.waitTimeAsyncHandle(handler, 1000);
    }

    /**
     * 延迟x毫秒后进行动作
     */
    @Async
    public void waitTimeAsyncHandle(Handler<Void> handler, Integer time) {

        try {
            Thread.sleep(time);
        } catch (Exception e) {
            log.error("error is ", e);
        }
        if (handler != null) {
            try {
                handler.handle(null);
            } catch (Exception e) {
                log.error("error is ", e);
            }
        }
    }

    public void download(DownloadTask downloadTask) {
        downloadTaskManager.addTask(downloadTask);
    }

    public void runSlowFfmpegTask(FfmpegTask ffmpegTask) {
        slowFfmpegTaskManager.addTask(ffmpegTask);
    }

    public <T> void runFastFfmpegTask(BaseTask<T> ffmpegTask) {
        fastFfmpegTaskManager.addTask(ffmpegTask);
    }

    public <T> void runSlowFfmpegTask(BaseTask<T> ffmpegTask) {
        slowFfmpegTaskManager.addTask(ffmpegTask);
    }


    public void runDataUpdateFfmpegTask(Handler<Void> handler) {
        dataUpdateTaskManager.addTask(LambdaAdapterTask.run(handler));
    }


    public void runCartoonSingleQueueTask(Handler<Void> handler) {
        cartoonSingleTaskManager.addTask(LambdaAdapterTask.run(handler));
    }

    public void runSqlTask(Handler<Void> handler) {
        sqlMaxTaskManager.addTask(LambdaAdapterTask.run(handler));
    }

    public void runBaiduUploadSmallFileTask(Handler<Void> handler, String taskName, BaseTask.ProgressHandler progressHandler) {
        baiDuYunService.addSmallFileUploadTask(new BaseTask<Void>() {
            @Override
            public Void task() throws InterruptedException {
                handler.handle(null);
                return null;
            }

            @Override
            public String getTaskName() {
                return taskName;
            }
        });
    }

    public void runBaiduUploadBigTask(Handler<Void> handler, String taskName, BaseTask.ProgressHandler progressHandler) {
        BaseTask<Void> baseTask = new BaseTask<Void>() {
            @Override
            public Void task() throws InterruptedException {
                handler.handle(null);
                return null;
            }

            @Override
            public String getTaskName() {
                return taskName;
            }
        };
        baseTask.addProgressListener(taskService.getDefaultProgressListener(baseTask));
        progressHandler.setTask(baseTask);
        baiDuYunService.addBigFileUploadTask(baseTask);
    }


    public void runMovieSingleQueueTask(Handler<Void> handler) {
        movieSingleTaskManager.addTask(LambdaAdapterTask.run(handler));
    }

    public void runTvSingleQueueTask(Handler<Void> handler) {
        tvSingleTaskManager.addTask(LambdaAdapterTask.run(handler));
    }

    private <T> void runCartoonSingleQueueTask(BaseTask<T> task) {
        cartoonSingleTaskManager.addTask(task);
    }

    private <T> void runMovieSingleQueueTask(BaseTask<T> task) {
        movieSingleTaskManager.addTask(task);
    }


    public void runSameWebTaskSync(List<Runnable> tasks) {
        UserAuthenticationVO user = SubjectUtils.getUser();
        StopWatch stopWatchAll = new StopWatch();
        stopWatchAll.start();
        CompletableFuture[] completableFutures = tasks.stream().map(v -> CompletableFuture.runAsync(() -> {
            SubjectUtils.init(user);
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            String stringUuid = UuidUtils.getStringUuid();
//            log.info("任务开始：{}", stringUuid);
            v.run();
            stopWatch.stop();
//            log.info("{} 耗时{}秒", stringUuid, stopWatch.getTotalTimeSeconds());
        })).toList().toArray(new CompletableFuture[0]);
        CompletableFuture.allOf(completableFutures).join();
        stopWatchAll.stop();
//        log.info("总耗时{}秒", stopWatchAll.getTotalTimeSeconds());
    }


    public void runSameWebTaskSync(Runnable... tasks) {
        runSameWebTaskSync(Arrays.stream(tasks).toList());
    }


}
