package com.qihong.service;

import com.qihong.exception.ServiceException;
import com.qihong.model.entity.Library;
import com.qihong.model.entity.Movie;
import com.qihong.model.entity.MovieActor;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.vo.MovieActorVO;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Data
@Slf4j
public class MovieActorPosterResource extends ThirdFileResource {

    private Library library;

    private String actorName;
    private String movieName;

    private MovieActor movieActor;

    public static MovieActorPosterResource from(String path, Library library, String movieName, String actorName) {
        MovieActorPosterResource movieActorPosterResource = new MovieActorPosterResource();
        movieActorPosterResource.setFileName(path);
        movieActorPosterResource.setFilePath(StringUtils.trim(path));
        movieActorPosterResource.setLibrary(library);
        movieActorPosterResource.setActorName(actorName);
        movieActorPosterResource.setMovieName(movieName);
        IMovieService movieService = SpringContextUtils.getBean(IMovieService.class);
        IMovieActorService movieActorService = SpringContextUtils.getBean(IMovieActorService.class);
        IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);
        MovieActorVO movieActorVO = new MovieActorVO();
        movieActorVO.setName(actorName);
        Movie movie = movieService.getByLibraryIdAndTitle(library.getId(), movieName);
        movieActorVO.setMovieId(movie.getId());
        List<MovieActor> movieActors = movieActorService.selectAllList(movieActorVO);

        if (CollectionUtils.isEmpty(movieActors)) {
//            throw new ServiceException("未找到该演员");
            return null;
        }
        MovieActor movieActor = movieActors.get(0);
        if (StringUtils.isEmpty(movieActor.getThumbResourceUuid())) {
            log.warn("该演员没有头像:{}", movieActor.getName());
            return null;
        }

        movieActorPosterResource.setFileSize(resourceService.getFileSize(movieActor.getThumbResourceUuid()));
        movieActorPosterResource.setMovieActor(movieActor);
        return movieActorPosterResource;
    }

    @Override
    public InputStream getInputStream() {
        IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);
        if (StringUtils.isEmpty(movieActor.getThumbResourceUuid())) {
            return null;
        }
        return resourceService.getResourceInputStream(movieActor.getThumbResourceUuid());

    }


}
