package com.qihong.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.common.task.FfmpegTask;
import com.qihong.model.entity.Library;
import com.qihong.model.entity.Movie;
import com.qihong.model.vo.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.List;

public interface IMovieService extends IService<Movie>, IComputeSimilarityService {

    /**
     * 新增一部电影 ，同时保存movieFile
     *
     * @param libraryId 库
     * @param file      文件
     */
    void newMovie(Integer libraryId, File file);

    /**
     * 保存影片文件 library库中的所有文件（除了视频类型）
     *
     * @param libraryId 库
     * @param file    文件
     */
    void newMovieFile(Integer libraryId, File file);


    long countByFullPath(String filePath);


    void loadFromNfo(Integer movieId, Integer movieFileId);

    Movie getAllById(Integer movieId);

    Movie getAllById(Integer movieId, Boolean useCache);

    /**
     * 重命名整理影片文件
     */
    void fileOrganize(Integer movieId);

    /**
     * 分离
     */
    @Transactional
    void detach(Integer movieId);

    void removeOne(Integer movieId);


    @Transactional
    void removeOne(Integer movieId, Boolean clearMovieFile);

    List<Movie> selectMovieList(MovieVO movieVo);

    Page<Movie> selectMoviePage(Page<Movie> page, MovieVO movieVo);


    String generateNfoText(Integer movieId);


    List<Movie> selectNotMatchedList();

    void init(Integer movieId);

    FfmpegTask convertVideoAddMetadata(Integer movieFileId);

    void edit(MovieUpdateRequestVO movieUpdateRequestVO);


    void checkAndRecoveryData(Integer movieId);

    @Transactional
    void markNeedAnalysisSimilarity(Integer movieId);

    void computeSimilarity(Integer libraryId);


    @Transactional
    void computeSimilarity(Library library, Movie compareAMovie);

    void reGenerateNfoFile(Integer movieId);

    void merge(MovieMergeRequestVO movieMergeRequestVO);

    Movie copyMovie(Integer movieId);

    void sortVideo(List<MovieFileSortRequestVO> movieFileSortRequestList);

    ResponseEntity<byte[]> getPosterResponse(Integer movieId, Integer width, Double quality);

    ResponseEntity<byte[]> getPreviewResponse(Integer movieId, Integer width, Double quality);

    ResponseEntity<byte[]> getPreviewSecondResponse(Integer movieId, Integer second, Integer width, Double quality);

    ResponseEntity<byte[]> getPreviewMp4Response(Integer movieId, Integer width, Double quality);

    ResponseEntity<byte[]> getBackgroundResponse(Integer movieId, Integer width, Double quality);

    void refreshRate(Integer movieId);

    void refreshBackground(Integer movieId);

    void changeLibrary(MovieChangLibraryVO movieChangLibraryVO);

    void configPoster(MovieConfigPosterRequestVO movieChangLibraryVO);

    void refreshPoster(Integer id);

    void updateOneAndClearCache(Movie movie);

    @Transactional
    void clearCache(Integer movieId);

    void batchRename(List<BatchRenameRequestVO.RenameEntityVO> renameData);

    List<Movie> queryRepeatMovie(Integer libraryId);

    List<Movie> queryRepeatNameMovie(Integer libraryId);

    List<String> getYearList(Integer libraryId);

    List<String> getYearsList(Integer libraryId);

    List<String> getMpaaList(Integer libraryId);

    List<String> getCountryList(Integer libraryId);

    List<ResolutionVO> getResolutionList(Integer libraryId);

    List<Movie>  selectByLibraryId(Integer libraryId);

    Movie getByLibraryIdAndTitle(Integer libraryId, String title);
}
