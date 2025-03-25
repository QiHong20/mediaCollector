package com.qihong.service;

import com.qihong.model.entity.Library;
import com.qihong.model.entity.Movie;
import com.qihong.model.entity.MovieActor;
import com.qihong.model.entity.MovieFile;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Data
public class MovieExtrasDirectoryResource extends ThirdFileResource {

    private Library library;

    private String movieName;

    public static MovieExtrasDirectoryResource directory(String path, Library library, String movieName) {
        MovieExtrasDirectoryResource tvDirectoryResource = new MovieExtrasDirectoryResource();
        tvDirectoryResource.setIsDirectory(true);
        tvDirectoryResource.setFilePath(StringUtils.trim(path));

        tvDirectoryResource.setLibrary(library);
        tvDirectoryResource.setMovieName(movieName);
        return tvDirectoryResource;
    }

    @Override
    public List<MovieFileResource> getChildList() {
        IMovieService movieService = SpringContextUtils.getBean(IMovieService.class);
        IMovieFileService movieFileService = SpringContextUtils.getBean(IMovieFileService.class);
        Movie movie = movieService.getByLibraryIdAndTitle(library.getId(), movieName);

        List<MovieFile> movieFiles = movieFileService.selectByMovieId(movie.getId());
        Boolean isFirstVideo = true;
        List<MovieFileResource>target=new ArrayList<>();
        int videoCount=1;
        int otherCount=0;
        int interview=0;
        for (MovieFile movieFile : movieFiles) {
            movieFile.setMovie(movie);
            switch (movieFile.getMovieFileType()) {
                case VIDEO -> {
                    if (isFirstVideo) {
                        isFirstVideo=false;
                        continue;
                    }
                    target.add(MovieFileResource.from(movieFile, videoCount++));
                }
                case VIDEO_OTHER -> {
                    target.add(MovieFileResource.from(movieFile, otherCount++));
                }
                case VIDEO_INTERVIEW -> {
                    target.add(MovieFileResource.from(movieFile, interview++));
                }
            }

        }


        return target;
    }
}
