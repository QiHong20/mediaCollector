package com.qihong.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.qihong.common.task.executor.DataUpdateTaskManager;
import com.qihong.common.task.executor.LambdaAdapterTask;
import com.qihong.model.entity.Library;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.utils.FileUtils;
import com.qihong.utils.JsonUtils;
import io.methvin.watcher.DirectoryWatcher;
import io.methvin.watcher.hashing.FileHasher;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

//@Component
@Slf4j
public class LibraryFileWatchService {

    @Autowired
    private ILibraryService libraryService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private IMovieService movieService;

    @Autowired
    private AsyncHandleService asyncHandleService;

    @Autowired
    private MessageService messageService;

    private DirectoryWatcher watcher = null;

    @Autowired
    private DataUpdateTaskManager dataUpdateTaskManager;

    private Map<String, Integer> rootToLibraryId = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        dataUpdateTaskManager.addTask(new LambdaAdapterTask(o -> {
            try {
                this.initWatch();
            } catch (Exception e) {
                log.error("error is", e);
            }
        }));
    }

    public void close() {
        try {
            if (watcher != null) {
                watcher.close();
            }
        } catch (Exception e) {
            log.error("error is", e);
        }
    }

    public void initWatch() throws IOException {
        this.close();

        List<Library> list = libraryService.list(new QueryWrapper<Library>().eq("type", 1));
        List<Path> pathList = new ArrayList<>();
        for (Library library : list) {
            List<String> filePath = Arrays.stream(StringUtils.split(library.getFilePath(), ",")).toList();
            List<Path> collect = filePath.stream()
                    .distinct()
                    .map(File::new)
                    .filter(File::exists)
                    .map(File::toPath)
                    .peek(v -> rootToLibraryId.put(v.toFile().getAbsolutePath(), library.getId()))
                    .toList();
            pathList.addAll(collect);
        }
        log.info("正在监听文件系统：{}", JsonUtils.toJson(pathList.stream().map(Path::toAbsolutePath).collect(Collectors.toList())));
        watcher = DirectoryWatcher.builder()
                .paths(pathList)
//                .watchService(FileSystems.getDefault().newWatchService())
                .listener(event -> {
                    switch (event.eventType()) {
                        case CREATE -> { /* file created */
                            log.info("create file:{}", event.path().toString());
                            Integer libraryId = rootToLibraryId.get(event.rootPath().toFile().getAbsolutePath());
                            onCreateFile(libraryId, event.path().toFile());
                        }
                        case MODIFY -> {  /* file modified */
                            log.info("modify file:{}", event.path().toString());
                            Integer libraryId = rootToLibraryId.get(event.rootPath().toFile().getAbsolutePath());
                            onModifyFile(libraryId, event.path().toFile());
                        }
                        case DELETE -> { /* file deleted */
                            log.info("delete file:{}", event.path().toString());
                            Integer libraryId = rootToLibraryId.get(event.rootPath().toFile().getAbsolutePath());
                            onDeleteFile(libraryId, event.path().toFile());
                        }
                    }
                })
                // use the last modified time as a "hash" to determine if the file has changed
//                .fileHashing(false)
                .fileHasher(FileHasher.LAST_MODIFIED_TIME)
                .build();
        watcher.watchAsync();
        log.info("监听文件系统成功");
    }


    private void onDeleteFile(Integer libraryId,File file) {
        log.info("delete file:{}", file.getAbsolutePath());
        //检测是否存在库中 ，不存在则跳过
        //存在库中则检测文件类型 非影片则直接删除 并通知ui
        MovieFile movieFile = MovieFile.from(file);
        MovieFile movieFileLocal = movieFileService.getByFilePath(movieFile.getFilePath());
        switch (movieFileLocal.getMovieFileTypeEnum()) {
            case VIDEO -> {
                //延迟处理
                asyncHandleService.waitTimeAsyncHandle(voidO -> {
                    if (file.exists()) {
                        return;
                    }
                    // 影片文件删除情况
                    // 如果该影片是多视频文件情况 则直接删除视频文件并通知ui
                    // 否则删除该影片
                    List<MovieFile> movieFiles = movieFileService.selectByMovieIdAndType(movieFileLocal.getMovieId(), MovieFileTypeEnum.VIDEO);
                    if (CollectionUtils.size(movieFiles) > 1) {
                        movieFileService.removeById(movieFileLocal.getId());
                    } else if (Objects.equals(CollectionUtils.size(movieFiles), 1)) {
                        movieService.removeOne(movieFileLocal.getMovieId());
                    }
                    if (movieFileLocal.getMovieId() != null) {
                        asyncHandleService.waitTimeAsyncHandle((o) -> messageService.notifyRefreshInfo("movie", movieFileLocal.getMovieId()), 3000);
                    }
                }, 5000);
            }
            default -> {
                movieFileService.removeById(movieFileLocal.getId());
                log.info("删除一个影片文件:{}", JsonUtils.toJson(movieFileLocal));
                if (movieFileLocal.getMovieId() != null) {
                    asyncHandleService.waitTimeAsyncHandle((o) -> messageService.notifyRefreshInfo("movie", movieFileLocal.getMovieId()), 2000);
                }
            }
        }
    }

    private void onCreateFile(Integer libraryId, File file) {

        //检测是否存在库中
        MovieFile movieFileLocal = movieFileService.getByFilePath(file.getAbsolutePath());
        if (movieFileLocal == null) {
            MovieFile movieFile = MovieFile.from(file);
            if (FileUtils.isVideo(file)) {
                //新增逻辑
                log.info("新增一个影片:{}", JsonUtils.toJson(movieFile));
                asyncHandleService.newMovie(libraryId, file);
            } else {
                //新增逻辑
                log.info("新增一个影片文件:{}", JsonUtils.toJson(movieFile));
                asyncHandleService.newMovieFile(libraryId, file);
            }

        } else {
            //已存在的则直接刷新下文件属性
//            asyncHandleService.updateFileInfo(movieFileLocal.getId());
        }
    }

    private void onModifyFile(Integer libraryId,File file) {

        //检测是否存在库中
        MovieFile movieFileLocal = movieFileService.getByFilePath(file.getAbsolutePath());
        if (movieFileLocal == null) {
            //新增逻辑
//            log.info("新增一个影片文件:{}", JsonUtils.toJson(movieFile));
//            asyncHandleService.newMovieFile(libraryId, file);
        } else {
            MovieFile movieFile = MovieFile.from(file);
            //已存在的则直接刷新下文件属性
            asyncHandleService.updateFileInfo(movieFileLocal.getId());
        }
    }


}
