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
import java.util.List;
import java.util.Objects;

@Data
@Slf4j
public class MovieExtraFileResource extends ThirdFileResource {

    private Library library;

    private Integer index = 0;

    private String movieName;


    private Movie movie;

    private Integer movieId;


    private MovieFile movieFile;

    public static MovieExtraFileResource from(Library library, String movieName, String movieFileName) {
        MovieExtraFileResource thirdFileResource = new MovieExtraFileResource();

        MovieFile movieFile = null;
        IMovieFileService movieFileService = SpringContextUtils.getBean(IMovieFileService.class);
        IMovieService movieService = SpringContextUtils.getBean(IMovieService.class);

        Movie movie = movieService.getByLibraryIdAndTitle(library.getId(), movieName);

        int index = 0;
        if (FileUtils.isVideo(movieFileName)) {
            if (FileUtils.isOtherVideo(movieFileName)) {
                index = FileUtils.getOtherIndex(movieFileName);
                List<MovieFile> movieFiles = movieFileService.selectByMovieIdAndType(movie.getId(), MovieFileTypeEnum.VIDEO_OTHER);
                movieFile = movieFiles.get(index);
            } else if (FileUtils.isInterviewVideo(movieFileName)) {
                index = FileUtils.getInterviewIndex(movieFileName);
                List<MovieFile> movieFiles = movieFileService.selectByMovieIdAndType(movie.getId(), MovieFileTypeEnum.VIDEO_INTERVIEW);
                movieFile = movieFiles.get(index);
            } else {
                index = FileUtils.getVideIndex(movieFileName);
                List<MovieFile> movieFiles = movieFileService.selectByMovieIdAndType(movie.getId(), MovieFileTypeEnum.VIDEO);
                movieFile = movieFiles.get(index);
            }
        }
        if (movieFile == null) {
            return null;
        }

        thirdFileResource.setIndex(index);
        thirdFileResource.setFileName(movieFile.getThirdFileName(index));
        if (movieFile.getFileSize() != null) {
            thirdFileResource.setFileSize(movieFile.getFileSize());
        } else {
            IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);
            thirdFileResource.setFileSize(resourceService.getFileSize(movieFile.getUuid()));
        }
        thirdFileResource.movieFile = movieFile;
        thirdFileResource.setFilePath(thirdFileResource.getFileName());
        return thirdFileResource;

    }

    private static String getMovieFileName(MovieFile movieFile) {
        if (movieFile.getMovie() != null) {
            return movieFile.getMovie().getTitle() + FileUtils.getSuffixName(movieFile.getFileName());
        }


        return movieFile.getFileName();

    }


    @Override
    public InputStream getInputStream() {
        IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);
        return resourceService.getResourceInputStream(movieFile.getUuid());
    }


}
