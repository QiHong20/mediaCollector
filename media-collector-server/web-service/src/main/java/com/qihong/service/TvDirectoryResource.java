package com.qihong.service;

import com.qihong.model.entity.Library;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.Tv;
import com.qihong.model.entity.TvSeason;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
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
     *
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
        List<MovieFile> movieFiles = movieFileService.selectByTvId(tv.getId());
        List<TvSeason> tvSeasons = tvSeasonService.selectByTvId(tv.getId());

        //电视剧海报文件
        List<MovieFile> tvPosterFileList = new ArrayList<>();
        //电视剧背景文件
        List<MovieFile> tvFanartFileList = new ArrayList<>();

        Map<Integer,List<MovieFile>> seasonNumber2PosterMovieFile = new HashMap<>();
        Map<Integer,List<MovieFile>> seasonNumber2FanartMovieFile = new HashMap<>();

        for (MovieFile movieFile : movieFiles) {
            movieFile.setTv(tv);
            if (movieFile.getTvSeasonId() == null) {
                //电视剧文件
                if (movieFile.getMovieFileType() == MovieFileTypeEnum.POSTER) {
                    tvPosterFileList.add(movieFile);
                }
                if (movieFile.getMovieFileType() == MovieFileTypeEnum.BACKGROUND) {
                    tvFanartFileList.add(movieFile);
                }
                if (movieFile.getMovieFileType() == MovieFileTypeEnum.JACKET_IMG) {
                    tvFanartFileList.add(movieFile);
                }
            } else if (movieFile.getTvEpisodeId() != null) {
                //电视剧集文件
            } else {
                //季文件
                for (TvSeason tvSeason : tvSeasons) {
                    if (!Objects.equals(tvSeason.getId(), movieFile.getTvSeasonId())) {
                        continue;
                    }
                    movieFile.setTvSeason(tvSeason);

                    if (movieFile.getMovieFileType() == MovieFileTypeEnum.POSTER) {
                        seasonNumber2PosterMovieFile.computeIfAbsent(tvSeason.getNumber(),v->new ArrayList<>()).add(movieFile);
                    }
                   else if (movieFile.getMovieFileType() == MovieFileTypeEnum.BACKGROUND) {
                        seasonNumber2FanartMovieFile.computeIfAbsent(tvSeason.getNumber(),v->new ArrayList<>()).add(movieFile);
                    }
                    else    if (movieFile.getMovieFileType() == MovieFileTypeEnum.JACKET_IMG) {
                        seasonNumber2FanartMovieFile.computeIfAbsent(tvSeason.getNumber(),v->new ArrayList<>()).add(movieFile);
                    }
                }


            }


        }

        List<ThirdFileResource> list = tvSeasons
                .stream()
//                .map(v -> ThirdFileResource.directory("Season %02d".formatted(v.getNumber())))
                .map(v -> ThirdFileResource.directory("Season %d".formatted(v.getNumber())))
                .collect(Collectors.toList());
        //添加tv海报图文件
        for (int i = 0; i < tvPosterFileList.size(); i++) {
            list.add(MovieFileResource.from(tvPosterFileList.get(i), i));
        }
        //添加tv背景图文件
        for (int i = 0; i < tvFanartFileList.size(); i++) {
            list.add(MovieFileResource.from(tvFanartFileList.get(i), i));
        }

        for (Integer number : seasonNumber2PosterMovieFile.keySet()) {
            List<MovieFile> posterList = seasonNumber2PosterMovieFile.get(number);

            for (int i = 0; i < posterList.size(); i++) {
                list.add(MovieFileResource.from(posterList.get(i), i));
            }

        }
        for (Integer number : seasonNumber2FanartMovieFile.keySet()) {
            List<MovieFile> posterList = seasonNumber2FanartMovieFile.get(number);

            for (int i = 0; i < posterList.size(); i++) {
                list.add(MovieFileResource.from(posterList.get(i), i));
            }

        }


        list.add(MovieFileResource.nfoFrom(tv));
        return list;
    }
}
