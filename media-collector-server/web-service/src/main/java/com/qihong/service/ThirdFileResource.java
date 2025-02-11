package com.qihong.service;

import com.qihong.ftp.VirtualFtpFile;
import com.qihong.model.entity.*;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Data
public class ThirdFileResource {
    private Boolean isDirectory = false;
    private Long fileSize = 0L;
    /**
     * 文件全路径
     */
    private String filePath;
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

    public static ThirdFileResource from(String[] pathArr, MovieFile movieFile) {

        ThirdFileResource thirdFileResource = new ThirdFileResource();
        switch (movieFile.getMovieFileType()) {
            case POSTER -> {
                thirdFileResource.fileName = "poster.jpg";
            }
            case BACKGROUND -> {
                thirdFileResource.fileName = "background.jpg";
            }
            case JACKET_IMG -> {
                thirdFileResource.fileName = "jacketImg.jpg";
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
