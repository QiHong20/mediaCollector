package com.qihong.service;

import com.qihong.model.entity.*;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

@Data
public class TvActorDirectoryResource extends ThirdFileResource {

    private Library library;

    private Tv tv;

    private TvSeason tvSeason;

    private TvEpisode tvEpisode;

    private String tvName;
    private Integer tvSeasonNumber;

    public static TvActorDirectoryResource directory(String path, Library library, String tvName) {
        TvActorDirectoryResource tvDirectoryResource = new TvActorDirectoryResource();
        tvDirectoryResource.setIsDirectory(true);
        tvDirectoryResource.setFilePath(StringUtils.trim(path));

        tvDirectoryResource.setLibrary(library);
        tvDirectoryResource.setTvName(tvName);
        return tvDirectoryResource;
    }

    public static TvActorDirectoryResource directory(String path, Library library, String tvName, Integer tvSeasonNumber) {
        TvActorDirectoryResource tvDirectoryResource = new TvActorDirectoryResource();
        tvDirectoryResource.setIsDirectory(true);
        tvDirectoryResource.setFilePath(StringUtils.trim(path));

        tvDirectoryResource.setLibrary(library);
        tvDirectoryResource.setTvName(tvName);
        tvDirectoryResource.setTvSeasonNumber(tvSeasonNumber);
        return tvDirectoryResource;
    }

    @Override
    public List<TvActorPosterResource> getChildList() {
        ITvService tvService = SpringContextUtils.getBean(ITvService.class);
        ITvSeasonService tvSeasonService = SpringContextUtils.getBean(ITvSeasonService.class);
        ITvActorService tvActorService = SpringContextUtils.getBean(ITvActorService.class);
        //获取影片演员相关信息
        if (tv == null) {
            tv = tvService.getByLibraryIdAndTitle(library.getId(), tvName);
        }

        if (tvSeasonNumber != null && tvSeason == null) {
            tvSeason = tvSeasonService.getByTvIdAndNumber(tv.getId(), tvSeasonNumber);
        }

        List<TvActor> tvActorList = tvActorService.selectAllByTvId(tv.getId());
        List<TvActorPosterResource> list = tvActorList.stream().filter(v -> StringUtils.isNotEmpty(v.getThumbUrl())).map(actor -> {
            TvActorPosterResource movieActorPosterResource = TvActorPosterResource.from(actor.getName() + ".webp", library, tv, tvSeason, null, actor.getName());
            IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);
            long fileSize = resourceService.getFileSize(actor.getThumbResourceUuid());
            movieActorPosterResource.setFileSize(fileSize);
            return movieActorPosterResource;
        }).toList();
        return list;
    }
}
