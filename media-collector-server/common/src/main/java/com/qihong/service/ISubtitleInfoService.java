package com.qihong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qihong.model.entity.Movie;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.SubtitleInfo;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.List;

public interface ISubtitleInfoService extends IService<SubtitleInfo> {
    @Transactional
    void save(List<SubtitleInfo> subtitleInfos);

    List<SubtitleInfo> selectByMovieId(Integer movieId);

    List<SubtitleInfo> selectByMovieFileId(Integer movieFileId);

    void clear(Integer movieFileId);

    @Transactional
    void addSubtitleToMovieFile(Integer movieId, File subtitleFile);

    void newExternalSubtitle(Movie movie, MovieFile movieFile);

    List<SubtitleInfo> selectByTvEpisodeId(Integer tvEpisodeId);

    List<SubtitleInfo> selectNestByMovieFileId(Integer movieFileId);

    SubtitleInfo getByMovieFileId(Integer movieFileId);
}
