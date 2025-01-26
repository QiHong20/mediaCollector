package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.common.task.FfmpegTask;
import com.qihong.model.entity.MoviePreview;
import com.qihong.model.enums.MoviePreviewRoleEnum;
import com.qihong.model.enums.MoviePreviewSourceEnum;
import com.qihong.model.enums.MoviePreviewTypeEnum;
import com.qihong.model.vo.CreateMoviePreviewRequestVO;
import com.qihong.model.vo.DeleteMoviePreviewRequestVO;
import com.qihong.model.vo.MoviePreviewVO;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.List;

public interface IMoviePreviewService extends IService<MoviePreview> {

    /**
     * 获取生成预览图任务
     *
     * @param moviePreviewId       预览图id
     * @param moviePreviewRoleEnum 角色
     * @param moviePreviewType     类型
     * @param destFile             存储文件
     */
    FfmpegTask getGeneratePreviewTask(Integer moviePreviewId, MoviePreviewRoleEnum moviePreviewRoleEnum, MoviePreviewTypeEnum moviePreviewType, File destFile);




    List<MoviePreview> selectByMovieIdAndRole(Integer movieId, MoviePreviewRoleEnum part);

    List<MoviePreview> selectByTvIdAndRole(Integer movieId, MoviePreviewRoleEnum part);

    List<MoviePreview> selectByMovieFileIdAndRole(Integer movieFileId, MoviePreviewRoleEnum part);

    @Transactional
    void init(Integer movieId, Integer movieFileIdx);

    void init(Integer movieFileId);


    List<MoviePreview> selectByMovieId(Integer movieId);

    List<MoviePreview> selectByTvId(Integer tvId);

    MoviePreview getByUuidOrGifUuid(String uuid);

    long countByMovieFileId(Integer movieFileId);

    MoviePreview getByMovieIdAndRole(Integer movieId, MoviePreviewRoleEnum previewRoleEnum);

    MoviePreview getByMovieFileIdAndRole(Integer movieFileId, MoviePreviewRoleEnum previewRoleEnum);

    MoviePreview getPosterByMovieId(Integer movieId);

    ResponseEntity<byte[]> getThumbResponse(Integer id, Integer width, Double quality);

    ResponseEntity<byte[]> getVideoPreviewResponse(Integer id);

    ResponseEntity<byte[]> getVideoPreviewMp4Response(Integer id, Double duration);

    ResponseEntity<byte[]> getVideoPreviewGifResponse(Integer id, Integer width, Double duration);
    ResponseEntity<byte[]> getVideoPreviewMp4Response(Integer id);

    ResponseEntity<byte[]> getVideoPreviewGifResponse(Integer id, Integer width);

    void create(CreateMoviePreviewRequestVO createMoviePreviewRequestVO);

    List<MoviePreview> selectList(MoviePreviewVO moviePreviewVO);

    List<MoviePreview> selectByMovieFileIdAndRoleAndSource(Integer movieFileId, MoviePreviewRoleEnum moviePreviewRoleEnum, MoviePreviewSourceEnum moviePreviewSourceEnum);

    List<MoviePreview> selectByLibraryIdAndSource(@NotNull Integer libraryId, MoviePreviewSourceEnum moviePreviewSourceEnum);

    void delete(DeleteMoviePreviewRequestVO deleteMoviePreviewRequestVO);
}
