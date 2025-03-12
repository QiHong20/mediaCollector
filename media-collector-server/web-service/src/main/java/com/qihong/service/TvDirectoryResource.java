package com.qihong.service;

import com.qihong.model.entity.Library;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.Tv;
import com.qihong.model.entity.TvSeason;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class TvDirectoryResource extends ThirdFileResource {

    private Library library;

    private String tvName;

    public static ThirdFileResource directory(String path, String tvName, Library library) {
        TvDirectoryResource tvDirectoryResource = new TvDirectoryResource();
        tvDirectoryResource.setIsDirectory(true);
        tvDirectoryResource.setFilePath(StringUtils.trim(path));

        tvDirectoryResource.setLibrary(library);
        tvDirectoryResource.setTvName(tvName);
        return tvDirectoryResource;
    }

    @Override
    public List<ThirdFileResource> getChildList() {
        ITvService tvService = SpringContextUtils.getBean(ITvService.class);
        ITvSeasonService tvSeasonService = SpringContextUtils.getBean(ITvSeasonService.class);
        IMovieFileService movieFileService = SpringContextUtils.getBean(IMovieFileService.class);



        Tv tv = tvService.getByLibraryIdAndTitle(library.getId(), tvName);
        if (tv == null) {
            return new ArrayList<>();
        }
        List<TvSeason> tvSeasons = tvSeasonService.selectByTvId(tv.getId());


        List<ThirdFileResource> list = tvSeasons
                .stream()
                .map(v -> ThirdFileResource.directory("Season %02d".formatted(v.getNumber())))
                .collect(Collectors.toList());

        //添加电视剧海报、nfo等相关文件
        MovieFile movieFile = movieFileService.getByOnlyTvIdAndType(tv.getId(), MovieFileTypeEnum.POSTER);
        if (movieFile != null) {
            list.add(MovieFileResource.from( movieFile));
        }
        list.add(MovieFileResource.nfoFrom(tv));
        return list;
    }
}
