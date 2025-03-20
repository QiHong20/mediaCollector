package com.qihong.service;

import com.qihong.model.entity.*;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Data
public class MovieDirectoryResource extends ThirdFileResource {

    private Library library;

    private String movieName;

    public static ThirdFileResource directory(String path, String movieName, Library library) {
        MovieDirectoryResource tvDirectoryResource = new MovieDirectoryResource();
        tvDirectoryResource.setIsDirectory(true);
        tvDirectoryResource.setFilePath(StringUtils.trim(path));

        tvDirectoryResource.setLibrary(library);
        tvDirectoryResource.setMovieName(movieName);
        return tvDirectoryResource;
    }

    @Override
    public List<ThirdFileResource> getChildList() {
        IMovieService movieService = SpringContextUtils.getBean(IMovieService.class);
        IMovieFileService movieFileService = SpringContextUtils.getBean(IMovieFileService.class);

        Movie movie = movieService.getByLibraryIdAndTitle(library.getId(), movieName);
        if (movie == null) {
            return new ArrayList<>();
        }
        //获取影片文件
        List<MovieFile> movieFiles = movieFileService.selectByMovieId(movie.getId());
        List<ThirdFileResource> list = movieFiles
                .stream()
//                .filter(v -> !Objects.equals(v.getType(), MovieFileTypeEnum.NFO.getType()))
                .peek(v->v.setMovie(movie))
                .map(MovieFileResource::from)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        //添加演员文件夹
        list.add(MovieActorDirectoryResource.directory("actor",library,movieName));
        //添加nfo
        list.add(MovieFileResource.nfoFrom(movie));
        return list;
    }
}
