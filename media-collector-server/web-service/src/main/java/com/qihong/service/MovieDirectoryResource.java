package com.qihong.service;

import com.qihong.model.entity.Library;
import com.qihong.model.entity.Movie;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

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
        //只返回一个视频文件。其他视频文件在Extras里面
        //参考资料 https://kodi.wiki/view/NFO_files/Movies

        //TODO 显示影片内部字幕

        List<ThirdFileResource> list = new ArrayList<>();

        //影片文件
        MovieFile videoFile = null;

        //海报文件
        List<MovieFile> posterFileList = new ArrayList<>();
        //背景文件
        List<MovieFile> fanartFileList = new ArrayList<>();
        //字幕文件
        List<MovieFile> subtitleFileList = new ArrayList<>();

        for (MovieFile movieFile : movieFiles) {
            movieFile.setMovie(movie);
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
            list.add(MovieFileResource.from(videoFile, 0));
        }
        //添加海报图文件

        for (int i = 0; i < posterFileList.size(); i++) {
            list.add(MovieFileResource.from(posterFileList.get(i), i));
        }
        //添加背景图文件
        for (int i = 0; i < fanartFileList.size(); i++) {
            list.add(MovieFileResource.from(fanartFileList.get(i), i));
        }
        //添加字幕文件
        for (int i = 0; i < subtitleFileList.size(); i++) {
            list.add(MovieFileResource.from(subtitleFileList.get(i), i));
        }
        //添加演员文件夹
        list.add(MovieActorDirectoryResource.directory(".actors", library, movieName));
        list.add(MovieExtrasDirectoryResource.directory("Extras", library, movieName));
        //添加nfo
        list.add(MovieFileResource.nfoFrom(movie));
        return list;
    }
}
