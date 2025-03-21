package com.qihong.service;

import com.qihong.model.entity.Library;
import com.qihong.model.entity.Movie;
import com.qihong.model.entity.MovieActor;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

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
