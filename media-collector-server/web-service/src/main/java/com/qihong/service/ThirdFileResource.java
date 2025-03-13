package com.qihong.service;

import com.qihong.exception.ServiceException;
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
    private Long fileSize = -1L;
    /**
     * 文件全路径
     */
    private String filePath;
    /**
     * 文件名称
     */
    private String fileName;





    public static ThirdFileResource directory(String path) {
        ThirdFileResource thirdFileResource = new ThirdFileResource();
        thirdFileResource.setIsDirectory(true);
        thirdFileResource.setFilePath(StringUtils.trim(path));
        return thirdFileResource;
    }

    /**
     * 获取子文件
     */
    public List<? extends ThirdFileResource> getChildList() {
        ThirdFileSystemService thirdFileSystemService = SpringContextUtils.getBean(ThirdFileSystemService.class);
        return thirdFileSystemService.getChildList(this);
    }


    public InputStream getInputStream() {
        throw new ServiceException("需要子类实现");
    }


}
