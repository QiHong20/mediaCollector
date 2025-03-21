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

    /**
     * 参考资料https://kodi.wiki/view/NFO_files/TV_shows
     * @return
     */
    @Override
    public List<ThirdFileResource> getChildList() {
        ITvService tvService = SpringContextUtils.getBean(ITvService.class);
        ITvSeasonService tvSeasonService = SpringContextUtils.getBean(ITvSeasonService.class);
        IMovieFileService movieFileService = SpringContextUtils.getBean(IMovieFileService.class);



        Tv tv = tvService.getByLibraryIdAndTitle(library.getId(), tvName);
        if (tv == null) {
            return new ArrayList<>();
        }
        //获取影片文件
        List<MovieFile> movieFiles = movieFileService.selectByOnlyTvId(tv.getId());
        List<TvSeason> tvSeasons = tvSeasonService.selectByTvId(tv.getId());

        //海报文件
        List<MovieFile> posterFileList = new ArrayList<>();
        //背景文件
        List<MovieFile> fanartFileList = new ArrayList<>();


        for (MovieFile movieFile : movieFiles) {
            movieFile.setTv(tv);

            if (movieFile.getMovieFileType() == MovieFileTypeEnum.POSTER ) {
                posterFileList.add(movieFile);
            }
            if (movieFile.getMovieFileType() == MovieFileTypeEnum.BACKGROUND ) {
                fanartFileList.add(movieFile);
            }
            if (movieFile.getMovieFileType() == MovieFileTypeEnum.JACKET_IMG ) {
                fanartFileList.add(movieFile);
            }

        }




        List<ThirdFileResource> list = tvSeasons
                .stream()
                .map(v -> ThirdFileResource.directory("Season %02d".formatted(v.getNumber())))
                .collect(Collectors.toList());

        //添加海报图文件

        for (int i = 0; i < posterFileList.size(); i++) {
            list.add(MovieFileResource.from(posterFileList.get(i), i));
        }
        //添加背景图文件
        for (int i = 0; i < fanartFileList.size(); i++) {
            list.add(MovieFileResource.from(fanartFileList.get(i), i));
        }
        list.add(MovieFileResource.nfoFrom(tv));
        return list;
    }
}
