package com.qihong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.qihong.model.entity.Library;
import com.qihong.model.entity.Movie;
import com.qihong.model.entity.MovieFile;
import com.qihong.service.AsyncHandleService;
import com.qihong.service.IMovieFileService;
import com.qihong.service.IMovieService;
import com.qihong.service.MessageService;
import com.qihong.utils.FileUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author qihong
 */
@Service
@Slf4j
public class MovieScanService {



    @Autowired
    private MovieFileCreatorService movieFileCreatorService;



    @Autowired
    private IMovieFileService movieFileService;



    @Autowired
    private IMovieService movieService;



    @Autowired
    private AsyncHandleService asyncHandleService;



    @Autowired
    private MessageService messageService;


    public void scanMovie(Integer id, Library library) {
        for (String filePath : StringUtils.split(library.getFilePath(), ",")) {
            List<String> movieFileList = movieFileService.list(new QueryWrapper<MovieFile>().select("file_path").eq("library_id", id)).stream().filter(Objects::nonNull).map(MovieFile::getFilePath).toList();
            asyncHandleService.scan(filePath, (file) -> {
                if (movieFileList.contains(file.getFile().getAbsolutePath())) {
                    return;
                }
                if (file.getAbsolutePath().contains("Plex Versions")) {
                    return;
                }
                if (StringUtils.containsIgnoreCase(file.getAbsolutePath(), "@eaDir")) {
                    return;
                }
                if (StringUtils.containsIgnoreCase(file.getAbsolutePath(), "#recycle")) {
                    return;
                }
                if (FileUtils.isSkip(file.getFile())) {
                    return;
                }

                if (!FileUtils.isVideo(file.getFile())) {
                    //收录影片文件
                    asyncHandleService.newMovieFile(library.getId(), file.getFile());
                } else {
                    //收录影片
                    asyncHandleService.newMovie(library.getId(), file.getFile());
                }
            });
        }
    }

    /**
     * 保存一个电影相关信息
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void newMovie(Integer libraryId, File videoFile) {
        //检测是否已有该影片
        if (this.checkNewMovie(videoFile)) {
            return;
        }

        log.info("文件系统发现新影片：{}", videoFile.getName());

        //TODO 检测是否已有该影片（多影片文件型影片 （xxx-A.mp4 xxx-b.mp4））
        //生成电影对象
        Movie movie = this.saveMovie(libraryId, videoFile);
        log.info("初始化：{}", videoFile.getName());
        movieService.init(movie.getId());
        // 检查并更新影片文件
        log.info("新增影片文件：{}", videoFile.getName());
        MovieFile movieFile = movieFileCreatorService.newLocalMovieFile(movie.getId(), videoFile, libraryId);
        log.info("获取影片文件：{}", videoFile.getName());
        setMovieFileBelonged(videoFile, movie.getId());
        log.info("通知前端：{}", videoFile.getName());
        asyncHandleService.waitTimeAsyncHandle(o -> {

            messageService.notifyAddEntity("movie", movie.getId());

        }, 3000);
        log.info("更新文件详情及VAS：{}", videoFile.getName());
        movieFileService.updateFileInfo(movieFile.getId());
        log.debug("新影片完成保存");
    }
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void newMovieFile(Integer libraryId, File file) {
//        videoFile.getDirectory().waitFileAddEnd();
        //是否主文件模式（一个文件夹一部影片，此时该文件夹内的所有照片都是该影片的海报等影片）

        //TODO 是否需要检测单文件夹模式
        //查找该文件所属影片
        MovieFile movieFileBelong = getMovieFileBelonged(file);
        if (movieFileBelong != null) {
            this.setMovieFileBelonged(file, movieFileBelong.getMovieId());
        }
        MovieFile movieFile = movieFileCreatorService.newLocalMovieFile(movieFileBelong != null ? movieFileBelong.getMovieId() : null, file, libraryId);
        if (movieFile == null) {
            log.error("异常的影片文件:{}", file.getAbsolutePath());
            return;
        }
        switch (movieFile.getMovieFileTypeEnum()) {
            case NFO -> { //TODO 分析该nfo
//                movieService.loadFromNfo(movie.getId(), movieFile.getId());
            }
            case SUBTITLE -> {
//                subtitleInfoService.newExternalSubtitle(movie, movieFile);
            }
        }


        log.info("保存成功 {}", file.getName());

        if (movieFileBelong != null) {
            asyncHandleService.waitTimeAsyncHandle(o -> messageService.notifyRefreshInfo("movie", movieFileBelong.getMovieId()), 2000);
        }

    }

    private boolean checkNewMovie(File videoFile) {
        String filePath = videoFile.getAbsolutePath();
        if (!videoFile.exists()) {
            return true;
        }
        long count = movieFileService.countByFilePath(filePath);
        //已扫描过则退出
        return count > 0;
    }

    private Movie saveMovie(Integer libraryId, File videoFile) {
        Movie movie = new Movie();
        log.info("发现一部影片：{},正在录入", videoFile.getName());
        //文件名
        movie.setOriginalFileName(videoFile.getName());
        movie.setOriginalFilePath(videoFile.getAbsolutePath());
        movie.setParentFilePath(videoFile.getParentFile().getAbsolutePath());
        movie.setNewParentFilePath(movie.getParentFilePath());
        //获取影片名
        movie.setTitle(FileUtils.getPrefixName(videoFile));
//        movie.setType(movieTypeEnum.getType());
        movie.setLibraryId(libraryId);
        movieService.save(movie);
        return movie;
    }




    private MovieFile getMovieFileBelonged(File file) {
        String parentPath = file.getAbsoluteFile().getParentFile().getAbsolutePath();
        String movieName = FileUtils.getMovieName(file);
        return movieFileService.getOne(new QueryWrapper<MovieFile>()
                .isNotNull("movie_id")
                .likeRight("file_path", new File(parentPath, movieName).getAbsolutePath().replaceAll("\\\\", "\\\\\\\\"))
                .last("limit 1 "));
    }


    private void setMovieFileBelonged(File file, Integer movieId) {
        String parentPath = file.getAbsoluteFile().getParentFile().getAbsolutePath();
        if (FileUtils.isSubtitle(file)) {
            return;
        }
        String movieName = FileUtils.getMovieName(file);
        List<Integer> collect = movieFileService.list(new QueryWrapper<MovieFile>()
                .isNull("movie_id")
                .likeRight("file_path", new File(parentPath, movieName).getAbsolutePath().replaceAll("\\\\", "\\\\\\\\"))
        ).stream().map(MovieFile::getId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(collect)) {
            return;
        }
        movieFileService.update(new LambdaUpdateWrapper<MovieFile>()
                .in(MovieFile::getId, collect)
                .set(MovieFile::getMovieId, movieId)
        );
    }
}
