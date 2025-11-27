package com.qihong.service;

import com.qihong.model.entity.*;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.utils.FileUtils;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Data
public class TvSeasonDirectoryResource extends ThirdFileResource {

    private Library library;
    private String tvName;
    private String tvSeasonName;

    public static ThirdFileResource directory(String path, Library library, String tvName, String tvSeasonName) {
        TvSeasonDirectoryResource tvSeasonDirectoryResource = new TvSeasonDirectoryResource();
        tvSeasonDirectoryResource.setIsDirectory(true);
        tvSeasonDirectoryResource.setFilePath(StringUtils.trim(path));
        tvSeasonDirectoryResource.setLibrary(library);
        tvSeasonDirectoryResource.setTvSeasonName(tvSeasonName);
        tvSeasonDirectoryResource.setTvName(tvName);
        return tvSeasonDirectoryResource;
    }

    @Override
    public List<? extends ThirdFileResource> getChildList() {
        ITvService tvService = SpringContextUtils.getBean(ITvService.class);
        ITvSeasonService tvSeasonService = SpringContextUtils.getBean(ITvSeasonService.class);
        IMovieFileService movieFileService = SpringContextUtils.getBean(IMovieFileService.class);
        ITvEpisodeService tvEpisodeService = SpringContextUtils.getBean(ITvEpisodeService.class);

        Tv tv = tvService.getByLibraryIdAndTitle(library.getId(), tvName);
        if (tv == null) {
            return new ArrayList<>();
        }

        Integer seasonNumber = FileUtils.getSeasonNumber(tvSeasonName);
        TvSeason tvSeason = tvSeasonService.getByTvIdAndNumber(tv.getId(), seasonNumber);
        if (tvSeason == null) {
            return new ArrayList<>();
        }

        List<TvEpisode> tvEpisodeList = tvEpisodeService.selectBySeasonId(tvSeason.getId());

        //获取影片文件
        List<MovieFile> movieFiles = movieFileService.selectByTvSeasonId(tvSeason.getId());


        List<ThirdFileResource> movieFileResult = new ArrayList<>();

        for (TvEpisode tvEpisode : tvEpisodeList) {
            //海报文件
            List<MovieFile> posterFileList = new ArrayList<>();
            //背景文件
            List<MovieFile> fanartFileList = new ArrayList<>();
            //字幕文件
            List<MovieFile> subtitleFileList = new ArrayList<>();
            //影片文件
            MovieFile videoFile = null;
            List<MovieFile> list = movieFiles.stream().filter(v -> Objects.equals(v.getTvEpisodeId(), tvEpisode.getId())).toList();

            for (MovieFile movieFile : list) {
                movieFile.setTv(tv);
                movieFile.setTvSeason(tvSeason);
                movieFile.setTvEpisode(tvEpisode);
                if (movieFile.getMovieFileTypeEnum() == MovieFileTypeEnum.VIDEO && videoFile == null) {
                    videoFile = movieFile;
                }
                if (movieFile.getMovieFileTypeEnum() == MovieFileTypeEnum.POSTER) {
                    posterFileList.add(movieFile);
                }
                if (movieFile.getMovieFileTypeEnum() == MovieFileTypeEnum.BACKGROUND) {
                    fanartFileList.add(movieFile);
                }
                if (movieFile.getMovieFileTypeEnum() == MovieFileTypeEnum.JACKET_IMG) {
                    fanartFileList.add(movieFile);
                }
                if (movieFile.getMovieFileTypeEnum() == MovieFileTypeEnum.SUBTITLE) {
                    subtitleFileList.add(movieFile);
                }
            }
            //添加影片文件
            if (videoFile != null) {
                movieFileResult.add(MovieFileResource.from(videoFile, 0));
            }
            //添加海报图文件

            for (int i = 0; i < posterFileList.size(); i++) {
                movieFileResult.add(MovieFileResource.from(posterFileList.get(i), i));
            }
            //添加背景图文件
            for (int i = 0; i < fanartFileList.size(); i++) {
                movieFileResult.add(MovieFileResource.from(fanartFileList.get(i), i));
            }
            //添加字幕文件
            for (int i = 0; i < subtitleFileList.size(); i++) {
                movieFileResult.add(MovieFileResource.from(subtitleFileList.get(i), i));
            }

//            movieFileResult.addAll(list.stream().map(v -> MovieFileResource.from(v, tv, tvSeason, tvEpisodeList)).toList());
            // 添加nfo
            movieFileResult.add(MovieFileResource.nfoFrom(tv, tvSeason, tvEpisode));
        }

        List<ThirdFileResource> list = movieFileResult
                .stream()
                .filter(v -> v.getFilePath() != null)
                .sorted(Comparator.comparing(ThirdFileResource::getFilePath))
                .collect(Collectors.toList());
        //添加演员文件夹
        list.add(TvActorDirectoryResource.directory(".actors", library, tvName, tvSeason.getNumber()));

        return list;
    }
}
