package com.qihong.service.impl;

import com.qihong.model.entity.*;
import com.qihong.model.enums.MovieFileSourceEnum;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.model.enums.ResourceSourceTypeEnum;
import com.qihong.service.IMovieFileService;
import com.qihong.service.IResourceService;
import com.qihong.utils.FileUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;

@Service
@Slf4j
public class MovieFileCreatorService {
    @Autowired
    private IMovieFileService movieFileService;
    @Autowired
    private IResourceService resourceService;

    @Transactional
    public MovieFile newLocalMovieFile(Integer movieId, File file, Integer libraryId) {
        try {
            if (movieFileService.countByFilePath(file.getAbsolutePath()) > 0) {
                return null;
            }
            MovieFile movieFile = MovieFile.from(file);
            movieFile.setMovieId(movieId);
            movieFile.setLibraryId(libraryId);
            movieFileService.save(movieFile);
            resourceService.newResource(ResourceSourceTypeEnum.MOVIE_FILE, movieFile.getUuid(), file);

            return movieFile;
        } catch (Exception e) {
            log.error("error is ", e);
            return null;
        }
    }

    @Transactional
    public MovieFile newLocalTvFile(Integer libraryId, File file) {
        try {
            if (movieFileService.countByFilePath(file.getAbsolutePath()) > 0) {
                return null;
            }
            MovieFile tvFile = MovieFile.from(file);
            tvFile.setLibraryId(libraryId);
            movieFileService.save(tvFile);
            resourceService.newResource(ResourceSourceTypeEnum.MOVIE_FILE, tvFile.getUuid(), file);

            return tvFile;
        } catch (Exception e) {
            log.error("error is ", e);
            return null;
        }
    }

    @Transactional
    public MovieFile newUploadMovieFile(Integer libraryId, String fileName, byte[] data) {
        try {

            MovieFile movieFile = MovieFile.from(fileName, data);
            movieFile.setLibraryId(libraryId);
            movieFileService.save(movieFile);
            resourceService.newResource(ResourceSourceTypeEnum.MOVIE_FILE, movieFile.getUuid(), data, FileUtils.getSuffixName(fileName));

            return movieFile;
        } catch (Exception e) {
            log.error("error is ", e);
            return null;
        }
    }

    public void newWaitDownloadMovieFile(Movie movie, MovieFileTypeEnum movieFileTypeEnum, String url) {
        if (StringUtils.isEmpty(url)) {
            return;
        }
        MovieFile movieFile = new MovieFile();
        movieFile.setSource(MovieFileSourceEnum.NETWORK.getType());
        movieFile.setType(movieFileTypeEnum.getType());
        movieFile.setUrl(url);
        movieFile.setMovieId(movie.getId());
        movieFile.setLibraryId(movie.getLibraryId());
        movieFileService.save(movieFile);
    }

    public void newWaitDownloadTvFile(Tv tv, MovieFileTypeEnum movieFileTypeEnum, String url) {
        if (StringUtils.isEmpty(url)) {
            return;
        }
        MovieFile movieFile = new MovieFile();
        movieFile.setSource(MovieFileSourceEnum.NETWORK.getType());
        movieFile.setType(movieFileTypeEnum.getType());
        movieFile.setUrl(url);
        movieFile.setTvId(tv.getId());
        movieFile.setLibraryId(tv.getLibraryId());
        movieFileService.save(movieFile);
    }

    public void newWaitDownloadTvFile(TvSeason tvSeason, MovieFileTypeEnum movieFileTypeEnum, String url) {
        if (StringUtils.isEmpty(url)) {
            return;
        }
        MovieFile movieFile = new MovieFile();
        movieFile.setSource(MovieFileSourceEnum.NETWORK.getType());
        movieFile.setType(movieFileTypeEnum.getType());
        movieFile.setUrl(url);
        movieFile.setTvId(tvSeason.getTvId());
        movieFile.setTvSeasonId(tvSeason.getId());
        movieFile.setLibraryId(tvSeason.getLibraryId());
        movieFileService.save(movieFile);
    }

    public void newWaitDownloadTvFile(TvEpisode tvEpisode, MovieFileTypeEnum movieFileTypeEnum, String url) {
        if (StringUtils.isEmpty(url)) {
            return;
        }
        MovieFile movieFile = new MovieFile();
        movieFile.setSource(MovieFileSourceEnum.NETWORK.getType());
        movieFile.setType(movieFileTypeEnum.getType());
        movieFile.setUrl(url);
        movieFile.setTvId(tvEpisode.getTvId());
        movieFile.setTvSeasonId(tvEpisode.getSeasonId());
        movieFile.setTvEpisodeId(tvEpisode.getId());
        movieFile.setLibraryId(tvEpisode.getLibraryId());
        movieFileService.save(movieFile);
    }
}
