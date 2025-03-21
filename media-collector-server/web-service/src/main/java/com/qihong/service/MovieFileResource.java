package com.qihong.service;

import com.qihong.exception.ServiceException;
import com.qihong.model.entity.*;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.model.vo.MovieActorVO;
import com.qihong.utils.FileUtils;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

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
        switch (movieFile.getMovieFileType()) {
            case POSTER, BACKGROUND, JACKET_IMG, SUBTITLE -> {
                thirdFileResource.setFileName(movieFile.getThirdFileName(index));

            }
            case VIDEO -> {
                if (movieFile.getMovie() != null) {
                    thirdFileResource.setFileName(getMovieFileName(movieFile));
                }
            }

            default -> {
                thirdFileResource.setFileName(movieFile.getFileName());
            }
        }
        if (movieFile.getFileSize() != null) {
            thirdFileResource.setFileSize(movieFile.getFileSize());
        } else {
            IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);
            thirdFileResource.setFileSize(resourceService.getFileSize(movieFile.getUuid()));
        }
        //nfo 特殊处理
        if (movieFile.getMovieFileType() == MovieFileTypeEnum.NFO) {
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

    public static String getTvMovieFileHead(Tv tv, TvSeason tvSeason, TvEpisode tvEpisode) {
        return "%s - S%02dE%02d - %s".formatted(tv.getTitle(), tvSeason.getNumber(), tvEpisode.getNumber(), tvEpisode.getTitle());
    }

    public static MovieFileResource from(MovieFile movieFile, Tv tv, TvSeason tvSeason, List<TvEpisode> tvEpisodeList) {

        MovieFileResource movieFileResource = new MovieFileResource();
        switch (movieFile.getMovieFileType()) {
            case POSTER -> {
                movieFileResource.setFileName("poster.webp");
            }
            case BACKGROUND -> {
                movieFileResource.setFileName("background.webp");
            }
            case JACKET_IMG -> {
                movieFileResource.setFileName("jacketImg.webp");
            }
            case MOVIE_IMAGE -> {
                tvEpisodeList.stream().filter(v -> Objects.equals(v.getId(), movieFile.getTvEpisodeId())).findFirst().ifPresent(v -> {
                    movieFileResource.setFileName(getTvMovieFileHead(tv, tvSeason, v) + ".webp");
                });
            }
            case VIDEO -> {
                tvEpisodeList.stream().filter(v -> Objects.equals(v.getId(), movieFile.getTvEpisodeId())).findFirst().ifPresent(v -> {
                    movieFileResource.setFileName(getTvMovieFileHead(tv, tvSeason, v) + FileUtils.getSuffixName(movieFile.getFileName()));
                });
            }
            default -> {
                movieFileResource.setFileName(movieFile.getFileName());

            }
        }
        if (movieFile.getFileSize() != null) {
            movieFileResource.setFileSize(movieFile.getFileSize());
        } else {
            IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);
            movieFileResource.setFileSize(resourceService.getFileSize(movieFile.getUuid()));


        }
        movieFileResource.movieFile = movieFile;
//        movieFileResource.filePath = StringUtils.join(pathArr, "/") + "/" + movieFileResource.getFileName();
        movieFileResource.setFilePath(movieFileResource.getFileName());
        return movieFileResource;

    }


    public static MovieFileResource nfoFrom(Tv tv, TvSeason tvSeason, TvEpisode tvEpisode) {
        try {
            MovieFileResource movieFileResource = new MovieFileResource();
//            ITvEpisodeService tvEpisodeService = SpringContextUtils.getBean(ITvEpisodeService.class);
//            String nfoText = tvEpisodeService.generateNfoText(tvEpisode.getId());
//            movieFileResource.setFileSize((long) nfoText.getBytes(StandardCharsets.UTF_8).length);
            movieFileResource.setFileName(getTvMovieFileHead(tv, tvSeason, tvEpisode) + ".nfo");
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
