package com.qihong.service;

import com.qihong.exception.ServiceException;
import com.qihong.model.entity.*;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.utils.FileUtils;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

@Data
@Slf4j
public class MovieFileResource extends ThirdFileResource {

    private Library library;

    private Integer index = 0;

    private String movieName;


    private Movie movie;
    private Tv tv;
    private TvEpisode tvEpisode;

    private Boolean isNfo = false;
    private Integer movieId;
    private Integer tvId;
    private Integer tvEpisodeId;


    private MovieFile movieFile;

    public static MovieFileResource from(MovieFile movieFile, int index) {

        MovieFileResource thirdFileResource = new MovieFileResource();
        thirdFileResource.setIndex(index);
        thirdFileResource.setFileName(movieFile.getThirdFileName(index));
        if (movieFile.getFileSize() != null) {
            thirdFileResource.setFileSize(movieFile.getFileSize());
        } else {
            IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);
            thirdFileResource.setFileSize(resourceService.getFileSize(movieFile.getUuid()));
        }
        //nfo 特殊处理
        if (movieFile.getMovieFileTypeEnum() == MovieFileTypeEnum.NFO) {
            return null;
        }
        thirdFileResource.movieFile = movieFile;
//        thirdFileResource.filePath = StringUtils.join(pathArr, "/") + "/" + thirdFileResource.getFileName();
        thirdFileResource.setFilePath(thirdFileResource.getFileName());


        return thirdFileResource;

    }

    private static String getMovieFileName(MovieFile movieFile) {
        if (movieFile.getMovie() != null) {
            return movieFile.getMovie().getTitle() + FileUtils.getSuffixName(movieFile.getFileName());
        }


        return movieFile.getFileName();

    }

    public static MovieFileResource nfoFrom(Movie movie) {
        try {
            MovieFileResource movieFileResource = new MovieFileResource();
//            IMovieService movieService = SpringContextUtils.getBean(IMovieService.class);
//            String nfoText = movieService.generateNfoText(movie.getId());
//            movieFileResource.setFileSize((long) nfoText.getBytes(StandardCharsets.UTF_8).length);
            movieFileResource.setFileName(movie.getTitle() + ".nfo");
            movieFileResource.setFilePath(movieFileResource.getFileName());
            movieFileResource.setIsNfo(true);
            movieFileResource.setMovie(movie);
            movieFileResource.setMovieId(movie.getId());
            return movieFileResource;
        } catch (Exception e) {
            log.error("error is ", e);
            return null;
        }
    }

    public static MovieFileResource nfoFrom(Tv tv) {
        try {
            MovieFileResource movieFileResource = new MovieFileResource();
//            ITvService tvService = SpringContextUtils.getBean(ITvService.class);
//            String nfoText = tvService.generateNfoText(tv.getId());
//            movieFileResource.setFileSize((long) nfoText.getBytes(StandardCharsets.UTF_8).length);
            movieFileResource.setFileName("tvshow.nfo");
            movieFileResource.setFilePath(movieFileResource.getFileName());
            movieFileResource.setIsNfo(true);
            movieFileResource.setTv(tv);
            movieFileResource.setTvId(tv.getId());
            return movieFileResource;
        } catch (Exception e) {
            log.error("error is ", e);
            return null;
        }
    }



    public static MovieFileResource nfoFrom(Tv tv, TvSeason tvSeason, TvEpisode tvEpisode) {
        try {
            MovieFileResource movieFileResource = new MovieFileResource();
//            ITvEpisodeService tvEpisodeService = SpringContextUtils.getBean(ITvEpisodeService.class);
//            String nfoText = tvEpisodeService.generateNfoText(tvEpisode.getId());
//            movieFileResource.setFileSize((long) nfoText.getBytes(StandardCharsets.UTF_8).length);
            movieFileResource.setFileName(FileUtils.getTvMovieFileHead(tv, tvSeason, tvEpisode) + ".nfo");
            movieFileResource.setFilePath(movieFileResource.getFileName());
            movieFileResource.setIsNfo(true);
            movieFileResource.setTvEpisode(tvEpisode);
            movieFileResource.setTvEpisodeId(tvEpisode.getId());
            return movieFileResource;
        } catch (Exception e) {
            log.error("error is ", e);
            return null;
        }
    }

    @Override
    public InputStream getInputStream() {
        if (isNfo) {
            if (movieId != null) {
                IMovieService movieService = SpringContextUtils.getBean(IMovieService.class);
                String nfoText = movieService.generateNfoText(movieId);
                return new ByteArrayInputStream(nfoText.getBytes());
            } else if (tvId != null) {
                ITvService tvService = SpringContextUtils.getBean(ITvService.class);
                String nfoText = tvService.generateNfoText(tvId);
                return new ByteArrayInputStream(nfoText.getBytes());
            } else if (tvEpisodeId != null) {
                ITvEpisodeService tvEpisodeService = SpringContextUtils.getBean(ITvEpisodeService.class);
                String nfoText = tvEpisodeService.generateNfoText(tvEpisodeId);
                return new ByteArrayInputStream(nfoText.getBytes());
            } else {
                throw new ServiceException("异常情况");
            }
        } else {
            IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);

            return resourceService.getResourceInputStream(movieFile.getUuid());
        }

    }


}
