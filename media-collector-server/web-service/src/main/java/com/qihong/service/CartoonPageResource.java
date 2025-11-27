package com.qihong.service;

import com.qihong.exception.ServiceException;
import com.qihong.model.entity.*;
import com.qihong.model.enums.MovieFileTypeEnum;
import com.qihong.utils.FileUtils;
import com.qihong.utils.SpringContextUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.Objects;

@Data
@Slf4j
public class CartoonPageResource extends ThirdFileResource {

    private Library library;

    private String movieName;

    private MovieFile cartoonPage;

    public static CartoonPageResource from(MovieFile cartoonPage) {

        CartoonPageResource thirdFileResource = new CartoonPageResource();
//        if (cartoonPage.getFileSize() != null) {
//            thirdFileResource.setFileSize(cartoonPage.getFileSize());
//        } else {
//            IResourceService resourceService = SpringContextUtils.getBean(IResourceService.class);
//            thirdFileResource.setFileSize(resourceService.getFileSize(cartoonPage.getUuid()));
//        }
        thirdFileResource.setFileName(cartoonPage.getFileName());
        if (cartoonPage.getFileSize() != null) {
            thirdFileResource.setFileSize(cartoonPage.getFileSize());
        }
        thirdFileResource.cartoonPage = cartoonPage;
//        thirdFileResource.filePath = StringUtils.join(pathArr, "/") + "/" + thirdFileResource.getFileName();
        thirdFileResource.setFilePath(thirdFileResource.getFileName());


        return thirdFileResource;

    }


    @Override
    public InputStream getInputStream() {
        IMovieFileService cartoonPageService = SpringContextUtils.getBean(IMovieFileService.class);

        byte[] byteByUuid = cartoonPageService.getBytesByUuid(cartoonPage.getUuid());
        return new ByteArrayInputStream(byteByUuid);
    }


}
