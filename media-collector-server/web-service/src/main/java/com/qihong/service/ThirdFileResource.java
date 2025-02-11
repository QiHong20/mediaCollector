package com.qihong.service;

import com.qihong.ftp.VirtualFtpFile;
import com.qihong.model.entity.Library;
import com.qihong.model.entity.MovieFile;
import com.qihong.model.entity.Resource;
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

    public InputStream getInputStream(long offset) {
        ThirdFileSystemService thirdFileSystemService = SpringContextUtils.getBean(ThirdFileSystemService.class);
        return thirdFileSystemService.getInputStream(this,offset);
    }

    public InputStream getInputStream(long start, long end) {
        ThirdFileSystemService thirdFileSystemService = SpringContextUtils.getBean(ThirdFileSystemService.class);
        return thirdFileSystemService.getInputStream(this,start,end);
    }
}
