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
public class TvMixInfoResponseVO {

    private Integer libraryId;
    private List<Integer> tvIdList;


    private List<TvTag> tags = new ArrayList<>();
    private List<TvGenre> genres = new ArrayList<>();
    private List<EntityCollection> collections = new ArrayList<>();

    private List<TvProducer> producer = new ArrayList<>();

    private List<TvStudio> studio = new ArrayList<>();

    private String newParentFilePath;

    /**
     * 混合两边
     */
    public static TvMixInfoResponseVO from(List<Tv> tvList) {

        TvMixInfoResponseVO tvMixInfoResponseVO = new TvMixInfoResponseVO();
        tvMixInfoResponseVO.libraryId = tvList.get(0).getLibraryId();
        Collection<TvTag> tags = RetainItem.getRetainCollection(tvList.stream().map(Tv::getTags).collect(Collectors.toList()));
        Collection<TvGenre> genres = RetainItem.getRetainCollection(tvList.stream().map(Tv::getGenres).collect(Collectors.toList()));
        Collection<EntityCollection> collections = RetainItem.getRetainCollection(tvList.stream().map(Tv::getCollections).collect(Collectors.toList()));
        Collection<TvStudio> studios = RetainItem.getRetainCollection(tvList.stream().map(Tv::getStudio).collect(Collectors.toList()));
        Collection<TvProducer> producers = RetainItem.getRetainCollection(tvList.stream().map(Tv::getProducer).collect(Collectors.toList()));

        tvMixInfoResponseVO.setTags(tags.stream().toList());
        tvMixInfoResponseVO.setGenres(genres.stream().toList());
        tvMixInfoResponseVO.setCollections(collections.stream().toList());
        tvMixInfoResponseVO.setStudio(studios.stream().toList());
        tvMixInfoResponseVO.setProducer(producers.stream().toList());

        List<String> newParentFilePathList = tvList.stream().map(v -> {
            if (StringUtils.isEmpty(v.getNewParentFilePath())) {
                return new File(v.getParentFilePath()).getParentFile().getAbsolutePath();
            }
            return v.getNewParentFilePath();

        }).distinct().toList();

        tvMixInfoResponseVO.setNewParentFilePath(newParentFilePathList.size() > 1 ? null : newParentFilePathList.get(0));

        return tvMixInfoResponseVO;
    }


}
