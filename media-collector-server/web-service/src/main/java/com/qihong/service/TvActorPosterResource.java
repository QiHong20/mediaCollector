package com.qihong.service;

import com.qihong.exception.ServiceException;
import com.qihong.model.entity.*;
import com.qihong.model.vo.MovieActorVO;
import com.qihong.model.vo.TvActorVO;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.InputStream;
import java.util.List;

@Data
public class TvActorPosterResource extends ThirdFileResource {

    private Library library;

    private String actorName;
    private TvSeason tvSeason;

    private String tvName;

    private TvActor movieActor;

    public static TvActorPosterResource from(String path, Library library, Tv tv, TvSeason tvSeason, TvEpisode tvEpisode, String actorName) {
        TvActorPosterResource tvActorPosterResource = new TvActorPosterResource();
        tvActorPosterResource.setFileName(path);
        tvActorPosterResource.setFilePath(StringUtils.trim(path));
        tvActorPosterResource.setLibrary(library);
        tvActorPosterResource.setActorName(actorName);
        tvActorPosterResource.setTvSeason(tvSeason);
        ITvActorService tvActorService = SpringContextUtils.getBean(ITvActorService.class);
        IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);
//        MovieActorVO movieActorVO = new MovieActorVO();
//        movieActorVO.setName(actorName);
//        Movie movie = movieService.getByLibraryIdAndTitle(library.getId(), tvSeason);
//        movieActorVO.setMovieId(movie.getId());
        TvActorVO tvActorVO = new TvActorVO();
        tvActorVO.setName(actorName);
        if (tvSeason != null) {
            tvActorVO.setTvSeasonId(tvSeason.getId());
        }
        if (tv != null) {
            tvActorVO.setTvId(tv.getId());
        }
        if (tvEpisode != null) {
            tvActorVO.setTvEpisodeId(tvEpisode.getId());
        }

        List<TvActor> tvActors = tvActorService.selectAllList(tvActorVO);

        if (CollectionUtils.isEmpty(tvActors)) {
            throw new ServiceException("未找到该演员");
        }
        TvActor movieActor = tvActors.get(0);

        tvActorPosterResource.setFileSize(resourceService.getFileSize(movieActor.getThumbResourceUuid()));
        tvActorPosterResource.setMovieActor(movieActor);
        return tvActorPosterResource;
    }

    public static TvActorPosterResource from(String path, Library library, String tvName, Integer seasonNumber, String actorName) {
        TvActorPosterResource movieActorPosterResource = new TvActorPosterResource();
        movieActorPosterResource.setFileName(path);
        movieActorPosterResource.setFilePath(StringUtils.trim(path));
        movieActorPosterResource.setLibrary(library);
        movieActorPosterResource.setActorName(actorName);
        movieActorPosterResource.setTvName(tvName);
        ITvActorService tvActorService = SpringContextUtils.getBean(ITvActorService.class);
        ITvService tvService = SpringContextUtils.getBean(ITvService.class);

        Tv tv = tvService.getByLibraryIdAndTitle(library.getId(), tvName);
        IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);
//        MovieActorVO movieActorVO = new MovieActorVO();
//        movieActorVO.setName(actorName);
//        Movie movie = movieService.getByLibraryIdAndTitle(library.getId(), tvSeason);
//        movieActorVO.setMovieId(movie.getId());
        TvActorVO tvActorVO = new TvActorVO();
        tvActorVO.setName(actorName);
        tvActorVO.setTvId(tv.getId());
//        tvActorVO.setTvSeasonId(seasonNumber);
        List<TvActor> tvActors = tvActorService.selectAllList(tvActorVO);

        if (CollectionUtils.isEmpty(tvActors)) {
            throw new ServiceException("未找到该演员");
        }
        TvActor movieActor = tvActors.get(0);

        movieActorPosterResource.setFileSize(resourceService.getFileSize(movieActor.getThumbResourceUuid()));
        movieActorPosterResource.setMovieActor(movieActor);
        return movieActorPosterResource;
    }

    @Override
    public InputStream getInputStream() {
        IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);
        return resourceService.getResourceInputStream(movieActor.getThumbResourceUuid());

    }


}
