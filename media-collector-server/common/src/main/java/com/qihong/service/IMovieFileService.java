package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.common.task.executor.AbstractTaskManager;
import com.qihong.common.task.executor.BaseTask;
import com.qihong.model.entity.*;
import com.qihong.model.enums.MovieFileSourceEnum;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.model.vo.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public interface IMovieFileService extends IService<MovieFile> {
    /**
     * 清除数据
     *
     * @param movieId
     */
    void clearMovieFile(Integer movieId, MovieFileTypeEnum fileType);

    @Transactional
    void clearTvFile(Integer tvId, MovieFileTypeEnum movieFileTypeEnum);

    void clearMovieFile(Integer movieId, MovieFileSourceEnum sourceEnum);

    void clearMovieFile(Integer movieId, MovieFileTypeEnum movieFileTypeEnum, MovieFileSourceEnum movieFileSourceEnum);

    void clearTvFile(Integer tvId, MovieFileSourceEnum sourceEnum);

    List<MovieFile> selectByMovieIdAndType(Integer movieId, MovieFileTypeEnum... fileType);

    long countByMovieIdAndType(Integer movieId, MovieFileTypeEnum... fileType);

    long countNetworkFileByMovieIdAndTypeAndUrl(Integer movieId, MovieFileTypeEnum movieFileTypeEnum, String url);


    List<MovieFile> selectByMovieIdAndNeType(Integer movieId, MovieFileTypeEnum... fileType);

    MovieFile getByMovieIdAndType(Integer movieId, MovieFileTypeEnum fileType);

    MovieFile getByTvIdAndType(Integer tvId, MovieFileTypeEnum fileType);

    MovieFile getByTvEpisodeIdAndType(Integer tvEpisodeId, MovieFileTypeEnum typeEnum);

    MovieFile getByMovieIdAndTypeAndSource(Integer movieId, MovieFileTypeEnum fileType, MovieFileSourceEnum sourceEnum);

    /**
     * 更新文件信息 video 更新vas信息 图片更新长宽信息
     *
     * @param movieFileId 文件id
     */
    void updateFileInfo(Integer movieFileId);


    List<MovieFile> selectList(MovieFileVO movieFileVO);

    List<MovieFile> selectByCartoonId(Integer cartoonId);

    File getFileByUuid(String uuid);

    default void sort(List<MovieFile> list) {
        list.sort(Comparator.comparingInt(a -> getPageIndex(new File(a.getFilePath()).getName())));
    }


    default Integer getPageIndex(String name) {

        try {
            String target = name.toLowerCase(Locale.ROOT);
            target = target.replaceAll("\\(", "");
            target = target.replaceAll("\\)", "");
            Matcher matcher = Pattern.compile("^.*?(\\d+)\\.(jpg|webp|png|jpeg)", Pattern.DOTALL).matcher(target);
            while (matcher.find()) {
                return Integer.parseInt(matcher.group(1));
            }
        } catch (Exception e) {

        }
        return 9999999;
    }

    MovieFile getCover(Integer cartoonId);

    MovieFile newLocalTvFile(Integer libraryId, File file);


    void removeByMovieIdAndFilePath(Integer movieId, String filePath);

    MovieFile getByUuid(String uuid);

    MovieFile newLocalMovieFile(Integer movieId, File file, Integer libraryId);


    MovieFile newUploadMovieFile(Integer libraryId, String fileName, byte[] data);

    void newWaitDownloadMovieFile(Movie movie, MovieFileTypeEnum fanart, String fanartUrl);

    void newWaitDownloadTvFile(Tv tv, MovieFileTypeEnum movieFileTypeEnum, String url);

    void newWaitDownloadTvFile(TvSeason tvSeason, MovieFileTypeEnum movieFileTypeEnum, String url);

    void newWaitDownloadTvFile(TvEpisode tvEpisode, MovieFileTypeEnum movieFileTypeEnum, String url);

    void uploadBd(Integer movieFileId);

    void uploadBd(Integer movieFileId, BaseTask.ProgressHandler progressHandler);

    void checkDownloadFile(Integer movieFileId);

    List<MovieFile> selectByMovieId(Integer movieId);


    long countByFilePath(String filePath);

    List<MovieFile> selectByMd5(String md5);

    MovieFile getByFilePath(String filePath);

    void updateMovieAllFileInfo(Integer movieId);


    List<MovieFile> selectByTvId(Integer tvId);


    List<MovieFile> selectByMovieIdAndSource(Integer movieId, MovieFileSourceEnum... sourceEnum);

    List<MovieFile> selectByLibraryIdAndParentFilePath(Integer libraryId, String parentFilePath);

    long getSumFileSizeByLibraryId(Integer libraryId);

    List<LibraryBaiduUploadCondition> getLibraryBaiduUploadCondition();

    void generateAndUploadPreviewSetZip(Integer movieFileId, BaseTask.ProgressHandler progressHandler);

    void generateAndUploadPreviewVideoSetZip(Integer movieFileId, BaseTask.ProgressHandler progressHandler);


    Long getFileSizeOrUpdateFileSize(MovieFile movieFileItem);

    List<MovieFile> selectTvFileByTvIdAndType(Integer tvId, MovieFileTypeEnum... movieFileType);

    List<MovieFile> selectByTvEpisodeIdAndType(Integer tvEpisodeId, MovieFileTypeEnum... fileType);

    List<MovieFile> selectByTvSeasonId(Integer tvSeasonId);


    void handleMoveNetworkFile(MovieFile movieFile);

    void handleMoveUploadFile(MovieFile movieFile);


    /**
     * 设置新的电视剧文件数据（不保存）
     *
     * @param movieFile  文件对象
     * @param parentFile 电视剧父目录
     * @param index      index
     */
    void setNewTvFileName(MovieFile movieFile, File parentFile, Integer index);

    String getNewMovieFileName(MovieFile movieFile, String fileName, Integer index);

    void handleMoveLocalFile(MovieFile movieFile);

    List<MovieFile> selectNewFileByTvId(Integer tvId);

    List<MovieFile> selectByTvSeasonIdAndType(Integer tvSeasonId, MovieFileTypeEnum... movieFileType);

    List<MovieFile> selectTvSeasonFileByTvSeasonIdAndType(Integer tvSeasonId, MovieFileTypeEnum... movieFileType);

    List<MovieFile> selectByTvIdAndType(Integer tvId, MovieFileTypeEnum... movieFileType);

    long countByTvEpisodeId(Integer tvEpisodeId);

    List<MovieFile> selectByTvEpisodeId(Integer tvEpisodeId);

    MovieFile getByTvSeasonIdAndType(Integer tvSeasonId, MovieFileTypeEnum typeEnum);

    byte[] readByteRange(MovieFile movieFile, long start, long end) throws IOException;

    /**
     * @param os
     * @param movieFile
     * @param start     起始下标（从0开始
     * @param end       结束下标（从0开始
     * @throws IOException
     */
    void readByteRange(OutputStream os, MovieFile movieFile, long start, long end) throws IOException;


    MovieFile getByMovieIdAndTypeAndHasUrl(Integer movieId, MovieFileTypeEnum movieFileTypeEnum);

    void bind(MovieFileBindRequestVO movieFileBindRequestVO);

    MovieFile addSubtitle(MovieFileAddSubtitleRequestVO movieFileAddSubtitleRequestVO);

    void deleteSubtitle(MovieFileDeleteSubtitleRequestVO movieFileDeleteSubtitleRequestVO);

    void unbind(Integer movieFileId);

    List<MovieFile> queryRepeatMovie(Integer libraryId);

    ResponseEntity<byte[]> getPosterResponse(Integer id, Integer width, Double quality);

    ResponseEntity<byte[]> getImageResponse(String uuid, Integer width, Double quality);

    ResponseEntity<byte[]> getPreviewResponse(Integer id, Integer width, Double quality);

    ResponseEntity<byte[]> getPreviewSecondResponse(Integer movieFileId, Integer seconds, Integer width, Double quality);

    MovieFile getByMovieIdAndFileName(Integer movieId, String fileName);

    AbstractTaskManager getDataUpdateTaskManager();

    BaseTask updateCartoonPageInfo(Integer id);

    List<MovieFile> selectByOnlyTvId(Integer tvId);

    MovieFile getByOnlyTvIdAndType(Integer tvId, MovieFileTypeEnum... movieFileTypeEnum);

    List<MovieFile> selectByOnlyTvIdAndType(Integer tvId, MovieFileTypeEnum... movieFileTypeEnum);

    List<MovieFile> selectByOnlyTvIdAndSeasonId(Integer tvId, Integer tvSeasonId);

    List<MovieFile> selectByOnlyTvIdAndSeasonIdAndType(Integer tvId, Integer tvSeasonId, MovieFileTypeEnum... movieFileTypeEnum);

    void removeByCartoonId(Integer cartoonId);

    MovieFile saveLocalPage(Integer cartoonId, File cartoonPageFile, Integer libraryId);

    MovieFile getByCartoonIdAndFileName(Integer cartoonId, String cartoonFileName);
}
