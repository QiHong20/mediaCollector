package com.qihong.model.vo;

import com.qihong.model.entity.*;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class MovieMixInfoResponseVO {

    private Integer libraryId;
    private List<Integer> movieIdList;


    private List<MovieTag> tags = new ArrayList<>();
    private List<MovieGenre> genres = new ArrayList<>();
    private List<EntityCollection> collections = new ArrayList<>();

    private List<MovieProducer> producer = new ArrayList<>();

    private List<MovieStudio> studio = new ArrayList<>();

    private String newParentFilePath;

    /**
     * 混合两边
     */
    public static MovieMixInfoResponseVO from(List<Movie> movieList) {

        MovieMixInfoResponseVO movieMixInfoResponseVO = new MovieMixInfoResponseVO();
        movieMixInfoResponseVO.libraryId = movieList.get(0).getLibraryId();
        Collection<MovieTag> tags = RetainItem.getRetainCollection(movieList.stream().map(Movie::getTags).collect(Collectors.toList()));
        Collection<MovieGenre> genres = RetainItem.getRetainCollection(movieList.stream().map(Movie::getGenres).collect(Collectors.toList()));
        Collection<EntityCollection> collections = RetainItem.getRetainCollection(movieList.stream().map(Movie::getCollections).collect(Collectors.toList()));
        Collection<MovieStudio> studios = RetainItem.getRetainCollection(movieList.stream().map(Movie::getStudio).collect(Collectors.toList()));
        Collection<MovieProducer> producers = RetainItem.getRetainCollection(movieList.stream().map(Movie::getProducer).collect(Collectors.toList()));

        movieMixInfoResponseVO.setTags(tags.stream().toList());
        movieMixInfoResponseVO.setGenres(genres.stream().toList());
        movieMixInfoResponseVO.setCollections(collections.stream().toList());
        movieMixInfoResponseVO.setStudio(studios.stream().toList());
        movieMixInfoResponseVO.setProducer(producers.stream().toList());

        List<String> newParentFilePathList = movieList.stream().map(v -> {
            if (StringUtils.isEmpty(v.getNewParentFilePath())) {
                return new File(v.getParentFilePath()).getParentFile().getAbsolutePath();
            }
            return v.getNewParentFilePath();

        }).distinct().toList();

        movieMixInfoResponseVO.setNewParentFilePath(newParentFilePathList.size() > 1 ? null : newParentFilePathList.get(0));

        return movieMixInfoResponseVO;
    }


}
