package com.qihong.service.impl;

import com.aliyuncs.utils.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qihong.model.entity.Movie;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.SubtitleInfo;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.model.enums.SubtitleSourceEnum;
import com.qihong.model.mapper.SubtitleInfoMapper;
import com.qihong.service.BaseDataService;
import com.qihong.service.IMovieFileService;
import com.qihong.service.IMovieService;
import com.qihong.service.ISubtitleInfoService;
import com.qihong.utils.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.List;

/**
 * @author qihong
 */
@Service
public class SubtitleInfoServiceImpl extends ServiceImpl<SubtitleInfoMapper, SubtitleInfo> implements ISubtitleInfoService {

    @Autowired
    private ISubtitleInfoService subtitleInfoService;

    @Autowired
    private BaseDataService baseDataService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private IMovieService movieService;

    @Override
    @Transactional
    public void save(List<SubtitleInfo> subtitleInfos) {
        for (SubtitleInfo subtitleInfo : subtitleInfos) {
            subtitleInfoService.save(subtitleInfo);
        }
    }

    @Override
    public List<SubtitleInfo> selectByMovieId(Integer movieId) {
        List<SubtitleInfo> subtitleInfoList = subtitleInfoService.list(new QueryWrapper<SubtitleInfo>().eq("movie_id", movieId));
        for (SubtitleInfo subtitleInfo : subtitleInfoList) {
            if (StringUtils.isEmpty(subtitleInfo.getLanguageTitle())) {
                subtitleInfo.setLanguageTitle(baseDataService.getChinese(subtitleInfo.getLanguage()));
            }
        }
        return subtitleInfoList;
    }

    @Override
    public List<SubtitleInfo> selectByMovieFileId(Integer movieFileId) {
        List<SubtitleInfo> subtitleInfoList = subtitleInfoService.list(new QueryWrapper<SubtitleInfo>().eq("movie_file_id", movieFileId));
        for (SubtitleInfo subtitleInfo : subtitleInfoList) {
            if (StringUtils.isEmpty(subtitleInfo.getLanguageTitle())) {
                subtitleInfo.setLanguageTitle(baseDataService.getChinese(subtitleInfo.getLanguage()));
            }
        }
        return subtitleInfoList;
    }


    @Override
    public List<SubtitleInfo> selectByTvEpisodeId(Integer tvEpisodeId) {
        List<SubtitleInfo> subtitleInfoList = subtitleInfoService.list(new QueryWrapper<SubtitleInfo>().eq("tv_episode_id", tvEpisodeId));
        for (SubtitleInfo subtitleInfo : subtitleInfoList) {
            if (StringUtils.isEmpty(subtitleInfo.getLanguageTitle())) {
                subtitleInfo.setLanguageTitle(baseDataService.getChinese(subtitleInfo.getLanguage()));
            }
        }
        return subtitleInfoList;
    }

    @Override
    public List<SubtitleInfo> selectNestByMovieFileId(Integer movieFileId) {
        return subtitleInfoService.list(new QueryWrapper<SubtitleInfo>()
                .eq("source", SubtitleSourceEnum.BUILTIN.getType())
                .eq("movie_file_id", movieFileId));
    }

    @Override
    public SubtitleInfo getByMovieFileId(Integer movieFileId) {
        return subtitleInfoService.getOne(new QueryWrapper<SubtitleInfo>()
                .ne("source", SubtitleSourceEnum.BUILTIN.getType())
                .eq("movie_file_id", movieFileId));
    }

    @Override
    public void clear(Integer movieFileId) {
        subtitleInfoService.remove(new QueryWrapper<SubtitleInfo>().eq("movie_file_id", movieFileId));
    }

    @Override
    @Transactional
    public void addSubtitleToMovieFile(Integer movieId, File subtitleFile) {
        Movie movie = movieService.getById(movieId);
        //字幕信息入库
        MovieFile movieFile = new MovieFile();
        movieFile.setMovieId(movieId);
        movieFile.setLibraryId(movie.getLibraryId());
        movieFile.setType(MovieFileTypeEnum.SUBTITLE.getType());
        movieFile.setFileSize(subtitleFile.length());
        movieFile.setFilePath(subtitleFile.getAbsolutePath());
        movieFile.setParentFilePath(subtitleFile.getParentFile().getAbsolutePath());
        movieFile.setFileName(subtitleFile.getName());
        movieFileService.save(movieFile);
        SubtitleInfo subtitleInfo = new SubtitleInfo();
        subtitleInfo.setFormat(".srt");
        subtitleInfo.setMovieId(movieId);
        subtitleInfo.setSource(SubtitleSourceEnum.EXTERNAL.getType());
        subtitleInfo.setMovieFileId(movieFile.getId());
        subtitleInfoService.save(subtitleInfo);
    }

    @Override
    public void newExternalSubtitle(Movie movie, MovieFile movieFile) {
        SubtitleInfo subtitleInfo = new SubtitleInfo();
        subtitleInfo.setMovieId(movie.getId());
        subtitleInfo.setSource(SubtitleSourceEnum.EXTERNAL.getType());
        subtitleInfo.setMovieFileId(movieFile.getId());
        subtitleInfo.setFormat(FileUtils.getSuffixName(movieFile.getFilePath()));
        subtitleInfoService.save(subtitleInfo);

    }
}
