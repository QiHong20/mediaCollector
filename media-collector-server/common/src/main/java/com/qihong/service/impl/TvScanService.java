package com.qihong.service.impl;

import com.qihong.model.entity.Library;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.Tv;
import com.qihong.service.AsyncHandleService;
import com.qihong.service.IMovieFileService;
import com.qihong.service.ITvService;
import com.qihong.service.MessageService;
import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.Arrays;
import java.util.List;

/**
 *
 */
@Service
@Slf4j
public class TvScanService {
    @Autowired
    private ITvService tvService;

    @Autowired
    private TvScanService tvScanService;


    @Autowired
    private MessageService messageService;



    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private AsyncHandleService asyncHandleService;


    public void scanTv(Integer id, Library library) {
        //库文件夹列表
        String[] libraryFilePathList = StringUtils.split(library.getFilePath(), ",");
        for (String libraryFilePath : libraryFilePathList) {
            //先生成电视剧
            File root = new File(libraryFilePath);
            if (!root.exists()) {
                log.info("未找到该文件夹【{}】", libraryFilePath);
                continue;
            }
            File[] files = root.listFiles(File::isDirectory);
            if (ArrayUtils.isEmpty(files)) {
                continue;
            }
            log.info("正在检测电视剧【{}】，子文件夹为：{}", libraryFilePath, JsonUtils.toJson(Arrays.stream(files).map(File::getAbsolutePath).toList()));
            for (File file : files) {
                if (StringUtils.contains(file.getAbsolutePath(), "#recycle")) {
                    continue;
                }
                if (StringUtils.containsIgnoreCase(file.getAbsolutePath(), "@eaDir")) {
                    continue;
                }
                if (!this.checkIsTv(file)) {
                    continue;
                }
                asyncHandleService.runSqlTask((o) -> {
                    log.info("检测电视剧文件夹{}", file.getName());
                    //添加电视剧
                    Tv tv = tvScanService.newTv(library.getId(), file);
                    //TODO 收集EXTRA 文件
                    //分析文件
                    List<MovieFile> movieFileList = movieFileService.selectNewFileByTvId(tv.getId());
                    for (MovieFile movieFile : movieFileList) {
                        asyncHandleService.runDataUpdateFfmpegTask(oo -> tvService.analysisMovieFile(movieFile.getId()));
                    }
                    if (tv.getIsNew()) {
                        asyncHandleService.waitTimeAsyncHandle(oo -> messageService.notifyAddEntity("tv", tv.getId()), 1000);
                    }

                });
            }
        }

    }

    /**
     * 新增一个电视剧，单个文件夹
     * 单独事务
     *
     * @param libraryId 库id
     * @param directory 文件夹
     */
    @Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRES_NEW)
    public Tv newTv(Integer libraryId, File directory) {
        Tv tv = tvService.getByFilePath(directory.getAbsolutePath());

        if (tv == null) {
            log.info("文件系统发现新电视剧：{}", directory.getName());
            //生成tv对象
            tv = this.addTv(libraryId, directory);
            tv.setIsNew(true);
        }
        //收集电视剧文件
        tvService.collectTvFile(tv.getId());
        return tv;

    }

    private Tv addTv(Integer libraryId, File tvDirectory) {
        log.info("发现一部电视剧：{},正在录入", tvDirectory.getAbsolutePath());
        //保存tv对象
        Tv tv = new Tv();
        //文件名
        tv.setOriginalFileName(tvDirectory.getName());
        tv.setOriginalFilePath(tvDirectory.getAbsolutePath());
        tv.setFilePath(tvDirectory.getAbsolutePath());
        tv.setFileName(tvDirectory.getName());
        tv.setParentFilePath(tvDirectory.getParentFile().getAbsolutePath());
        tv.setNewParentFilePath(tv.getParentFilePath());
        //获取影片名
        tv.setTitle(tvDirectory.getName());
        tv.setLibraryId(libraryId);
        tvService.save(tv);
        return tv;
    }

    /**
     * 检测是否是电视剧
     */
    private boolean checkIsTv(File file) {
        if (!file.isDirectory()) {
            return false;
        }
        File[] files = file.listFiles(File::isDirectory);
        if (ArrayUtils.isEmpty(files)) {
            return false;
        }
        log.info("正在检测【{}】是否为电视剧，子文件夹为：{}", file.getAbsolutePath(), JsonUtils.toJson(Arrays.stream(files).map(File::getAbsolutePath).toList()));
        for (File subDir : files) {
            if (StringUtils.containsIgnoreCase(subDir.getName(), "season")) {
                return true;
            }
        }
        return false;
    }
}




