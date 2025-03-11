package com.qihong.service;

import com.qihong.ftp.VirtualFtpFile;
import com.qihong.model.entity.*;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.utils.FileUtils;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Data
@Slf4j
public class ThirdFileResource {
    private Boolean isDirectory = false;
    private Long fileSize = 0L;
    /**
     * 文件全路径
     */
    private String filePath;
    private MovieActor actor;
    /**
     * 文件名称
     */
    private String fileName;


    private MovieFile movieFile;
    private Cartoon cartoon;
    private CartoonPage cartoonPage;

    public static ThirdFileResource directory(String path) {
        ThirdFileResource thirdFileResource = new ThirdFileResource();
        thirdFileResource.setIsDirectory(true);
        thirdFileResource.setFilePath(StringUtils.trim(path));


        return thirdFileResource;
    }

    private static String getTvMovieFileHead(Tv tv, TvSeason tvSeason, TvEpisode tvEpisode) {
        return "%s - S%02dE%02d - %s".formatted(tv.getTitle(), tvSeason.getNumber(), tvEpisode.getNumber(), tvEpisode.getTitle());
    }



    public static ThirdFileResource from(String[] pathArr, MovieFile movieFile, Tv tv, TvSeason tvSeason, List<TvEpisode> tvEpisodeList) {

        ThirdFileResource thirdFileResource = new ThirdFileResource();
        switch (movieFile.getMovieFileType()) {
            case POSTER -> {
                thirdFileResource.fileName = "poster.webp";
            }
            case BACKGROUND -> {
                thirdFileResource.fileName = "background.webp";
            }
            case JACKET_IMG -> {
                thirdFileResource.fileName = "jacketImg.webp";
            }
            case MOVIE_IMAGE -> {
                tvEpisodeList.stream().filter(v -> Objects.equals(v.getId(), movieFile.getTvEpisodeId())).findFirst().ifPresent(v -> {
                    thirdFileResource.fileName = getTvMovieFileHead(tv, tvSeason, v) + ".webp";
                });
            }
            case VIDEO -> {
                tvEpisodeList.stream().filter(v -> Objects.equals(v.getId(), movieFile.getTvEpisodeId())).findFirst().ifPresent(v -> {
                    thirdFileResource.fileName = getTvMovieFileHead(tv, tvSeason, v) + FileUtils.getSuffixName(movieFile.getFileName());
                });
            }
            default -> {
                thirdFileResource.fileName = movieFile.getFileName();
            }
        }
        if (movieFile.getFileSize() != null) {
            thirdFileResource.fileSize = movieFile.getFileSize();
        } else {
            IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);
            Resource byUuid = resourceService.getByUuid(movieFile.getUuid());
            if (byUuid != null) {
                thirdFileResource.fileSize = byUuid.getFileSize();
            } else {
                thirdFileResource.fileSize = 0L;
            }


        }
        thirdFileResource.movieFile = movieFile;
//        thirdFileResource.filePath = StringUtils.join(pathArr, "/") + "/" + thirdFileResource.getFileName();
        thirdFileResource.filePath = thirdFileResource.getFileName();
        return thirdFileResource;

    }

    public static ThirdFileResource from(String[] pathArr, MovieActor actor) {

        ThirdFileResource thirdFileResource = new ThirdFileResource();
        thirdFileResource.fileName = actor.getName() + ".webp";
        thirdFileResource.filePath = thirdFileResource.getFileName();
        thirdFileResource.actor = actor;
        IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);
        long fileSize = resourceService.getFileSize(actor.getThumbResourceUuid());
        thirdFileResource.setFileSize(fileSize);
        return thirdFileResource;
    }


    public static ThirdFileResource from(String[] pathArr, MovieFile movieFile) {

        ThirdFileResource thirdFileResource = new ThirdFileResource();
        switch (movieFile.getMovieFileType()) {
            case POSTER -> {
                thirdFileResource.fileName = "poster.webp";
            }
            case BACKGROUND -> {
                thirdFileResource.fileName = "background.webp";
            }
            case JACKET_IMG -> {
                thirdFileResource.fileName = "jacketImg.webp";
            }
            default -> {
                thirdFileResource.fileName = movieFile.getFileName();
            }
        }
        if (movieFile.getFileSize() != null) {
            thirdFileResource.fileSize = movieFile.getFileSize();
        } else {
            IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);
            thirdFileResource.fileSize = resourceService.getFileSize(movieFile.getUuid());
        }
        //nfo 特殊处理
        if (movieFile.getMovieFileType() == MovieFileTypeEnum.NFO) {

            IMovieService movieService = SpringContextUtils.getBean(IMovieService.class);
            String nfoText = movieService.generateNfoText(movieFile.getMovieId());
            try {
                thirdFileResource.fileSize = (long) nfoText.getBytes(StandardCharsets.UTF_8).length;
            } catch (Exception e) {
                log.error("error is ", e);
            }

        }
        thirdFileResource.movieFile = movieFile;
//        thirdFileResource.filePath = StringUtils.join(pathArr, "/") + "/" + thirdFileResource.getFileName();
        thirdFileResource.filePath = thirdFileResource.getFileName();




        return thirdFileResource;

    }

    public static ThirdFileResource from(String[] pathArr, CartoonPage cartoonPage) {
        ThirdFileResource thirdFileResource = new ThirdFileResource();
        thirdFileResource.fileName = cartoonPage.getFileName();
        if (cartoonPage.getFileSize() != null) {
            thirdFileResource.fileSize = cartoonPage.getFileSize();
        } else {
            thirdFileResource.fileSize = 0L;
        }
        thirdFileResource.cartoonPage = cartoonPage;
        thirdFileResource.filePath = thirdFileResource.getFileName();
        return thirdFileResource;

    }

    public static ThirdFileResource from(String[] pathArr, Cartoon cartoon) {

        ThirdFileResource thirdFileResource = new ThirdFileResource();
        thirdFileResource.fileName = cartoon.getTitle() + ".pdf";
        if (cartoon.getFileSize() != null) {
            thirdFileResource.fileSize = cartoon.getFileSize();
        } else {
            IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);
            if (cartoon.getFileSize() != null) {
                thirdFileResource.fileSize = cartoon.getFileSize();
            } else {
                thirdFileResource.fileSize = 0L;
            }


        }
        thirdFileResource.cartoon = cartoon;
        thirdFileResource.filePath = thirdFileResource.getFileName();
        return thirdFileResource;

    }

    /**
     * 获取子文件
     */
    public List<ThirdFileResource> getChildList() {
        ThirdFileSystemService thirdFileSystemService = SpringContextUtils.getBean(ThirdFileSystemService.class);
        return thirdFileSystemService.getChildList(this);
    }


    public InputStream getInputStream() {
        ThirdFileSystemService thirdFileSystemService = SpringContextUtils.getBean(ThirdFileSystemService.class);
        return thirdFileSystemService.getInputStream(this);
    }


}
