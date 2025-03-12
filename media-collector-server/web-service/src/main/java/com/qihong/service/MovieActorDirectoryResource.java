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
import java.util.Objects;
import java.util.stream.Collectors;

@Data
public class MovieActorDirectoryResource extends ThirdFileResource {

    private Library library;

    private String movieName;

    public static MovieActorDirectoryResource directory(String path, Library library, String movieName) {
        MovieActorDirectoryResource tvDirectoryResource = new MovieActorDirectoryResource();
        tvDirectoryResource.setIsDirectory(true);
        tvDirectoryResource.setFilePath(StringUtils.trim(path));

        tvDirectoryResource.setLibrary(library);
        tvDirectoryResource.setMovieName(movieName);
        return tvDirectoryResource;
    }

    @Override
    public List<MovieActorPosterResource> getChildList() {
        IMovieService movieService = SpringContextUtils.getBean(IMovieService.class);
        IMovieActorService movieActorService = SpringContextUtils.getBean(IMovieActorService.class);
        Movie movie = movieService.getByLibraryIdAndTitle(library.getId(), movieName);
        //获取影片演员相关信息
        List<MovieActor> movieActors = movieActorService.selectAllByMovieId(movie.getId());
        List<MovieActorPosterResource> list = movieActors.stream()
                .filter(v -> StringUtils.isNotEmpty(v.getThumbUrl()))
                .map(actor -> {
                    MovieActorPosterResource movieActorPosterResource =  MovieActorPosterResource.from(actor.getName() + ".webp",library,movieName,actor.getName());
                    IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);
                    long fileSize = resourceService.getFileSize(actor.getThumbResourceUuid());
                    movieActorPosterResource.setFileSize(fileSize);
                    return movieActorPosterResource;
                }).toList();
        return list;
    }
}
